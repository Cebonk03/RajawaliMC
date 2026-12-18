// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.ChiseledBookshelf;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftChiseledBookShelf extends CraftBlockData implements ChiseledBookshelf
{
    private static final EnumProperty<Direction> FACING;
    private static final List<BooleanProperty> SLOT_OCCUPIED_PROPERTIES;
    
    public CraftChiseledBookShelf(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftChiseledBookShelf.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftChiseledBookShelf.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftChiseledBookShelf.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isSlotOccupied(final int index) {
        return this.get((Property<Boolean>)CraftChiseledBookShelf.SLOT_OCCUPIED_PROPERTIES.get(index));
    }
    
    @Override
    public void setSlotOccupied(final int index, final boolean slotOccupied) {
        this.set((Property<Comparable>)CraftChiseledBookShelf.SLOT_OCCUPIED_PROPERTIES.get(index), slotOccupied);
    }
    
    @Override
    public Set<Integer> getOccupiedSlots() {
        final ImmutableSet.Builder<Integer> slotOccupieds = ImmutableSet.builder();
        for (int index = 0, size = CraftChiseledBookShelf.SLOT_OCCUPIED_PROPERTIES.size(); index < size; ++index) {
            if (this.get((Property<Boolean>)CraftChiseledBookShelf.SLOT_OCCUPIED_PROPERTIES.get(index))) {
                slotOccupieds.add(index);
            }
        }
        return slotOccupieds.build();
    }
    
    @Override
    public int getMaximumOccupiedSlots() {
        return CraftChiseledBookShelf.SLOT_OCCUPIED_PROPERTIES.size();
    }
    
    static {
        FACING = ChiseledBookShelfBlock.FACING;
        SLOT_OCCUPIED_PROPERTIES = ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES;
    }
}
