// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Chest;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftWeatheringCopperChest extends CraftBlockData implements Chest
{
    private static final EnumProperty<Direction> FACING;
    private static final EnumProperty<ChestType> TYPE;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftWeatheringCopperChest(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftWeatheringCopperChest.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftWeatheringCopperChest.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftWeatheringCopperChest.FACING, BlockFace.class);
    }
    
    @Override
    public Type getType() {
        return this.get(CraftWeatheringCopperChest.TYPE, Type.class);
    }
    
    @Override
    public void setType(final Type type) {
        Preconditions.checkArgument(type != null, (Object)"type cannot be null!");
        this.set(CraftWeatheringCopperChest.TYPE, (Enum<Enum>)type);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftWeatheringCopperChest.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftWeatheringCopperChest.WATERLOGGED, waterlogged);
    }
    
    static {
        FACING = ChestBlock.FACING;
        TYPE = ChestBlock.TYPE;
        WATERLOGGED = ChestBlock.WATERLOGGED;
    }
}
