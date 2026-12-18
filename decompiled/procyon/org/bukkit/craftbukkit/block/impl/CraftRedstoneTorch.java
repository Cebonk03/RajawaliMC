// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Lightable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftRedstoneTorch extends CraftBlockData implements Lightable
{
    private static final BooleanProperty LIT;
    
    public CraftRedstoneTorch(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isLit() {
        return this.get((Property<Boolean>)CraftRedstoneTorch.LIT);
    }
    
    @Override
    public void setLit(final boolean lit) {
        this.set((Property<Comparable>)CraftRedstoneTorch.LIT, lit);
    }
    
    static {
        LIT = RedstoneTorchBlock.LIT;
    }
}
