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

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import mod.gottsch.neoforge.treasure2.client.model.blockentity.AbstractTreasureChestModel;
import mod.gottsch.neoforge.treasure2.core.block.StandardChestBlock;
import mod.gottsch.neoforge.treasure2.core.block.entity.AbstractTreasureChestBlockEntity;
import mod.gottsch.neoforge.treasure2.core.lock.LockSlot;
import mod.gottsch.neoforge.treasure2.core.lock.LockState;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Draws a chest and its locks.
 *
 * @author Mark Gottschling onJan 9, 2018
 *
 */
public abstract class AbstractChestBlockEntityRenderer implements BlockEntityRenderer<AbstractTreasureChestBlockEntity, TreasureChestRenderState> {
	private final AbstractTreasureChestModel model;
	private final SpriteId texture;
	private final SpriteGetter sprites;
	private final ItemModelResolver itemModelResolver;

	/**
	 * @param texture the chest's texture, without textures/ or .png. Everything in textures/entity/chest is on
	 *                Minecraft's chest atlas.
	 */
	protected AbstractChestBlockEntityRenderer(BlockEntityRendererProvider.Context context, AbstractTreasureChestModel model, Identifier texture) {
		this.model = model;
		this.texture = new SpriteId(Sheets.CHEST_SHEET, texture);
		this.sprites = context.sprites();
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public TreasureChestRenderState createRenderState() {
		return new TreasureChestRenderState();
	}

	@Override
	public void extractRenderState(AbstractTreasureChestBlockEntity blockEntity, TreasureChestRenderState state, float partialTicks,
			Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		Level level = blockEntity.getLevel();
		state.facing = level != null ? blockEntity.getBlockState().getValue(StandardChestBlock.FACING) : Direction.NORTH;
		state.ageInTicks = level != null ? level.getGameTime() + partialTicks : 0F;
		model.extractAngles(blockEntity, state, partialTicks);

		state.locks.clear();
		for (LockState lockState : blockEntity.getLockStates()) {
			lockState.getLock().ifPresent(lock -> {
				ItemStackRenderState item = new ItemStackRenderState();
				itemModelResolver.updateForTopItem(item, new ItemStack(lock), ItemDisplayContext.NONE, level, null, 0);
				state.locks.add(new TreasureChestRenderState.Lock(lockState.getSlot(), item));
			});
		}
	}

	@Override
	public void submit(TreasureChestRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		// initial position (centered moved up)
		updateTranslation(poseStack);
		// scaling by -1 flips the model horizontally and vertically
		poseStack.scale(-1, -1, 1);
		// adjust the scale of the model
		updateScale(poseStack);
		poseStack.mulPose(Axis.YP.rotationDegrees(-getHorizontalAngle(state.facing)));
		collector.submitModel(model, state, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, texture, sprites, 0, state.breakProgress);
		poseStack.popPose();

		submitLocks(state, poseStack, collector);
	}

	/**
	 * Override to draw no locks.
	 */
	protected void submitLocks(TreasureChestRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
		for (TreasureChestRenderState.Lock lock : state.locks) {
			LockSlot slot = lock.slot();
			poseStack.pushPose();
			// NOTE when rotating the item to match the face of chest, must adjust the amount of offset to the x,z axes
			// and not rotate() the item - rotate() just spins it in place, not around the axis of the block
			poseStack.translate(slot.getXOffset(), slot.getYOffset(), slot.getZOffset());
			updateLockRotation(poseStack, slot);
			float scale = getLockScaleModifier();
			poseStack.scale(scale, scale, scale);
			lock.item().submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}

	/**
	 * The model is defined centred on [0,0,0], so if it were drawn at the render origin, its centre would be at the
	 * corner of the block, sunk halfway into the ground.
	 */
	public void updateTranslation(PoseStack poseStack) {
		poseStack.translate(0.5, 1.5, 0.5);
	}

	public void updateScale(PoseStack poseStack) {
	}

	/**
	 * Modifies the scale of the Lock item(s): 1 is full size, 0.5 half size.
	 */
	public float getLockScaleModifier() {
		return 0.5F;
	}

	public void updateLockRotation(PoseStack poseStack, LockSlot slot) {
		poseStack.mulPose(Axis.YP.rotationDegrees(slot.getRotation()));
	}

	/**
	 * Helper method since all my models face the opposite direction of vanilla models
	 */
	private static int getHorizontalAngle(Direction facing) {
		return switch (facing) {
			case SOUTH -> 180;
			case WEST -> 90;
			case EAST -> -90;
			default -> 0;
		};
	}
}
