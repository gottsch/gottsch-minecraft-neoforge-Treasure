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

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.client.model.blockentity.CauldronChestModel;
import mod.gottsch.neoforge.treasure2.core.lock.LockSlot;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class CauldronChestRenderer extends AbstractChestBlockEntityRenderer {
	public static final Identifier CAULDRON_CHEST_RENDERER_ATLAS_TEXTURE = Identifier.fromNamespaceAndPath(Treasure.MODID, "entity/chest/cauldron_chest");

	public CauldronChestRenderer(BlockEntityRendererProvider.Context context) {
		super(context, new CauldronChestModel(context.bakeLayer(CauldronChestModel.LAYER_LOCATION)), CAULDRON_CHEST_RENDERER_ATLAS_TEXTURE);
	}

	@Override
	public void updateLockRotation(PoseStack matrixStack, LockSlot slot) {
		matrixStack.mulPose(Axis.XP.rotationDegrees(90));
		matrixStack.mulPose(Axis.ZP.rotationDegrees(slot.getRotation()));
	}

	@Override
	public float getLockScaleModifier() {
		return 0.35F;
	}
}
