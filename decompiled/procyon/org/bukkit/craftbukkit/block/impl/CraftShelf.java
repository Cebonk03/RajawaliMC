// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.ShelfBlock;
import org.bukkit.block.data.SideChaining;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SideChainPart;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Shelf;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftShelf extends CraftBlockData implements Shelf
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty POWERED;
    private static final EnumProperty<SideChainPart> SIDE_CHAIN_PART;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftShelf(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftShelf.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftShelf.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftShelf.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftShelf.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftShelf.POWERED, powered);
    }
    
    @Override
    public SideChaining.ChainPart getSideChain() {
        return this.get(CraftShelf.SIDE_CHAIN_PART, SideChaining.ChainPart.class);
    }
    
    @Override
    public void setSideChain(final SideChaining.ChainPart chainPart) {
        Preconditions.checkArgument(chainPart != null, (Object)"chainPart cannot be null!");
        this.set(CraftShelf.SIDE_CHAIN_PART, (Enum<Enum>)chainPart);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftShelf.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftShelf.WATERLOGGED, waterlogged);
    }
    
    static {
        FACING = ShelfBlock.FACING;
        POWERED = ShelfBlock.POWERED;
        SIDE_CHAIN_PART = ShelfBlock.SIDE_CHAIN_PART;
        WATERLOGGED = ShelfBlock.WATERLOGGED;
    }
}
