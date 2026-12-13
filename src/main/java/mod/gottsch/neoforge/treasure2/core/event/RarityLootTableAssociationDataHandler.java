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
import mod.gottsch.neoforge.treasure2.core.rarity.RarityLootTableAssociation;
import mod.gottsch.neoforge.treasure2.core.registry.RarityLootTableAssociationRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;

import java.util.Map;

/**
 * Handles loading custom rarity loot table association data from data packs.
 * @author by Mark Gottschling on 8/28/2025
 */
@EventBusSubscriber(modid = Treasure.MODID)
public class RarityLootTableAssociationDataHandler extends SimpleJsonResourceReloadListener<RarityLootTableAssociation> {

    private static final String DATA_DIRECTORY = "rarity_associations/loot_table";

    public RarityLootTableAssociationDataHandler() {
        super(RarityLootTableAssociation.CODEC, FileToIdConverter.json(DATA_DIRECTORY));
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddServerReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(Treasure.MODID, DATA_DIRECTORY), new RarityLootTableAssociationDataHandler());
    }

    @Override
    protected void apply(Map<Identifier, RarityLootTableAssociation> dataMap, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        Treasure.LOGGER.info("loading rarity loot table associations from data packs...");

        RarityLootTableAssociationRegistry.clear();

        dataMap.values().forEach(RarityLootTableAssociationRegistry::register);
    }
}
