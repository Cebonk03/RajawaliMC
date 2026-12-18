// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.WallTorchBlock;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Directional;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftWallTorch extends CraftBlockData implements Directional
{
    private static final EnumProperty<Direction> FACING;
    
    public CraftWallTorch(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftWallTorch.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftWallTorch.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftWallTorch.FACING, BlockFace.class);
    }
    
    static {
        FACING = WallTorchBlock.FACING;
    }
}
