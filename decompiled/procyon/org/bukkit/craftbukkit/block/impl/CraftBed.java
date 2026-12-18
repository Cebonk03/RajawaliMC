// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Bed;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBed extends CraftBlockData implements Bed
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty OCCUPIED;
    private static final EnumProperty<BedPart> PART;
    
    public CraftBed(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftBed.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftBed.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftBed.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isOccupied() {
        return this.get((Property<Boolean>)CraftBed.OCCUPIED);
    }
    
    @Override
    public void setOccupied(final boolean occupied) {
        this.set((Property<Comparable>)CraftBed.OCCUPIED, occupied);
    }
    
    @Override
    public Part getPart() {
        return this.get(CraftBed.PART, Part.class);
    }
    
    @Override
    public void setPart(final Part part) {
        Preconditions.checkArgument(part != null, (Object)"part cannot be null!");
        this.set(CraftBed.PART, (Enum<Enum>)part);
    }
    
    static {
        FACING = HorizontalDirectionalBlock.FACING;
        OCCUPIED = BedBlock.OCCUPIED;
        PART = BedBlock.PART;
    }
}
