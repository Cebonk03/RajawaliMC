// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.BubbleColumn;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBubbleColumn extends CraftBlockData implements BubbleColumn
{
    private static final BooleanProperty DRAG_DOWN;
    
    public CraftBubbleColumn(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isDrag() {
        return this.get((Property<Boolean>)CraftBubbleColumn.DRAG_DOWN);
    }
    
    @Override
    public void setDrag(final boolean drag) {
        this.set((Property<Comparable>)CraftBubbleColumn.DRAG_DOWN, drag);
    }
    
    static {
        DRAG_DOWN = BubbleColumnBlock.DRAG_DOWN;
    }
}
