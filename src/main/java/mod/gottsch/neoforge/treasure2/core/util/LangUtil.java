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
package mod.gottsch.neoforge.treasure2.core.util;

import mod.gottsch.neoforge.treasure2.Treasure;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import org.apache.commons.lang3.StringUtils;

import java.util.function.Consumer;

/**
 * 
 * @author Mark Gottschling on Nov 13, 2022
 *
 */
public class LangUtil {
	public static final String NEWLINE = "";
	public static final String INDENT2 = "  ";
	public static final String INDENT4 = "    ";
	
	/**
	 * 
	 * @param tooltip
	 * @param consumer
	 */
	public static void appendAdvancedHoverText(String modid, Consumer<Component> tooltip, TooltipFlag flag, Consumer<Consumer<Component>> consumer) {
		if (!flag.hasShiftDown()) {
			tooltip.accept(Component.literal(NEWLINE));
			tooltip.accept(Component.translatable(tooltip(modid, "hold_shift")).withStyle(ChatFormatting.GRAY));
			tooltip.accept(Component.literal(LangUtil.NEWLINE));
		}
		else {
			consumer.accept(tooltip);
		}
	}

    public static String name(String modid, String prefix, String suffix) {
    	return StringUtils.stripEnd(prefix.trim(), ".")
    			+ "."
    			+ modid
    			+ "."
    			+ StringUtils.stripStart(suffix.trim(), ".");
    }
    
    public static String item(String modid, String suffix) {
    	return name(modid, "item", suffix);
    }
    
    public static String tooltip(String modid, String suffix) {
    	return name(modid, "tooltip", suffix);
    }
    
    public static String screen(String modid, String suffix) {
    	return name(modid, "screen", suffix);
    }

	public static String chat(String modid, String suffix) {
		return name(modid, "chat", suffix);
	}
	
	/**
	 * this is Treasure's extended methods
	 */
	public static void appendAdvancedHoverText(Consumer<Component> tooltip, TooltipFlag flag, Consumer<Consumer<Component>> consumer) {
		LangUtil.appendAdvancedHoverText(Treasure.MODID, tooltip, flag, consumer);
	}
	
    public static String name(String prefix, String suffix) {
    	return name(Treasure.MODID, prefix, suffix);
    }
    
    /**
     * 
     * @param suffix
     * @return
     */
    public static String item(String suffix) {
    	return name(Treasure.MODID, "item", suffix);
    }
    
    public static String tooltip(String suffix) {
    	return name(Treasure.MODID, "tooltip", suffix);
    }
    
    public static String screen(String suffix) {
    	return name(Treasure.MODID, "screen", suffix);
    }

	public static String chat(String suffix) {
		return name(Treasure.MODID, "chat", suffix);
	}
}
