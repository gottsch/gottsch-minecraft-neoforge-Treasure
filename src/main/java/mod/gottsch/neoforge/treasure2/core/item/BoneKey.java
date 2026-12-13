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
package mod.gottsch.neoforge.treasure2.core.item;


import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import mod.gottsch.neoforge.treasure2.core.block.entity.AbstractTreasureChestBlockEntity;
import mod.gottsch.neoforge.treasure2.core.block.entity.BoneChestBlockEntity;
import mod.gottsch.neoforge.treasure2.core.block.entity.ITreasureChestBlockEntity;
import mod.gottsch.neoforge.treasure2.core.lock.LockState;
import mod.gottsch.neoforge.treasure2.core.util.LangUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;


/**
 *
 * @author Mark Gottschling on Sep 28, 2022
 *
 */
public class BoneKey extends KeyItem {

	public BoneKey(Properties properties) {
		super(properties);
	}

	public BoneKey(Item.Properties properties, int durability) {
		super(properties, durability);
	}

	/**
	 * Format: (Additions)
	 *
	 * Specials: [text] [color=gold]
	 */
	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, display, tooltip, flag);

		tooltip.accept(
				Component.translatable(LangUtil.tooltip("key_lock.specials"),
						ChatFormatting.GOLD + Component.translatable(LangUtil.tooltip("key_lock.bone_key.specials")).getString())
		);
	}

	@Override
	protected boolean useKeyOnLock(UseOnContext context, Block block, BlockState state, BlockPos chestPos, ITreasureChestBlockEntity blockEntity, LockState lockState) {
		BoneChestBlockEntity boneChestBlockEntity = (BoneChestBlockEntity)blockEntity;

		if (boneChestBlockEntity.isLocked()) {
			if (unlock(context.getLevel(), lockState.getLock().orElseThrow())) {
				doUnlock(context, boneChestBlockEntity, lockState);
				boneChestBlockEntity.updateAttachmentAndSync();
				return false; // key not broken, successfully unlocked
			}
			return true; // key broken, unlock failed
		} else {
			// lock the chest
			boneChestBlockEntity.setLocked(true);
			boneChestBlockEntity.updateAttachmentAndSync();
			boneChestBlockEntity.sendUpdates();
			return false; // key not broken, successfully locked
		}

	}

	/**
	 *
	 * @param context
	 * @param chestTileEntity
	 * @param lockState
	 */
	@Override
	public void doUnlock(UseOnContext context, ITreasureChestBlockEntity chestTileEntity, LockState lockState) {
		LockItem lock = lockState.getLock().orElseThrow();
		lock.doUnlock(context.getLevel(), context.getPlayer(), context.getClickedPos(), lockState);
		// NOTE does not drop the lock

		// sync the cleared lock state to all tracking clients
		if (chestTileEntity instanceof AbstractTreasureChestBlockEntity be) {
			be.sendUpdates();
		}
	}
}
