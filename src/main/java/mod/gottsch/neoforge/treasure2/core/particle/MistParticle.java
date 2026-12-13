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
package mod.gottsch.neoforge.treasure2.core.particle;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

/**
 *
 * @author Mark Gottschling on 2021
 *
 */
public class MistParticle extends AbstractMistParticle {

	public MistParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite, double velocityX, double velocityY, double velocityZ) {
		super(level, x, y, z, sprite);
		init();
	}

	public static class Provider implements ParticleProvider<SimpleParticleType> {
		/*
		 * contains a list of textures; choose one using either
		 * particle.pickSprite(spriteSet); or newParticle.selectSpriteWithAge(spriteSet);
		 */
		private final SpriteSet spriteSet;

		/**
		 *
		 * @param sprite
		 */
		public Provider(SpriteSet sprite) {
			this.spriteSet = sprite;
		}

		/**
		 *
		 */
		@Override
		public Particle createParticle(SimpleParticleType particleType, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
			MistParticle particle = new MistParticle(level, x, y, z, spriteSet.get(random), xSpeed, ySpeed, zSpeed);
			return particle;
		}
	}
}
