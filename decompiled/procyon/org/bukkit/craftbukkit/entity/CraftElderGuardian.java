// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.Guardian;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ElderGuardian;

public class CraftElderGuardian extends CraftGuardian implements ElderGuardian
{
    public CraftElderGuardian(final CraftServer server, final net.minecraft.world.entity.monster.ElderGuardian entity) {
        super(server, entity);
    }
    
    @Override
    public boolean isElder() {
        return true;
    }
}
