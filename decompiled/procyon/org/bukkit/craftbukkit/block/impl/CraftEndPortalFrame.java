// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.EndPortalFrameBlock;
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
import org.bukkit.block.data.type.EndPortalFrame;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftEndPortalFrame extends CraftBlockData implements EndPortalFrame
{
    private static final BooleanProperty HAS_EYE;
    private static final EnumProperty<Direction> FACING;
    
    public CraftEndPortalFrame(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean hasEye() {
        return this.get((Property<Boolean>)CraftEndPortalFrame.HAS_EYE);
    }
    
    @Override
    public void setEye(final boolean eye) {
        this.set((Property<Comparable>)CraftEndPortalFrame.HAS_EYE, eye);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftEndPortalFrame.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftEndPortalFrame.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftEndPortalFrame.FACING, BlockFace.class);
    }
    
    static {
        HAS_EYE = EndPortalFrameBlock.HAS_EYE;
        FACING = EndPortalFrameBlock.FACING;
    }
}
