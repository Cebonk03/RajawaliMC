// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.block;

import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.Sound;
import net.minecraft.world.level.block.SoundType;

@Deprecated(forRemoval = true)
public class CraftBlockSoundGroup implements BlockSoundGroup
{
    private final SoundType soundEffectType;
    
    public CraftBlockSoundGroup(final SoundType soundEffectType) {
        this.soundEffectType = soundEffectType;
    }
    
    @Override
    public Sound getBreakSound() {
        return CraftSound.minecraftToBukkit(this.soundEffectType.getBreakSound());
    }
    
    @Override
    public Sound getStepSound() {
        return CraftSound.minecraftToBukkit(this.soundEffectType.getStepSound());
    }
    
    @Override
    public Sound getPlaceSound() {
        return CraftSound.minecraftToBukkit(this.soundEffectType.getPlaceSound());
    }
    
    @Override
    public Sound getHitSound() {
        return CraftSound.minecraftToBukkit(this.soundEffectType.getHitSound());
    }
    
    @Override
    public Sound getFallSound() {
        return CraftSound.minecraftToBukkit(this.soundEffectType.getFallSound());
    }
}
