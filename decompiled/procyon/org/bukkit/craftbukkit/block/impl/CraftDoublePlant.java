// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.DoublePlantBlock;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Bisected;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftDoublePlant extends CraftBlockData implements Bisected
{
    private static final EnumProperty<DoubleBlockHalf> HALF;
    
    public CraftDoublePlant(final BlockState state) {
        super(state);
    }
    
    @Override
    public Half getHalf() {
        return this.get(CraftDoublePlant.HALF, Half.class);
    }
    
    @Override
    public void setHalf(final Half half) {
        Preconditions.checkArgument(half != null, (Object)"half cannot be null!");
        this.set(CraftDoublePlant.HALF, (Enum<Enum>)half);
    }
    
    static {
        HALF = DoublePlantBlock.HALF;
    }
}
