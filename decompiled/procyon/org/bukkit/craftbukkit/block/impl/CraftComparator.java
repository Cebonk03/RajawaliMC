// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.ComparatorMode;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Comparator;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftComparator extends CraftBlockData implements Comparator
{
    private static final EnumProperty<Direction> FACING;
    private static final EnumProperty<ComparatorMode> MODE;
    private static final BooleanProperty POWERED;
    
    public CraftComparator(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftComparator.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftComparator.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftComparator.FACING, BlockFace.class);
    }
    
    @Override
    public Mode getMode() {
        return this.get(CraftComparator.MODE, Mode.class);
    }
    
    @Override
    public void setMode(final Mode mode) {
        Preconditions.checkArgument(mode != null, (Object)"mode cannot be null!");
        this.set(CraftComparator.MODE, (Enum<Enum>)mode);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftComparator.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftComparator.POWERED, powered);
    }
    
    static {
        FACING = HorizontalDirectionalBlock.FACING;
        MODE = ComparatorBlock.MODE;
        POWERED = DiodeBlock.POWERED;
    }
}
