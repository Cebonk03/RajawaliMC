// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.MusicInstrument;

public interface MusicInstrumentMeta extends ItemMeta
{
    void setInstrument(@Nullable final MusicInstrument p0);
    
    @Nullable
    MusicInstrument getInstrument();
    
    @NotNull
    MusicInstrumentMeta clone();
}
