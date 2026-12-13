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
package mod.gottsch.neoforge.treasure2.client.renderer.entity.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * What a mob that swings its arm looks like in one frame.
 *
 * @author Mark Gottschling on 12/13/2026
 */
public class HumanlikeRenderState extends LivingEntityRenderState {
    /** how far through the swing it is, 0 to 1 */
    public float attackTime;
}
