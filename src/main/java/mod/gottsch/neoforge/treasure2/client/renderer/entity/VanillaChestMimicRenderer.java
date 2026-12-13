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
package mod.gottsch.neoforge.treasure2.client.renderer.entity;

import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.client.model.entity.VanillaChestMimicModel;
import mod.gottsch.neoforge.treasure2.client.renderer.entity.layer.VanillaChestMimicLayer;
import mod.gottsch.neoforge.treasure2.core.entity.monster.VanillaChestMimic;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class VanillaChestMimicRenderer extends MimicRenderer<VanillaChestMimic, VanillaChestMimicModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Treasure.MODID, "textures/entity/mob/vanilla_chest_mimic.png");

    public VanillaChestMimicRenderer(EntityRendererProvider.Context context) {
        super(context, new VanillaChestMimicModel(context.bakeLayer(VanillaChestMimicModel.LAYER_LOCATION)), TEXTURE);
        this.addLayer(new VanillaChestMimicLayer(this));
    }
}
