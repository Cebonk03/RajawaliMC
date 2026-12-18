// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.piston.MovingPistonBlock;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.TechnicalPiston;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftMovingPiston extends CraftBlockData implements TechnicalPiston
{
    private static final EnumProperty<Direction> FACING;
    private static final EnumProperty<PistonType> TYPE;
    
    public CraftMovingPiston(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftMovingPiston.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian(), (Object)"Invalid face, only cartesian face are allowed for this property!");
        this.set(CraftMovingPiston.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftMovingPiston.FACING, BlockFace.class);
    }
    
    @Override
    public Type getType() {
        return this.get(CraftMovingPiston.TYPE, Type.class);
    }
    
    @Override
    public void setType(final Type type) {
        Preconditions.checkArgument(type != null, (Object)"type cannot be null!");
        this.set(CraftMovingPiston.TYPE, (Enum<Enum>)type);
    }
    
    static {
        FACING = MovingPistonBlock.FACING;
        TYPE = MovingPistonBlock.TYPE;
    }
}
