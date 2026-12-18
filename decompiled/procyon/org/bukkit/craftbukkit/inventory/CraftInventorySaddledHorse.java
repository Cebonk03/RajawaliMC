// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.Container;
import org.bukkit.inventory.SaddledHorseInventory;

public class CraftInventorySaddledHorse extends CraftInventorySaddledMount implements SaddledHorseInventory
{
    public CraftInventorySaddledHorse(final Container inventory, final Container bodyArmorInventory, final Container saddleInventory) {
        super(inventory, bodyArmorInventory, saddleInventory);
    }
}
