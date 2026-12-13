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
package mod.gottsch.neoforge.treasure2.client;

import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.core.particle.BillowingMistParticle;
import mod.gottsch.neoforge.treasure2.core.particle.BlackSporeParticle;
import mod.gottsch.neoforge.treasure2.core.particle.CoinParticle;
import mod.gottsch.neoforge.treasure2.core.particle.MistParticle;
import mod.gottsch.neoforge.treasure2.core.particle.PoisonMistParticle;
import mod.gottsch.neoforge.treasure2.core.particle.SpanishMossParticle;
import mod.gottsch.neoforge.treasure2.core.particle.WispParticle;
import mod.gottsch.neoforge.treasure2.core.particle.WitherMistParticle;
import mod.gottsch.neoforge.treasure2.core.particle.TreasureParticles;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * Says how each of Treasure2's particles is drawn.
 *
 * @author Mark Gottschling on 12/12/2026
 */
@EventBusSubscriber(modid = Treasure.MODID, value = Dist.CLIENT)
public class TreasureParticleProviders {
	@SubscribeEvent
	public static void registerFactories(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(TreasureParticles.SPANISH_MOSS_PARTICLE.get(), SpanishMossParticle.Provider::new);
		event.registerSpriteSet(TreasureParticles.MIST_PARTICLE.get(), MistParticle.Provider::new);
		event.registerSpriteSet(TreasureParticles.BILLOWING_MIST_PARTICLE.get(), BillowingMistParticle.Provider::new);
		event.registerSpriteSet(TreasureParticles.POISON_MIST_PARTICLE.get(), PoisonMistParticle.Provider::new);
		event.registerSpriteSet(TreasureParticles.WITHER_MIST_PARTICLE.get(), WitherMistParticle.Provider::new);

		event.registerSpriteSet(TreasureParticles.COPPER_COIN_PARTICLE.get(), CoinParticle.Provider::new);
		event.registerSpriteSet(TreasureParticles.SILVER_COIN_PARTICLE.get(), CoinParticle.Provider::new);
		event.registerSpriteSet(TreasureParticles.GOLD_COIN_PARTICLE.get(), CoinParticle.Provider::new);

		event.registerSpriteSet(TreasureParticles.BLACK_SPORE_PARTICLE.get(), BlackSporeParticle.Provider::new);
		event.registerSpriteSet(TreasureParticles.WISP_PARTICLE.get(), WispParticle.Provider::new);
	}
}
