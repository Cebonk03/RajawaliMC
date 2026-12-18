// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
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
import org.bukkit.block.data.type.Piston;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftPistonBase extends CraftBlockData implements Piston
{
    private static final BooleanProperty EXTENDED;
    private static final EnumProperty<Direction> FACING;
    
    public CraftPistonBase(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isExtended() {
        return this.get((Property<Boolean>)CraftPistonBase.EXTENDED);
    }
    
    @Override
    public void setExtended(final boolean extended) {
        this.set((Property<Comparable>)CraftPistonBase.EXTENDED, extended);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftPistonBase.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian(), (Object)"Invalid face, only cartesian face are allowed for this property!");
        this.set(CraftPistonBase.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftPistonBase.FACING, BlockFace.class);
    }
    
    static {
        EXTENDED = PistonBaseBlock.EXTENDED;
        FACING = DirectionalBlock.FACING;
    }
}
