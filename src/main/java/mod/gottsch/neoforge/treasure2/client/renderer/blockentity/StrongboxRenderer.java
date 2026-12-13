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

import mod.gottsch.neoforge.treasure2.client.model.blockentity.AbstractTreasureChestModel;
import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.client.model.blockentity.StrongboxModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class StrongboxRenderer extends AbstractChestBlockEntityRenderer {
	public static final Identifier IRON_STRONGBOX_RENDERER_ATLAS_TEXTURE = Identifier.fromNamespaceAndPath(Treasure.MODID, "entity/chest/iron_strongbox");
	public static final Identifier GOLD_STRONGBOX_RENDERER_ATLAS_TEXTURE = Identifier.fromNamespaceAndPath(Treasure.MODID, "entity/chest/gold_strongbox");

	public StrongboxRenderer(BlockEntityRendererProvider.Context context) {
		super(context, new StrongboxModel(context.bakeLayer(StrongboxModel.LAYER_LOCATION)), IRON_STRONGBOX_RENDERER_ATLAS_TEXTURE);
	}

	public StrongboxRenderer(BlockEntityRendererProvider.Context context, AbstractTreasureChestModel model, Identifier texture) {
		super(context, model, texture);
	}

	public static StrongboxRenderer createGold(BlockEntityRendererProvider.Context context) {
		return new StrongboxRenderer(context,
				new StrongboxModel(context.bakeLayer(StrongboxModel.LAYER_LOCATION)),
				GOLD_STRONGBOX_RENDERER_ATLAS_TEXTURE);
	}

	@Override
	public float getLockScaleModifier() {
		return 0.25F;
	}
}
