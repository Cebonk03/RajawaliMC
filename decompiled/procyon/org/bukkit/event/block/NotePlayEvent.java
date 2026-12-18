// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.Note;
import org.bukkit.Instrument;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class NotePlayEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Instrument instrument;
    private Note note;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public NotePlayEvent(@NotNull final Block block, @NotNull final Instrument instrument, @NotNull final Note note) {
        super(block);
        this.instrument = instrument;
        this.note = note;
    }
    
    @NotNull
    public Instrument getInstrument() {
        return this.instrument;
    }
    
    @NotNull
    public Note getNote() {
        return this.note;
    }
    
    public void setInstrument(@NotNull final Instrument instrument) {
        Preconditions.checkArgument(instrument != null, (Object)"instrument cannot be null");
        this.instrument = instrument;
    }
    
    public void setNote(@NotNull final Note note) {
        Preconditions.checkArgument(note != null, (Object)"note cannot be null");
        this.note = note;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return NotePlayEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return NotePlayEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
