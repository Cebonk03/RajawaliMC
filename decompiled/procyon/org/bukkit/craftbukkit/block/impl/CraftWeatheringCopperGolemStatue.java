// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import org.bukkit.block.BlockFace;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.CopperGolemStatue;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftWeatheringCopperGolemStatue extends CraftBlockData implements CopperGolemStatue
{
    private static final EnumProperty<CopperGolemStatueBlock.Pose> POSE;
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftWeatheringCopperGolemStatue(final BlockState state) {
        super(state);
    }
    
    @Override
    public Pose getCopperGolemPose() {
        return this.get(CraftWeatheringCopperGolemStatue.POSE, Pose.class);
    }
    
    @Override
    public void setCopperGolemPose(final Pose pose) {
        Preconditions.checkArgument(pose != null, (Object)"pose cannot be null!");
        this.set(CraftWeatheringCopperGolemStatue.POSE, (Enum<Enum>)pose);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftWeatheringCopperGolemStatue.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftWeatheringCopperGolemStatue.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftWeatheringCopperGolemStatue.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftWeatheringCopperGolemStatue.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftWeatheringCopperGolemStatue.WATERLOGGED, waterlogged);
    }
    
    static {
        POSE = CopperGolemStatueBlock.POSE;
        FACING = CopperGolemStatueBlock.FACING;
        WATERLOGGED = CopperGolemStatueBlock.WATERLOGGED;
    }
}
