// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BannerBlock;
import org.bukkit.util.Vector;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Rotatable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBanner extends CraftBlockData implements Rotatable
{
    private static final IntegerProperty ROTATION;
    
    public CraftBanner(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getRotation() {
        return CraftBlockData.ROTATION_CYCLE[this.get((Property<Integer>)CraftBanner.ROTATION)];
    }
    
    @Override
    public void setRotation(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace != BlockFace.SELF && blockFace.getModY() == 0, (Object)"Invalid face, only horizontal face are allowed for this property!");
        final Vector dir = blockFace.getDirection();
        final float angle = (float)(-Math.toDegrees(Math.atan2(dir.getX(), dir.getZ())));
        this.set((Property<Comparable>)CraftBanner.ROTATION, RotationSegment.convertToSegment(angle));
    }
    
    static {
        ROTATION = BannerBlock.ROTATION;
    }
}
