// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.WallBlock;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.Direction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.bukkit.block.BlockFace;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Wall;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftWall extends CraftBlockData implements Wall
{
    private static final BooleanProperty UP;
    private static final BooleanProperty WATERLOGGED;
    private static final Map<BlockFace, EnumProperty<WallSide>> PROPERTY_BY_DIRECTION;
    
    public CraftWall(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isUp() {
        return this.get((Property<Boolean>)CraftWall.UP);
    }
    
    @Override
    public void setUp(final boolean up) {
        this.set((Property<Comparable>)CraftWall.UP, up);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftWall.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftWall.WATERLOGGED, waterlogged);
    }
    
    @Override
    public Height getHeight(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        final EnumProperty<WallSide> property = CraftWall.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftWall.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        return this.get(property, Height.class);
    }
    
    @Override
    public void setHeight(final BlockFace blockFace, final Height height) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(height != null, (Object)"height cannot be null!");
        final EnumProperty<WallSide> property = CraftWall.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftWall.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        this.set(property, (Enum<Enum>)height);
    }
    
    static {
        UP = WallBlock.UP;
        WATERLOGGED = WallBlock.WATERLOGGED;
        PROPERTY_BY_DIRECTION = WallBlock.PROPERTY_BY_DIRECTION.entrySet().stream().collect(Collectors.toMap(entry -> CraftBlock.notchToBlockFace(entry.getKey()), entry -> entry.getValue()));
    }
}
