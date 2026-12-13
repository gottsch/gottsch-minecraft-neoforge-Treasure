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
package mod.gottsch.neoforge.treasure2.core.inventory;

import com.mojang.serialization.Dynamic;
import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.core.util.LegacyItems;
import net.minecraft.SharedConstants;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

import java.util.List;

/**
 * An inventory of item stacks. It is saved in the layout of 1.21.1's {@code ItemStackHandler}, so the chests of an older
 * world keep their contents.
 *
 * @author Mark Gottschling on 12/12/2026
 */
public class TreasureInventory extends ItemStacksResourceHandler {
	private static final String SIZE_TAG = "Size";
	private static final String ITEMS_TAG = "Items";
	/** missing from inventories saved in 1.21.1 */
	private static final String DATA_VERSION_TAG = "DataVersion";

	public TreasureInventory(int size) {
		super(size);
	}

	public int getSlots() {
		return size();
	}

	/**
	 * @return a copy of the stack: call {@link #setStackInSlot} to change what the slot holds
	 */
	public ItemStack getStackInSlot(int slot) {
		return getResource(slot).toStack(getAmountAsInt(slot));
	}

	public void setStackInSlot(int slot, ItemStack stack) {
		set(slot, ItemResource.of(stack), stack.getCount());
	}

	/**
	 * Replaces everything in the inventory. Contents beyond the last slot are dropped.
	 */
	public void setContents(ItemContainerContents contents) {
		NonNullList<ItemStack> stacks = NonNullList.withSize(size(), ItemStack.EMPTY);
		contents.copyInto(stacks);
		for (int slot = 0; slot < stacks.size(); slot++) {
			setStackInSlot(slot, stacks.get(slot));
		}
	}

	/**
	 * @return everything in the inventory, whether or not it can be taken out right now
	 */
	public ItemContainerContents getContents() {
		return ItemContainerContents.fromItems(this.stacks);
	}

	@Override
	public void serialize(ValueOutput output) {
		output.putInt(SIZE_TAG, this.stacks.size());
		output.putInt(DATA_VERSION_TAG, SharedConstants.getCurrentVersion().dataVersion().version());
		ValueOutput.TypedOutputList<ItemStackWithSlot> items = output.list(ITEMS_TAG, ItemStackWithSlot.CODEC);
		for (int slot = 0; slot < this.stacks.size(); slot++) {
			ItemStack stack = this.stacks.get(slot);
			if (!stack.isEmpty()) {
				items.add(new ItemStackWithSlot(slot, stack));
			}
		}
	}

	@Override
	public void deserialize(ValueInput input) {
		NonNullList<ItemStack> loaded = NonNullList.withSize(input.getIntOr(SIZE_TAG, this.stacks.size()), ItemStack.EMPTY);
		List<ItemStackWithSlot> items = input.getInt(DATA_VERSION_TAG).isPresent()
				? input.listOrEmpty(ITEMS_TAG, ItemStackWithSlot.CODEC).stream().toList()
				: readLegacyItems(input);
		for (ItemStackWithSlot item : items) {
			if (item.isValidInContainer(loaded.size())) {
				loaded.set(item.slot(), item.stack());
			}
		}
		setStacks(loaded);
	}

	private static List<ItemStackWithSlot> readLegacyItems(ValueInput input) {
		var ops = input.lookup().createSerializationContext(NbtOps.INSTANCE);
		return input.listOrEmpty(ITEMS_TAG, CompoundTag.CODEC).stream()
				.flatMap(tag -> {
					Dynamic<Tag> upgraded = LegacyItems.upgrade(new Dynamic<Tag>(NbtOps.INSTANCE, tag));
					return ItemStackWithSlot.CODEC.parse(ops, upgraded.getValue())
							.resultOrPartial(error -> Treasure.LOGGER.error("can't read item {} -> {}", tag, error))
							.stream();
				})
				.toList();
	}
}
