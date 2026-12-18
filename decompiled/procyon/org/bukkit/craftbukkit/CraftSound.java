// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.Sound;
import io.papermc.paper.util.OldEnumHolderable;

public class CraftSound extends OldEnumHolderable<Sound, SoundEvent> implements Sound
{
    private static int count;
    
    public static Sound minecraftToBukkit(final SoundEvent minecraft) {
        return CraftRegistry.minecraftToBukkit(minecraft, Registries.SOUND_EVENT);
    }
    
    public static Sound minecraftHolderToBukkit(final Holder<SoundEvent> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.SOUND_EVENT);
    }
    
    public static SoundEvent bukkitToMinecraft(final Sound bukkit) {
        return CraftRegistry.bukkitToMinecraft(bukkit);
    }
    
    public static Holder<SoundEvent> bukkitToMinecraftHolder(final Sound bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public CraftSound(final Holder<SoundEvent> soundEffect) {
        super(soundEffect, CraftSound.count++);
    }
    
    static {
        CraftSound.count = 0;
    }
}
