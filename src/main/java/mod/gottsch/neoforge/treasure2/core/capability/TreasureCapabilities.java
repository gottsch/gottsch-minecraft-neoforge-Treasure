package mod.gottsch.neoforge.treasure2.core.capability;

import mod.gottsch.neoforge.treasure2.Treasure;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * @author by Mark Gottschling on 12/1/2025
 */
public class TreasureCapabilities {

    // defines the Sided Block Capability for item storage.
    // this allows hoppers and other blocks to interact with our inventory from different sides.
    public static final BlockCapability<ResourceHandler<ItemResource>, Direction> ITEM_HANDLER_BLOCK =
            BlockCapability.createSided(
                    Identifier.fromNamespaceAndPath(Treasure.MODID, "inventory_handler"),
                    ResourceHandler.asClass()
            );

}
