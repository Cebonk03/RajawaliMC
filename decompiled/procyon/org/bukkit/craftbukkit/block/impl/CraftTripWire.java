// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.TripWireBlock;
import java.util.Collections;
import java.util.Iterator;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.block.BlockFace;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Tripwire;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftTripWire extends CraftBlockData implements Tripwire
{
    private static final BooleanProperty ATTACHED;
    private static final BooleanProperty DISARMED;
    private static final BooleanProperty POWERED;
    private static final Map<BlockFace, BooleanProperty> PROPERTY_BY_DIRECTION;
    
    public CraftTripWire(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isAttached() {
        return this.get((Property<Boolean>)CraftTripWire.ATTACHED);
    }
    
    @Override
    public void setAttached(final boolean attached) {
        this.set((Property<Comparable>)CraftTripWire.ATTACHED, attached);
    }
    
    @Override
    public boolean isDisarmed() {
        return this.get((Property<Boolean>)CraftTripWire.DISARMED);
    }
    
    @Override
    public void setDisarmed(final boolean disarmed) {
        this.set((Property<Comparable>)CraftTripWire.DISARMED, disarmed);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftTripWire.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftTripWire.POWERED, powered);
    }
    
    @Override
    public boolean hasFace(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        final BooleanProperty property = CraftTripWire.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftTripWire.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        return this.get((Property<Boolean>)property);
    }
    
    @Override
    public void setFace(final BlockFace blockFace, final boolean face) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        final BooleanProperty property = CraftTripWire.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftTripWire.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        this.set((Property<Comparable>)property, face);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        final ImmutableSet.Builder<BlockFace> faces = ImmutableSet.builder();
        for (final Map.Entry<BlockFace, BooleanProperty> entry : CraftTripWire.PROPERTY_BY_DIRECTION.entrySet()) {
            if (this.get((Property<Boolean>)entry.getValue())) {
                faces.add(entry.getKey());
            }
        }
        return faces.build();
    }
    
    @Override
    public Set<BlockFace> getAllowedFaces() {
        return Collections.unmodifiableSet((Set<? extends BlockFace>)CraftTripWire.PROPERTY_BY_DIRECTION.keySet());
    }
    
    static {
        ATTACHED = TripWireBlock.ATTACHED;
        DISARMED = TripWireBlock.DISARMED;
        POWERED = TripWireBlock.POWERED;
        PROPERTY_BY_DIRECTION = Map.of(BlockFace.EAST, TripWireBlock.EAST, BlockFace.NORTH, TripWireBlock.NORTH, BlockFace.SOUTH, TripWireBlock.SOUTH, BlockFace.WEST, TripWireBlock.WEST);
    }
}
