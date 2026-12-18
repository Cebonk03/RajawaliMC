// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.RedStoneWireBlock;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.Direction;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.bukkit.block.BlockFace;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.RedstoneWire;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftRedStoneWire extends CraftBlockData implements RedstoneWire
{
    private static final IntegerProperty POWER;
    private static final Map<BlockFace, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION;
    
    public CraftRedStoneWire(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getPower() {
        return this.get((Property<Integer>)CraftRedStoneWire.POWER);
    }
    
    @Override
    public void setPower(final int power) {
        this.set((Property<Comparable>)CraftRedStoneWire.POWER, power);
    }
    
    @Override
    public int getMaximumPower() {
        return CraftRedStoneWire.POWER.max;
    }
    
    @Override
    public Connection getFace(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        final EnumProperty<RedstoneSide> property = CraftRedStoneWire.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftRedStoneWire.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        return this.get(property, Connection.class);
    }
    
    @Override
    public void setFace(final BlockFace blockFace, final Connection connection) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(connection != null, (Object)"connection cannot be null!");
        final EnumProperty<RedstoneSide> property = CraftRedStoneWire.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftRedStoneWire.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        this.set(property, (Enum<Enum>)connection);
    }
    
    @Override
    public Set<BlockFace> getAllowedFaces() {
        return Collections.unmodifiableSet((Set<? extends BlockFace>)CraftRedStoneWire.PROPERTY_BY_DIRECTION.keySet());
    }
    
    static {
        POWER = RedStoneWireBlock.POWER;
        PROPERTY_BY_DIRECTION = RedStoneWireBlock.PROPERTY_BY_DIRECTION.entrySet().stream().collect(Collectors.toMap(entry -> CraftBlock.notchToBlockFace(entry.getKey()), entry -> entry.getValue()));
    }
}
