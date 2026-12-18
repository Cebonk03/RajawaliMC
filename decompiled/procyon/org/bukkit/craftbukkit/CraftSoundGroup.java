// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import org.bukkit.Sound;
import java.util.function.Function;
import java.util.HashMap;
import net.minecraft.world.level.block.SoundType;
import org.bukkit.SoundGroup;

public class CraftSoundGroup implements SoundGroup
{
    private final SoundType handle;
    private static final HashMap<SoundType, CraftSoundGroup> SOUND_GROUPS;
    
    public static SoundGroup getSoundGroup(final SoundType soundEffectType) {
        return CraftSoundGroup.SOUND_GROUPS.computeIfAbsent(soundEffectType, CraftSoundGroup::new);
    }
    
    private CraftSoundGroup(final SoundType soundEffectType) {
        this.handle = soundEffectType;
    }
    
    public SoundType getHandle() {
        return this.handle;
    }
    
    @Override
    public float getVolume() {
        return this.getHandle().getVolume();
    }
    
    @Override
    public float getPitch() {
        return this.getHandle().getPitch();
    }
    
    @Override
    public Sound getBreakSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getBreakSound());
    }
    
    @Override
    public Sound getStepSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getStepSound());
    }
    
    @Override
    public Sound getPlaceSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getPlaceSound());
    }
    
    @Override
    public Sound getHitSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getHitSound());
    }
    
    @Override
    public Sound getFallSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getFallSound());
    }
    
    static {
        SOUND_GROUPS = new HashMap<SoundType, CraftSoundGroup>();
    }
}
