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
package mod.gottsch.neoforge.treasure2.core.item;

import java.util.function.Consumer;
import mod.gottsch.neoforge.treasure2.core.util.LangUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;


/**
 *
 * @author Mark Gottschling on Sep 11, 2020
 *
 */
public class LightningKey extends KeyItem {

	public LightningKey(Item.Properties properties) {
		this(properties, DEFAULT_MAX_USES);
	}

	/**
	 *
	 * @param properties
	 */
	public LightningKey(Item.Properties properties, int durability) {
		super(properties, durability);
		// add the default fitsLock predicates
		addFitsLock((level, lock) -> {
			return lock.getCategory() == KeyLockCategory.ELEMENTAL;
		});
	}

	@Override
	public void appendHoverSpecials(ItemStack stack, Level level, Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(
				Component.translatable(LangUtil.tooltip("key_lock.specials"),
						ChatFormatting.GOLD + Component.translatable(LangUtil.tooltip("key_lock.lightning_key.specials")).getString())
		);
	}
}
