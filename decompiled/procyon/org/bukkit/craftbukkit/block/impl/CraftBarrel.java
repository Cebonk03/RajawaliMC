// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BarrelBlock;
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
import org.bukkit.block.data.type.Barrel;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBarrel extends CraftBlockData implements Barrel
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty OPEN;
    
    public CraftBarrel(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftBarrel.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian(), (Object)"Invalid face, only cartesian face are allowed for this property!");
        this.set(CraftBarrel.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftBarrel.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isOpen() {
        return this.get((Property<Boolean>)CraftBarrel.OPEN);
    }
    
    @Override
    public void setOpen(final boolean open) {
        this.set((Property<Comparable>)CraftBarrel.OPEN, open);
    }
    
    static {
        FACING = BarrelBlock.FACING;
        OPEN = BarrelBlock.OPEN;
    }
}
