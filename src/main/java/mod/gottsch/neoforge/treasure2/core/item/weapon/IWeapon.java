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
package mod.gottsch.neoforge.treasure2.core.item.weapon;

import java.util.function.Consumer;
import java.text.DecimalFormat;

import mod.gottsch.neoforge.treasure2.core.util.LangUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * @author Mark Gottschling May 24, 2023
 */
public interface IWeapon {
	static final DecimalFormat df = new DecimalFormat("###.##");

	/**
	 * Determines whether the weapon is "unique" or named. ex. The Black Sword, The
	 * Sword of Omens.
	 */
	default public boolean isUnique() {
		return false;
	}

	default public void appendStats(ItemStack stack, Level worldIn, Consumer<Component> tooltip, TooltipFlag flag) {
		if (getCriticalChance() > 0f) {
			tooltip.accept(Component.literal(LangUtil.NEWLINE));
			tooltip.accept(Component.translatable(LangUtil.tooltip("weapons.power_attack_chance"), df.format(getCriticalChance()))
					.withStyle(ChatFormatting.AQUA));
			tooltip.accept(Component.translatable(LangUtil.tooltip("weapons.power_attack_damage"), df.format(getCriticalDamage()))
					.withStyle(ChatFormatting.AQUA));
			tooltip.accept(Component.literal(LangUtil.NEWLINE));
		}
	}

	default public void appendHoverExtras(ItemStack stack, Level level, Consumer<Component> tooltip, TooltipFlag flag) {
		// override in unique weapons to add lore
	}

	float getCriticalChance();

	void setCriticalChance(float criticalChance);

	float getCriticalDamage();

	void setCriticalDamage(float criticalDamage);
}
