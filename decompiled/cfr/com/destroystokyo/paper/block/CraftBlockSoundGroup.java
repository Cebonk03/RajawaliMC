/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.block;

import com.destroystokyo.paper.block.BlockSoundGroup;
import net.minecraft.world.level.block.SoundType;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.CraftSound;

@Deprecated(forRemoval=true)
public class CraftBlockSoundGroup
implements BlockSoundGroup {
    private final SoundType soundEffectType;
    private static transient /* synthetic */ String VLGEzRrpRT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBlockSoundGroup(SoundType soundEffectType) {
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

