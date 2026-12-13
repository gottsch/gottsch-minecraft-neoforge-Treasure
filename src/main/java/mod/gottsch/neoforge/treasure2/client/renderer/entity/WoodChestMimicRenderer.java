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
import mod.gottsch.neoforge.treasure2.client.model.entity.WoodChestMimicModel;
import mod.gottsch.neoforge.treasure2.client.renderer.entity.layer.WoodChestMimicLayer;
import mod.gottsch.neoforge.treasure2.core.entity.monster.WoodChestMimic;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class WoodChestMimicRenderer extends MimicRenderer<WoodChestMimic, WoodChestMimicModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Treasure.MODID, "textures/entity/mob/wood_chest_mimic.png");

    public WoodChestMimicRenderer(EntityRendererProvider.Context context) {
        super(context, new WoodChestMimicModel(context.bakeLayer(WoodChestMimicModel.LAYER_LOCATION)), TEXTURE);
        this.addLayer(new WoodChestMimicLayer(this));
    }
}
