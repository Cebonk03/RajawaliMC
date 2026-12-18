// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Campfire;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCampfire extends CraftBlockData implements Campfire
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty LIT;
    private static final BooleanProperty SIGNAL_FIRE;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftCampfire(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftCampfire.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftCampfire.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftCampfire.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isLit() {
        return this.get((Property<Boolean>)CraftCampfire.LIT);
    }
    
    @Override
    public void setLit(final boolean lit) {
        this.set((Property<Comparable>)CraftCampfire.LIT, lit);
    }
    
    @Override
    public boolean isSignalFire() {
        return this.get((Property<Boolean>)CraftCampfire.SIGNAL_FIRE);
    }
    
    @Override
    public void setSignalFire(final boolean signalFire) {
        this.set((Property<Comparable>)CraftCampfire.SIGNAL_FIRE, signalFire);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftCampfire.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftCampfire.WATERLOGGED, waterlogged);
    }
    
    static {
        FACING = CampfireBlock.FACING;
        LIT = CampfireBlock.LIT;
        SIGNAL_FIRE = CampfireBlock.SIGNAL_FIRE;
        WATERLOGGED = CampfireBlock.WATERLOGGED;
    }
}
