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

import net.minecraft.world.inventory.Slot;
import mod.gottsch.neoforge.treasure2.core.item.TreasureItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

/**
 *
 * @author Mark Gottschling on Jan 16, 2018
 *
 */
public class PouchContainerMenu extends AbstractTreasureContainerMenu implements ITreasureContainer {

	private static final int INVENTORY_SIZE = 9;

	/**
	 * Client-side constructor used by the MenuType factory.
	 */
	public PouchContainerMenu(int windowId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
		this(windowId, playerInventory, new TreasureInventory(INVENTORY_SIZE));
	}

	public PouchContainerMenu(int windowId, Inventory playerInventory, TreasureInventory itemHandler) {
		super(windowId, TreasureContainers.POUCH_CONTAINER.get(), playerInventory, itemHandler);

		// set the dimensions
		setHotbarYPos(176);
		setPlayerInventoryYPos(118);

		// set the dimensions
		setMenuInventoryColumnCount(3);
		setMenuInventoryRowCount(3);
		setMenuInventoryXPos(8 + getSlotXSpacing() * 3);
		setMenuInventoryYPos(52);

		// build the container
		buildContainer();
	}

	/**
	 * Pouch prevents the held slot (which contains the pouch itself) from being moved.
	 */
	@Override
	public void buildHotbar(Inventory inventory) {
		for (int x = 0; x < HOTBAR_SLOT_COUNT; x++) {
			int slotNumber = x;
			if (slotNumber == playerInventory.getSelectedSlot() && playerInventory.getItem(Inventory.SLOT_OFFHAND).getItem() != TreasureItems.POUCH.get()) {
				addSlot(new NoSlotItemHandler(inventory, slotNumber, getHotbarXPos() + getSlotXSpacing() * x, getHotbarYPos()));
			}
			else {
				addSlot(new Slot(inventory, slotNumber, getHotbarXPos() + getSlotXSpacing() * x, getHotbarYPos()));
			}
		}
	}

	/**
	 *
	 */
	@Override
	public void buildContainerInventory() {
		for (int y = 0; y < getMenuInventoryRowCount(); y++) {
			for (int x = 0; x < getMenuInventoryColumnCount(); x++) {
				int slotNumber = (y * getMenuInventoryColumnCount()) + x;
				int xpos = getMenuInventoryXPos() + x * getSlotXSpacing();
				int ypos = getMenuInventoryYPos() + y * getSlotYSpacing();
				// pouches use PouchSlot
				addSlot(new PouchSlotItemHandler(this.itemHandler, slotNumber, xpos, ypos));
			}
		}
	}

	@Override
	public int getMenuInventorySlotCount() {
		return INVENTORY_SIZE;
	}
}
