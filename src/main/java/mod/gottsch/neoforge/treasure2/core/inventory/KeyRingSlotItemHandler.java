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

import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import mod.gottsch.neoforge.treasure2.core.item.KeyItem;
import net.minecraft.world.item.ItemStack;

/**
 * @author Mark Gottschling on Mar 12, 2018
 *
 */
public class KeyRingSlotItemHandler extends ResourceHandlerSlot {

	/**
	 *
	 * @param inventoryIn
	 * @param index
	 * @param xPosition
	 * @param yPosition
	 */
	public KeyRingSlotItemHandler(TreasureInventory inventoryIn, int index, int xPosition, int yPosition) {
		super(inventoryIn, inventoryIn::set, index, xPosition, yPosition);
	}

	/**
	 * Check if the stack is allowed to be placed in this slot.
	 */
	@Override
	public boolean mayPlace(ItemStack stack) {
		return (stack.getItem() instanceof KeyItem);
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		return 1;
	}
}
