// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Beehive;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBeehive extends CraftBlockData implements Beehive
{
    private static final EnumProperty<Direction> FACING;
    private static final IntegerProperty HONEY_LEVEL;
    
    public CraftBeehive(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftBeehive.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftBeehive.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftBeehive.FACING, BlockFace.class);
    }
    
    @Override
    public int getHoneyLevel() {
        return this.get((Property<Integer>)CraftBeehive.HONEY_LEVEL);
    }
    
    @Override
    public void setHoneyLevel(final int honeyLevel) {
        this.set((Property<Comparable>)CraftBeehive.HONEY_LEVEL, honeyLevel);
    }
    
    @Override
    public int getMaximumHoneyLevel() {
        return CraftBeehive.HONEY_LEVEL.max;
    }
    
    static {
        FACING = BeehiveBlock.FACING;
        HONEY_LEVEL = BeehiveBlock.HONEY_LEVEL;
    }
}
