// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.Note;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Instrument;
import org.bukkit.block.data.Powerable;

public interface NoteBlock extends Powerable
{
    @NotNull
    Instrument getInstrument();
    
    void setInstrument(@NotNull final Instrument p0);
    
    @NotNull
    Note getNote();
    
    void setNote(@NotNull final Note p0);
}
