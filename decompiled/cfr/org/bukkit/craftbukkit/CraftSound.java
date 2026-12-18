/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import io.papermc.paper.util.OldEnumHolderable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.CraftRegistry;

public class CraftSound
extends OldEnumHolderable<Sound, SoundEvent>
implements Sound {
    private static int count = 0;
    private static transient /* synthetic */ String DSTZodOETH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Sound minecraftToBukkit(SoundEvent minecraft) {
        return (Sound)CraftRegistry.minecraftToBukkit(minecraft, Registries.SOUND_EVENT);
    }

    public static Sound minecraftHolderToBukkit(Holder<SoundEvent> minecraft) {
        return (Sound)CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.SOUND_EVENT);
    }

    public static SoundEvent bukkitToMinecraft(Sound bukkit) {
        return (SoundEvent)CraftRegistry.bukkitToMinecraft(bukkit);
    }

    public static Holder<SoundEvent> bukkitToMinecraftHolder(Sound bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }

    public CraftSound(Holder<SoundEvent> soundEffect) {
        super(soundEffect, count++);
    }
}

