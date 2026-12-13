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

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * The inventory of an item, such as a pouch. Every change is written back to the item's data component.
 *
 * @author Mark Gottschling on 12/12/2026
 */
public class ItemInventory extends TreasureInventory {
	private final ItemStack holder;
	private final DataComponentType<ItemContainerContents> component;

	public ItemInventory(ItemStack holder, DataComponentType<ItemContainerContents> component, int size) {
		super(size);
		this.holder = holder;
		this.component = component;
		holder.getOrDefault(component, ItemContainerContents.EMPTY).copyInto(this.stacks);
	}

	@Override
	protected void onContentsChanged(int slot, ItemStack previousContents) {
		this.holder.set(this.component, getContents());
	}

	@Override
	public boolean isValid(int slot, ItemResource resource) {
		return resource.toStack().canFitInsideContainerItems();
	}
}
