// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Lightable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftRedstoneLamp extends CraftBlockData implements Lightable
{
    private static final BooleanProperty LIT;
    
    public CraftRedstoneLamp(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isLit() {
        return this.get((Property<Boolean>)CraftRedstoneLamp.LIT);
    }
    
    @Override
    public void setLit(final boolean lit) {
        this.set((Property<Comparable>)CraftRedstoneLamp.LIT, lit);
    }
    
    static {
        LIT = RedstoneLampBlock.LIT;
    }
}
