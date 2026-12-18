// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.HopperBlock;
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
import org.bukkit.block.data.type.Hopper;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftHopper extends CraftBlockData implements Hopper
{
    private static final BooleanProperty ENABLED;
    private static final EnumProperty<Direction> FACING;
    
    public CraftHopper(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isEnabled() {
        return this.get((Property<Boolean>)CraftHopper.ENABLED);
    }
    
    @Override
    public void setEnabled(final boolean enabled) {
        this.set((Property<Comparable>)CraftHopper.ENABLED, enabled);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftHopper.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace != BlockFace.UP, (Object)"Invalid face, only cartesian face (excluding UP) are allowed for this property!");
        this.set(CraftHopper.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftHopper.FACING, BlockFace.class);
    }
    
    static {
        ENABLED = HopperBlock.ENABLED;
        FACING = HopperBlock.FACING;
    }
}
