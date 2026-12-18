// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.LecternBlock;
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
import org.bukkit.block.data.type.Lectern;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftLectern extends CraftBlockData implements Lectern
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty HAS_BOOK;
    private static final BooleanProperty POWERED;
    
    public CraftLectern(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftLectern.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftLectern.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftLectern.FACING, BlockFace.class);
    }
    
    @Override
    public boolean hasBook() {
        return this.get((Property<Boolean>)CraftLectern.HAS_BOOK);
    }
    
    @Override
    public void setHasBook(final boolean hasBook) {
        this.set((Property<Comparable>)CraftLectern.HAS_BOOK, hasBook);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftLectern.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftLectern.POWERED, powered);
    }
    
    static {
        FACING = LecternBlock.FACING;
        HAS_BOOK = LecternBlock.HAS_BOOK;
        POWERED = LecternBlock.POWERED;
    }
}
