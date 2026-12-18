// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import org.bukkit.util.Vector;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Skull;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftPlayerHead extends CraftBlockData implements Skull
{
    private static final BooleanProperty POWERED;
    private static final IntegerProperty ROTATION;
    
    public CraftPlayerHead(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftPlayerHead.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftPlayerHead.POWERED, powered);
    }
    
    @Override
    public BlockFace getRotation() {
        return CraftBlockData.ROTATION_CYCLE[this.get((Property<Integer>)CraftPlayerHead.ROTATION)];
    }
    
    @Override
    public void setRotation(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace != BlockFace.SELF && blockFace.getModY() == 0, (Object)"Invalid face, only horizontal face are allowed for this property!");
        final Vector dir = blockFace.getDirection();
        final float angle = (float)(-Math.toDegrees(Math.atan2(dir.getX(), dir.getZ())));
        this.set((Property<Comparable>)CraftPlayerHead.ROTATION, RotationSegment.convertToSegment(angle));
    }
    
    static {
        POWERED = AbstractSkullBlock.POWERED;
        ROTATION = SkullBlock.ROTATION;
    }
}
