// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.TNT;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftTnt extends CraftBlockData implements TNT
{
    private static final BooleanProperty UNSTABLE;
    
    public CraftTnt(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isUnstable() {
        return this.get((Property<Boolean>)CraftTnt.UNSTABLE);
    }
    
    @Override
    public void setUnstable(final boolean unstable) {
        this.set((Property<Comparable>)CraftTnt.UNSTABLE, unstable);
    }
    
    static {
        UNSTABLE = TntBlock.UNSTABLE;
    }
}
