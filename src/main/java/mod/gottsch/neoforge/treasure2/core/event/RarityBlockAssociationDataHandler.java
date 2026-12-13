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
import mod.gottsch.neoforge.treasure2.core.rarity.RarityTagAssociation;
import mod.gottsch.neoforge.treasure2.core.registry.RarityTagAssociationRegistry;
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
 * Handles loading custom rarity block association data from data packs.
 * @author by Mark Gottschling on 8/25/2025
 */
@EventBusSubscriber(modid = Treasure.MODID)
public class RarityBlockAssociationDataHandler extends SimpleJsonResourceReloadListener<RarityTagAssociation> {

    private static final String DATA_DIRECTORY = "rarity_associations/block";

    public RarityBlockAssociationDataHandler() {
        super(RarityTagAssociation.CODEC, FileToIdConverter.json(DATA_DIRECTORY));
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddServerReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(Treasure.MODID, DATA_DIRECTORY), new RarityBlockAssociationDataHandler());
    }

    @Override
    protected void apply(Map<Identifier, RarityTagAssociation> dataMap, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        Treasure.LOGGER.info("loading rarity block associations from data packs...");

        RarityTagAssociationRegistry.Blocks.clear();

        dataMap.forEach((location, association) -> {
            Path path = Paths.get(location.getPath());
            if (path.getNameCount() > 1) {
                String typeKey = path.subpath(0, path.getNameCount() - 1).toString();
                RarityTagAssociationRegistry.Blocks.register(typeKey, association);
            }
        });
    }
}
