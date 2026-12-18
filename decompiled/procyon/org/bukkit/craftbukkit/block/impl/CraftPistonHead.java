// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.DirectionalBlock;
import org.bukkit.block.data.type.TechnicalPiston;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.PistonHead;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftPistonHead extends CraftBlockData implements PistonHead
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty SHORT;
    private static final EnumProperty<PistonType> TYPE;
    
    public CraftPistonHead(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftPistonHead.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian(), (Object)"Invalid face, only cartesian face are allowed for this property!");
        this.set(CraftPistonHead.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftPistonHead.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isShort() {
        return this.get((Property<Boolean>)CraftPistonHead.SHORT);
    }
    
    @Override
    public void setShort(final boolean _short) {
        this.set((Property<Comparable>)CraftPistonHead.SHORT, _short);
    }
    
    @Override
    public TechnicalPiston.Type getType() {
        return this.get(CraftPistonHead.TYPE, TechnicalPiston.Type.class);
    }
    
    @Override
    public void setType(final TechnicalPiston.Type type) {
        Preconditions.checkArgument(type != null, (Object)"type cannot be null!");
        this.set(CraftPistonHead.TYPE, (Enum<Enum>)type);
    }
    
    static {
        FACING = DirectionalBlock.FACING;
        SHORT = PistonHeadBlock.SHORT;
        TYPE = PistonHeadBlock.TYPE;
    }
}
