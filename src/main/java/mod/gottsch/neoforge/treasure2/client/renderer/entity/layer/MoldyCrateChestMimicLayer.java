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
package mod.gottsch.neoforge.treasure2.client.renderer.entity.layer;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import mod.gottsch.neoforge.treasure2.client.renderer.entity.state.MimicRenderState;
import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.client.model.entity.MoldyCrateChestMimicModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.Identifier;

public class MoldyCrateChestMimicLayer extends EyesLayer<MimicRenderState, MoldyCrateChestMimicModel> {
    private static final RenderType EYES = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Treasure.MODID, "textures/entity/mob/moldy_crate_chest_mimic_eyes.png"));

    public MoldyCrateChestMimicLayer(RenderLayerParent<MimicRenderState, MoldyCrateChestMimicModel> layer) {
        super(layer);
    }

    @Override
    public RenderType renderType() {
        return EYES;
    }
}
