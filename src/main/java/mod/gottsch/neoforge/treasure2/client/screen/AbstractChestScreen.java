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
package mod.gottsch.neoforge.treasure2.client.screen;

import net.minecraft.client.renderer.RenderPipelines;

import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.core.inventory.AbstractTreasureContainerMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * ie it is moving the Config check out to the concrete classes
 * @author Mark Gottschling on Nov 20, 2022
 *
 */
public abstract class AbstractChestScreen<T extends AbstractTreasureContainerMenu> extends AbstractContainerScreen<T> {
	private static final Identifier VANILLA_BG_TEXTURE = Identifier.fromNamespaceAndPath(Treasure.MODID, "textures/gui/screen/treasure_chest.png");
	
	/** the height of a three row chest */
	protected static final int DEFAULT_CHEST_HEIGHT = 167;

	private Identifier bgTexture;
	private Inventory inventory;
	
	/**
	 * 
	 * @param containerMenu
	 * @param inventory
	 * @param name
	 */
	public AbstractChestScreen(T containerMenu, Inventory inventory, Component name) {
		this(containerMenu, inventory, name, DEFAULT_IMAGE_WIDTH, DEFAULT_CHEST_HEIGHT);
	}

	public AbstractChestScreen(T containerMenu, Inventory inventory, Component name, int imageWidth, int imageHeight) {
		super(containerMenu, inventory, name, imageWidth, imageHeight);
		this.inventory = inventory;
		this.bgTexture = VANILLA_BG_TEXTURE;
		this.inventoryLabelY = DEFAULT_CHEST_HEIGHT - 94;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getBgTexture(), leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
	}
    
    /**
     * 
     * @param guiGraphics
     * @param mouseX
     * @param mouseY
     */
    protected void extractCustomLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
		shadowLabel(guiGraphics, title, this.titleLabelX, this.titleLabelY, getCustomColor(), getCustomShadowColor());
		shadowLabel(guiGraphics, getInventory().getDisplayName(), this.inventoryLabelX, this.inventoryLabelY, getCustomColor(), getCustomShadowColor());
    }
    
    protected void shadowLabel(GuiGraphicsExtractor guiGraphics, Component title, int xpos, int ypos, int color, int shadow) {
//    	guiGraphics.text(this.font, title, xpos+1, ypos+1, shadow);
    	guiGraphics.text(this.font, title, xpos, ypos, color);
    }
    
	public Inventory getInventory() {
		return inventory;
	}
	
    /**
     * 
     * @return
     */
	public Identifier getBgTexture() {
		return bgTexture;
	}
	
	public void setBgTexture(Identifier bgTexture) {
		this.bgTexture = bgTexture;
	}
	
	/*
	 * NOTE getCustomXXX methods are only called if Config.CLIENT.gui.enableCustomChestInventoryGui is enabled.
	 */
	
	public int getCustomColor() {
		return 0;
	}

	public int getCustomShadowColor() {
		return 0;
	}
	
}
