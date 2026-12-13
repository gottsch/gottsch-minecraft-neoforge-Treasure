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

import mod.gottsch.neoforge.treasure2.client.model.entity.MimicModel;
import mod.gottsch.neoforge.treasure2.client.renderer.entity.state.MimicRenderState;
import mod.gottsch.neoforge.treasure2.core.entity.monster.Mimic;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/**
 * Draws a mimic. Each kind brings its own model and texture.
 *
 * @author Mark Gottschling on 12/13/2026
 */
public abstract class MimicRenderer<T extends Mimic, M extends MimicModel> extends MobRenderer<T, MimicRenderState, M> {
    private final Identifier texture;

    protected MimicRenderer(EntityRendererProvider.Context context, M model, Identifier texture) {
        super(context, model, 0.5F);
        this.texture = texture;
    }

    @Override
    public MimicRenderState createRenderState() {
        return new MimicRenderState();
    }

    @Override
    public void extractRenderState(T mimic, MimicRenderState state, float partialTicks) {
        super.extractRenderState(mimic, state, partialTicks);
        state.hasTarget = mimic.hasTarget();
    }

    @Override
    public Identifier getTextureLocation(MimicRenderState state) {
        return texture;
    }
}
