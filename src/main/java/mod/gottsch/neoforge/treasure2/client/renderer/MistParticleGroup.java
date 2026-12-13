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
package mod.gottsch.neoforge.treasure2.client.renderer;

import mod.gottsch.neoforge.treasure2.Treasure;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;

/**
 * Draws every mist particle, even when its middle is off screen. Minecraft stops drawing a particle as soon as its
 * middle leaves the view, and mist is wide enough that it would visibly blink out at the edges.
 *
 * @author Mark Gottschling on 12/13/2026
 */
@EventBusSubscriber(modid = Treasure.MODID, value = Dist.CLIENT)
public class MistParticleGroup extends ParticleGroup<SingleQuadParticle> {
    public static final ParticleRenderType TYPE = new ParticleRenderType("TREASURE2_MIST");

    private final QuadParticleRenderState renderState = new QuadParticleRenderState();

    public MistParticleGroup(ParticleEngine engine) {
        super(engine);
    }

    @SubscribeEvent
    public static void registerGroup(RegisterParticleGroupsEvent event) {
        event.register(TYPE, MistParticleGroup::new);
    }

    @Override
    public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTickTime) {
        for (SingleQuadParticle particle : particles) {
            particle.extract(renderState, camera, partialTickTime);
        }
        return renderState;
    }
}
