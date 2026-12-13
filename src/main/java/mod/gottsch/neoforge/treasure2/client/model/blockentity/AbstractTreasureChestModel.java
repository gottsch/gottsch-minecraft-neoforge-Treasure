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
package mod.gottsch.neoforge.treasure2.client.model.blockentity;

import java.util.function.Function;

import mod.gottsch.neoforge.treasure2.client.renderer.blockentity.TreasureChestRenderState;
import mod.gottsch.neoforge.treasure2.core.block.entity.AbstractTreasureChestBlockEntity;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * @author Mark Gottschling on Aug 24, 2020
 *
 */
public abstract class AbstractTreasureChestModel extends Model<TreasureChestRenderState> {

	public AbstractTreasureChestModel(ModelPart root) {
		super(root, RenderTypes::entitySolid);
	}

	public AbstractTreasureChestModel(ModelPart root, Function<Identifier, RenderType> renderType) {
		super(root, renderType);
	}

	public abstract ModelPart getLid();

	/**
	 * Modifies the max angle that the lid can swing: 180 degrees divided by this.
	 */
	public float getAngleModifier() {
		return 2.0F;
	}

	/**
	 * Reads how far the chest's moving parts have moved. Chests with more than a lid add theirs.
	 */
	public void extractAngles(AbstractTreasureChestBlockEntity blockEntity, TreasureChestRenderState state, float partialTicks) {
		state.lidAngle = Mth.lerp(partialTicks, blockEntity.prevLidAngle, blockEntity.lidAngle);
	}

	/**
	 * Moves the parts. One model draws every chest of its kind, so each part has to be set every time.
	 */
	@Override
	public void setupAnim(TreasureChestRenderState state) {
		super.setupAnim(state);
		getLid().xRot = -turn(state.lidAngle);
	}

	/**
	 * @param amount how far a part has moved, 0 to 1
	 * @return its rotation in radians, slowing toward the end
	 */
	protected float turn(float amount) {
		float left = 1.0F - amount;
		return (1.0F - left * left * left) * Mth.PI / getAngleModifier();
	}
}
