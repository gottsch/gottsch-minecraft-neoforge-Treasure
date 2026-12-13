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
package mod.gottsch.neoforge.treasure2.core.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import net.minecraft.SharedConstants;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Items saved by Treasure2 for Minecraft 1.21.1, inside its chests, key rings and pouches. Minecraft upgrades the items
 * of a world it opens, but it doesn't know that Treasure2's own data holds items. Without this, an item whose data
 * changed since, such as an enchanted one, can't be read and is lost.
 *
 * @author Mark Gottschling on 12/12/2026
 */
public final class LegacyItems {
	/** the data version of Minecraft 1.21.1 */
	private static final int MC_1_21_1 = 3955;

	/** Reads and writes as {@link ItemContainerContents#CODEC}, and upgrades contents that it can't read. */
	public static final Codec<ItemContainerContents> CONTENTS_CODEC = new Codec<>() {
		@Override
		public <T> DataResult<Pair<ItemContainerContents, T>> decode(DynamicOps<T> ops, T input) {
			DataResult<Pair<ItemContainerContents, T>> result = ItemContainerContents.CODEC.decode(ops, input);
			if (result.isSuccess()) {
				return result;
			}
			Dynamic<T> slots = new Dynamic<>(ops, input);
			Dynamic<T> upgraded = slots.createList(slots.asStream().map(slot -> slot.update("item", LegacyItems::upgrade)));
			DataResult<Pair<ItemContainerContents, T>> upgradedResult = ItemContainerContents.CODEC.decode(upgraded);
			return upgradedResult.isSuccess() ? upgradedResult : result;
		}

		@Override
		public <T> DataResult<T> encode(ItemContainerContents contents, DynamicOps<T> ops, T prefix) {
			return ItemContainerContents.CODEC.encode(contents, ops, prefix);
		}
	};

	private LegacyItems() {}

	/**
	 * Upgrades one saved item stack from Minecraft 1.21.1.
	 */
	public static <T> Dynamic<T> upgrade(Dynamic<T> stack) {
		return DataFixers.getDataFixer().update(References.ITEM_STACK, stack, MC_1_21_1,
				SharedConstants.getCurrentVersion().dataVersion().version());
	}
}
