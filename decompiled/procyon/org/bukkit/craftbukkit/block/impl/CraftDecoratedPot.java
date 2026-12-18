// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.DecoratedPotBlock;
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
import org.bukkit.block.data.type.DecoratedPot;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftDecoratedPot extends CraftBlockData implements DecoratedPot
{
    private static final BooleanProperty CRACKED;
    private static final EnumProperty<Direction> HORIZONTAL_FACING;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftDecoratedPot(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isCracked() {
        return this.get((Property<Boolean>)CraftDecoratedPot.CRACKED);
    }
    
    @Override
    public void setCracked(final boolean cracked) {
        this.set((Property<Comparable>)CraftDecoratedPot.CRACKED, cracked);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftDecoratedPot.HORIZONTAL_FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftDecoratedPot.HORIZONTAL_FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftDecoratedPot.HORIZONTAL_FACING, BlockFace.class);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftDecoratedPot.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftDecoratedPot.WATERLOGGED, waterlogged);
    }
    
    static {
        CRACKED = DecoratedPotBlock.CRACKED;
        HORIZONTAL_FACING = DecoratedPotBlock.HORIZONTAL_FACING;
        WATERLOGGED = DecoratedPotBlock.WATERLOGGED;
    }
}
