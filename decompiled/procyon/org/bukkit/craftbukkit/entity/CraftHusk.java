// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.zombie.Zombie;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Husk;

public class CraftHusk extends CraftZombie implements Husk
{
    public CraftHusk(final CraftServer server, final net.minecraft.world.entity.monster.zombie.Husk entity) {
        super(server, entity);
    }
}
