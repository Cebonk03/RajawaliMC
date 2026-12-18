// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Sapling;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftSapling extends CraftBlockData implements Sapling
{
    private static final IntegerProperty STAGE;
    
    public CraftSapling(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getStage() {
        return this.get((Property<Integer>)CraftSapling.STAGE);
    }
    
    @Override
    public void setStage(final int stage) {
        this.set((Property<Comparable>)CraftSapling.STAGE, stage);
    }
    
    @Override
    public int getMaximumStage() {
        return CraftSapling.STAGE.max;
    }
    
    static {
        STAGE = SaplingBlock.STAGE;
    }
}
