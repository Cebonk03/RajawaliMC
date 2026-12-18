// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.CommandBlock;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCommandBlock extends CraftBlockData implements CommandBlock
{
    private static final BooleanProperty CONDITIONAL;
    private static final EnumProperty<Direction> FACING;
    
    public CraftCommandBlock(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isConditional() {
        return this.get((Property<Boolean>)CraftCommandBlock.CONDITIONAL);
    }
    
    @Override
    public void setConditional(final boolean conditional) {
        this.set((Property<Comparable>)CraftCommandBlock.CONDITIONAL, conditional);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftCommandBlock.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian(), (Object)"Invalid face, only cartesian face are allowed for this property!");
        this.set(CraftCommandBlock.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftCommandBlock.FACING, BlockFace.class);
    }
    
    static {
        CONDITIONAL = net.minecraft.world.level.block.CommandBlock.CONDITIONAL;
        FACING = net.minecraft.world.level.block.CommandBlock.FACING;
    }
}
