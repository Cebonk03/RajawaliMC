/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import io.papermc.paper.util.Holderable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import org.bukkit.GameEvent;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;

public class CraftGameEvent
extends GameEvent
implements Holderable<net.minecraft.world.level.gameevent.GameEvent> {
    private final Holder<net.minecraft.world.level.gameevent.GameEvent> holder;
    private static transient /* synthetic */ String jZNozrARXA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static GameEvent minecraftHolderToBukkit(Holder<net.minecraft.world.level.gameevent.GameEvent> minecraft) {
        return (GameEvent)CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.GAME_EVENT);
    }

    public static Holder<net.minecraft.world.level.gameevent.GameEvent> bukkitToMinecraftHolder(GameEvent bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }

    public CraftGameEvent(Holder<net.minecraft.world.level.gameevent.GameEvent> holder) {
        this.holder = holder;
    }

    @Override
    public Holder<net.minecraft.world.level.gameevent.GameEvent> getHolder() {
        return this.holder;
    }

    @Override
    public int getRange() {
        return ((net.minecraft.world.level.gameevent.GameEvent)this.getHandle()).notificationRadius();
    }

    @Override
    public int getVibrationLevel() {
        return VibrationSystem.getGameEventFrequency(this.getHolder().unwrapKey().orElseThrow());
    }

    @Override
    public NamespacedKey getKey() {
        return Holderable.super.getKey();
    }

    public boolean equals(Object other) {
        return Holderable.super.implEquals(other);
    }

    public int hashCode() {
        return Holderable.super.implHashCode();
    }

    public String toString() {
        return Holderable.super.implToString();
    }
}

