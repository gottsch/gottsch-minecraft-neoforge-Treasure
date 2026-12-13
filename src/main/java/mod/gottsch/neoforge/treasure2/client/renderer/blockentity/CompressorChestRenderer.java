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
import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.client.model.blockentity.CompressorChestModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.joml.Vector3d;

public class CompressorChestRenderer extends AbstractChestBlockEntityRenderer {
	public static final Identifier COMPRESSOR_CHEST_RENDERER_ATLAS_TEXTURE = Identifier.fromNamespaceAndPath(Treasure.MODID, "entity/chest/compressor_chest");

	public CompressorChestRenderer(BlockEntityRendererProvider.Context context) {
		super(context, new CompressorChestModel(context.bakeLayer(CompressorChestModel.LAYER_LOCATION)), COMPRESSOR_CHEST_RENDERER_ATLAS_TEXTURE);
	}

	@Override
	public void updateScale(PoseStack poseStack) {
		poseStack.scale(0.5F, 0.5F, 0.5F);
	}

	@Override
	public void updateTranslation(PoseStack poseStack) {
		final Vector3d TRANSLATION_OFFSET = new Vector3d(0.5, 0.75, 0.5);
		poseStack.translate(TRANSLATION_OFFSET.x, TRANSLATION_OFFSET.y, TRANSLATION_OFFSET.z);
	}

	@Override
	public float getLockScaleModifier() {
		return 0.20F;
	}
}
