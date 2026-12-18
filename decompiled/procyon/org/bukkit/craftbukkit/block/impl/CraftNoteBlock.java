// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.Note;
import com.google.common.base.Preconditions;
import org.bukkit.Instrument;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.NoteBlock;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftNoteBlock extends CraftBlockData implements NoteBlock
{
    private static final EnumProperty<NoteBlockInstrument> INSTRUMENT;
    private static final IntegerProperty NOTE;
    private static final BooleanProperty POWERED;
    
    public CraftNoteBlock(final BlockState state) {
        super(state);
    }
    
    @Override
    public Instrument getInstrument() {
        return this.get(CraftNoteBlock.INSTRUMENT, Instrument.class);
    }
    
    @Override
    public void setInstrument(final Instrument instrument) {
        Preconditions.checkArgument(instrument != null, (Object)"instrument cannot be null!");
        this.set(CraftNoteBlock.INSTRUMENT, (Enum<Enum>)instrument);
    }
    
    @Override
    public Note getNote() {
        return new Note(this.get((Property<Integer>)CraftNoteBlock.NOTE));
    }
    
    @Override
    public void setNote(final Note note) {
        Preconditions.checkArgument(note != null, (Object)"note cannot be null!");
        this.set((Property<Comparable>)CraftNoteBlock.NOTE, (int)note.getId());
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftNoteBlock.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftNoteBlock.POWERED, powered);
    }
    
    static {
        INSTRUMENT = net.minecraft.world.level.block.NoteBlock.INSTRUMENT;
        NOTE = net.minecraft.world.level.block.NoteBlock.NOTE;
        POWERED = net.minecraft.world.level.block.NoteBlock.POWERED;
    }
}
