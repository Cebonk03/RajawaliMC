// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.entity.Horse;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Mule;

public class CraftMule extends CraftChestedHorse implements Mule
{
    public CraftMule(final CraftServer server, final net.minecraft.world.entity.animal.equine.Mule entity) {
        super(server, entity);
    }
    
    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.MULE;
    }
}
