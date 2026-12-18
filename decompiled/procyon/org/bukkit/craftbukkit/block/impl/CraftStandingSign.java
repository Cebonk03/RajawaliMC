// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import org.bukkit.util.Vector;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Sign;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftStandingSign extends CraftBlockData implements Sign
{
    private static final IntegerProperty ROTATION;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftStandingSign(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getRotation() {
        return CraftBlockData.ROTATION_CYCLE[this.get((Property<Integer>)CraftStandingSign.ROTATION)];
    }
    
    @Override
    public void setRotation(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace != BlockFace.SELF && blockFace.getModY() == 0, (Object)"Invalid face, only horizontal face are allowed for this property!");
        final Vector dir = blockFace.getDirection();
        final float angle = (float)(-Math.toDegrees(Math.atan2(dir.getX(), dir.getZ())));
        this.set((Property<Comparable>)CraftStandingSign.ROTATION, RotationSegment.convertToSegment(angle));
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftStandingSign.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftStandingSign.WATERLOGGED, waterlogged);
    }
    
    static {
        ROTATION = StandingSignBlock.ROTATION;
        WATERLOGGED = SignBlock.WATERLOGGED;
    }
}
