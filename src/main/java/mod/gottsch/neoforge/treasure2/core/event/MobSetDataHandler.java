/*
 * This file is part of Treasure2.
 * Copyright (c) 2025 Mark Gottschling (gottsch)
 *
 * Treasure2 is free software: you can redistribute it and/or modify
 * it under the terms of the Open Software Licence 3.0.
 *
 * Treasure2 is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * Open Software Licence 3.0 for more details.
 *
 * You should have received a copy of the Open Software Licence
 * along with Treasure2. If not, see <https://www.tldrlegal.com/license/open-software-licence-3-0>.
 */
package mod.gottsch.neoforge.treasure2.core.event;

import net.minecraft.resources.FileToIdConverter;
import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.core.mobset.MobSetData;
import mod.gottsch.neoforge.treasure2.core.mobset.MobSetDataRegistry;
import mod.gottsch.neoforge.treasure2.core.mobset.WeightedMob;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author by Mark Gottschling on 9/18/2025
 */
@EventBusSubscriber(modid = Treasure.MODID)
public class MobSetDataHandler extends SimpleJsonResourceReloadListener<MobSetData> {

    private static final String DATA_DIRECTORY = "mobsets";

    public MobSetDataHandler() {
        super(MobSetData.CODEC, FileToIdConverter.json(DATA_DIRECTORY));
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddServerReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(Treasure.MODID, DATA_DIRECTORY), new MobSetDataHandler());
    }

    @Override
    protected void apply(Map<Identifier, MobSetData> dataMap, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        Treasure.LOGGER.info("loading mobsets from data packs...");

        dataMap.values().forEach(newData -> {
            MobSetDataRegistry.get(newData.getId())
                    .ifPresentOrElse(
                            existingData -> {
                                MobSetData finalData = existingData.isReplace()
                                        ? newData
                                        : mergeMobSetData(existingData, newData);
                                MobSetDataRegistry.register(finalData);
                            },
                            () -> MobSetDataRegistry.register(newData)
                    );
            Treasure.LOGGER.debug("registered mobset data -> {}", newData.getId());
        });
    }

    private MobSetData mergeMobSetData(MobSetData existingData, MobSetData newData) {
        MobSetData result = existingData.withCount(newData.getCount());

        Map<Identifier, WeightedMob> mergedMobs = result.getMobs().stream()
                .collect(Collectors.toMap(
                        WeightedMob::id,
                        Function.identity(),
                        (oldMob, newMob) -> oldMob
                ));

        newData.getMobs().forEach(newMob ->
                mergedMobs.compute(newMob.getId(), (mobId, existingMob) ->
                        existingMob != null ? existingMob.withWeight(newMob.getWeight()) : newMob
                )
        );

        return result.withMobs(mergedMobs.values().stream().toList());
    }
}
