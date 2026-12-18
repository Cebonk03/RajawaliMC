// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Jukebox;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftJukebox extends CraftBlockData implements Jukebox
{
    private static final BooleanProperty HAS_RECORD;
    
    public CraftJukebox(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean hasRecord() {
        return this.get((Property<Boolean>)CraftJukebox.HAS_RECORD);
    }
    
    @Override
    public void setHasRecord(final boolean hasRecord) {
        this.set((Property<Comparable>)CraftJukebox.HAS_RECORD, hasRecord);
    }
    
    static {
        HAS_RECORD = JukeboxBlock.HAS_RECORD;
    }
}
