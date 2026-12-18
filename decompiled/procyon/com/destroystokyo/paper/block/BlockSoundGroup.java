// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.block;

import org.jetbrains.annotations.NotNull;
import org.bukkit.Sound;

@Deprecated(forRemoval = true, since = "1.18.2")
public interface BlockSoundGroup
{
    @Deprecated(forRemoval = true, since = "1.18.2")
    @NotNull
    Sound getBreakSound();
    
    @Deprecated(forRemoval = true, since = "1.18.2")
    @NotNull
    Sound getStepSound();
    
    @Deprecated(forRemoval = true, since = "1.18.2")
    @NotNull
    Sound getPlaceSound();
    
    @Deprecated(forRemoval = true, since = "1.18.2")
    @NotNull
    Sound getHitSound();
    
    @Deprecated(forRemoval = true, since = "1.18.2")
    @NotNull
    Sound getFallSound();
}
