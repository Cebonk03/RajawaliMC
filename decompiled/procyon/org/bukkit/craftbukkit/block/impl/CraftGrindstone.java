// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import java.util.Set;
import org.bukkit.block.BlockFace;
import com.google.common.base.Preconditions;
import org.bukkit.block.data.FaceAttachable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Grindstone;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftGrindstone extends CraftBlockData implements Grindstone
{
    private static final EnumProperty<AttachFace> FACE;
    private static final EnumProperty<Direction> FACING;
    
    public CraftGrindstone(final BlockState state) {
        super(state);
    }
    
    @Override
    public FaceAttachable.AttachedFace getAttachedFace() {
        return this.get(CraftGrindstone.FACE, FaceAttachable.AttachedFace.class);
    }
    
    @Override
    public void setAttachedFace(final FaceAttachable.AttachedFace attachedFace) {
        Preconditions.checkArgument(attachedFace != null, (Object)"attachedFace cannot be null!");
        this.set(CraftGrindstone.FACE, (Enum<Enum>)attachedFace);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftGrindstone.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftGrindstone.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftGrindstone.FACING, BlockFace.class);
    }
    
    static {
        FACE = FaceAttachedHorizontalDirectionalBlock.FACE;
        FACING = HorizontalDirectionalBlock.FACING;
    }
}
