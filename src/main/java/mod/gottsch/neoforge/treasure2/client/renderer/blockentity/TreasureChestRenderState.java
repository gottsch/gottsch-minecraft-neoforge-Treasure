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
package mod.gottsch.neoforge.treasure2.client.renderer.blockentity;

import java.util.ArrayList;
import java.util.List;

import mod.gottsch.neoforge.treasure2.core.lock.LockSlot;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;

/**
 * What a chest looks like in one frame.
 *
 * @author Mark Gottschling on 12/13/2026
 */
public class TreasureChestRenderState extends BlockEntityRenderState {
	public Direction facing = Direction.NORTH;
	public float ageInTicks;
	/** how far the lid is open, 0 to 1 */
	public float lidAngle;
	/** how far the chest's other moving part has moved: a latch, handle, flap or lock */
	public float extraAngle;
	/** how far the bone chest's skull has moved */
	public float skullPosition;
	/** the locks still on the chest */
	public final List<Lock> locks = new ArrayList<>();

	public boolean hasLock(int slotIndex) {
		for (Lock lock : locks) {
			if (lock.slot().getIndex() == slotIndex) {
				return true;
			}
		}
		return false;
	}

	/**
	 * @author Mark Gottschling on 12/13/2026
	 */
	public record Lock(LockSlot slot, ItemStackRenderState item) {}
}
