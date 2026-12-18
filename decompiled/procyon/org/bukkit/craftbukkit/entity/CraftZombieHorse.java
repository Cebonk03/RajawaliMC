// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.entity.Horse;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ZombieHorse;

public class CraftZombieHorse extends CraftAbstractHorse implements ZombieHorse
{
    public CraftZombieHorse(final CraftServer server, final net.minecraft.world.entity.animal.equine.ZombieHorse entity) {
        super(server, entity);
    }
    
    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.UNDEAD_HORSE;
    }
}
