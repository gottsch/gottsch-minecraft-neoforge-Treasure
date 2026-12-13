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
import mod.gottsch.neoforge.treasure2.core.rarity.RarityOrderSet;
import mod.gottsch.neoforge.treasure2.core.registry.RarityOrderRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/**
 * Handles loading custom rarity order set data from data packs.
 * @author by Mark Gottschling on 9/4/2025
 */
@EventBusSubscriber(modid = Treasure.MODID)
public class RarityOrderSetDataHandler extends SimpleJsonResourceReloadListener<RarityOrderSet> {

    private static final String DATA_DIRECTORY = "rarity_order_sets";
    private static final String CORE_DIRECTORY = "core";

    public RarityOrderSetDataHandler() {
        super(RarityOrderSet.CODEC, FileToIdConverter.json(DATA_DIRECTORY));
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddServerReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(Treasure.MODID, DATA_DIRECTORY), new RarityOrderSetDataHandler());
    }

    @Override
    protected void apply(Map<Identifier, RarityOrderSet> dataMap, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        Treasure.LOGGER.info("loading rarity order sets from data packs...");

        RarityOrderRegistry.clear();

        dataMap.forEach((location, rarityOrderSet) -> {
            Path path = Paths.get(location.getPath());
            String parentKey = path.getName(0).toString().trim().toLowerCase();
            if (CORE_DIRECTORY.equalsIgnoreCase(parentKey)) {
                rarityOrderSet.rarityOrders().forEach(RarityOrderRegistry::registerCore);
                RarityOrderRegistry.sortCore();
            }
            // TODO: specialty orders when implemented
        });
        Treasure.LOGGER.info("loaded {} rarity order sets.", dataMap.size());
    }
}
