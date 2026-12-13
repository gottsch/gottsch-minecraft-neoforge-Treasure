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
package mod.gottsch.neoforge.treasure2.core.persistence;

import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedDataType;
import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.core.cache.TreasureChestCache;
import mod.gottsch.neoforge.treasure2.core.rarity.RarityWeightsManager;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * @author Mark Gottschling on Jan 22, 2018
 */
public class TreasureSavedData extends SavedData {

	/** the file's name before Minecraft 26.1 */
	private static final String TREASURE = Treasure.MODID;

	private static final SavedDataType<TreasureSavedData> TYPE = new SavedDataType<>(
			Identifier.fromNamespaceAndPath(Treasure.MODID, "treasure"), level -> create(), TreasureSavedData::codec);

	public static TreasureSavedData create() {
		return new TreasureSavedData();
	}

	public static TreasureSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
		Treasure.LOGGER.debug("loading treasure2 persisted data...");

		if (tag.contains(TreasureChestCache.TAG_NAME)) {
			TreasureChestCache.load(tag);
		}

		if (tag.contains(RarityWeightsManager.RARITY_SELECTOR_TAG)) {
			RarityWeightsManager.load(tag, registries);
		}

		return create();
	}

	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
		try {
			TreasureChestCache.save(tag, registries);
			Treasure.LOGGER.debug("saved chest cache to tag");

			RarityWeightsManager.save(tag, registries);
			Treasure.LOGGER.debug("saved rarity weight manager to tag");
		} catch (Exception e) {
			Treasure.LOGGER.error("an exception occurred saving treasure data:", e);
		}
		return tag;
	}

	/**
	 * There is one record for the whole world, kept with the overworld. Loading one from another dimension
	 * would replace the chests in {@link TreasureChestCache}.
	 */
	public static TreasureSavedData get(ServerLevel anyLevel) {
		ServerLevel level = anyLevel.getServer().overworld();
		return LegacySavedData.getOrImport(level, TYPE, TREASURE, codec(level));
	}

	private static Codec<TreasureSavedData> codec(ServerLevel level) {
		return CompoundTag.CODEC.xmap(tag -> load(tag, level.registryAccess()), data -> data.save(new CompoundTag(), level.registryAccess()));
	}
}
