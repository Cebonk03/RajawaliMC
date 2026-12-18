// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.FireBlock;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.bukkit.block.BlockFace;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Fire;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftFire extends CraftBlockData implements Fire
{
    private static final IntegerProperty AGE;
    private static final Map<BlockFace, BooleanProperty> PROPERTY_BY_DIRECTION;
    
    public CraftFire(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getAge() {
        return this.get((Property<Integer>)CraftFire.AGE);
    }
    
    @Override
    public void setAge(final int age) {
        this.set((Property<Comparable>)CraftFire.AGE, age);
    }
    
    @Override
    public int getMaximumAge() {
        return CraftFire.AGE.max;
    }
    
    @Override
    public boolean hasFace(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        final BooleanProperty property = CraftFire.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftFire.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        return this.get((Property<Boolean>)property);
    }
    
    @Override
    public void setFace(final BlockFace blockFace, final boolean face) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        final BooleanProperty property = CraftFire.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftFire.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        this.set((Property<Comparable>)property, face);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        final ImmutableSet.Builder<BlockFace> faces = ImmutableSet.builder();
        for (final Map.Entry<BlockFace, BooleanProperty> entry : CraftFire.PROPERTY_BY_DIRECTION.entrySet()) {
            if (this.get((Property<Boolean>)entry.getValue())) {
                faces.add(entry.getKey());
            }
        }
        return faces.build();
    }
    
    @Override
    public Set<BlockFace> getAllowedFaces() {
        return Collections.unmodifiableSet((Set<? extends BlockFace>)CraftFire.PROPERTY_BY_DIRECTION.keySet());
    }
    
    static {
        AGE = FireBlock.AGE;
        PROPERTY_BY_DIRECTION = FireBlock.PROPERTY_BY_DIRECTION.entrySet().stream().collect(Collectors.toMap(entry -> CraftBlock.notchToBlockFace(entry.getKey()), entry -> entry.getValue()));
    }
}
