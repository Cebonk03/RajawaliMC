// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.boss;

import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.NamespacedKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.bossevents.CustomBossEvent;
import org.bukkit.boss.KeyedBossBar;

public class CraftKeyedBossbar extends CraftBossBar implements KeyedBossBar
{
    public CraftKeyedBossbar(final CustomBossEvent bossBattleCustom) {
        super(bossBattleCustom);
    }
    
    @Override
    public NamespacedKey getKey() {
        return CraftNamespacedKey.fromMinecraft(this.getHandle().getTextId());
    }
    
    @Override
    public CustomBossEvent getHandle() {
        return (CustomBossEvent)super.getHandle();
    }
}
