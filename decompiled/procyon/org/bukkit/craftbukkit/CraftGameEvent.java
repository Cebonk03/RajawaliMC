// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import org.bukkit.NamespacedKey;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import io.papermc.paper.util.Holderable;
import org.bukkit.GameEvent;

public class CraftGameEvent extends GameEvent implements Holderable<net.minecraft.world.level.gameevent.GameEvent>
{
    private final Holder<net.minecraft.world.level.gameevent.GameEvent> holder;
    
    public static GameEvent minecraftHolderToBukkit(final Holder<net.minecraft.world.level.gameevent.GameEvent> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.GAME_EVENT);
    }
    
    public static Holder<net.minecraft.world.level.gameevent.GameEvent> bukkitToMinecraftHolder(final GameEvent bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public CraftGameEvent(final Holder<net.minecraft.world.level.gameevent.GameEvent> holder) {
        this.holder = holder;
    }
    
    @Override
    public Holder<net.minecraft.world.level.gameevent.GameEvent> getHolder() {
        return this.holder;
    }
    
    @Override
    public int getRange() {
        return this.getHandle().notificationRadius();
    }
    
    @Override
    public int getVibrationLevel() {
        return VibrationSystem.getGameEventFrequency(this.getHolder().unwrapKey().orElseThrow());
    }
    
    @Override
    public NamespacedKey getKey() {
        return super.getKey();
    }
    
    @Override
    public boolean equals(final Object other) {
        return super.implEquals(other);
    }
    
    @Override
    public int hashCode() {
        return super.implHashCode();
    }
    
    @Override
    public String toString() {
        return super.implToString();
    }
}
