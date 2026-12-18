// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.MultifaceBlock;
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
import org.bukkit.block.data.type.GlowLichen;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftGlowLichen extends CraftBlockData implements GlowLichen
{
    private static final BooleanProperty WATERLOGGED;
    private static final Map<BlockFace, BooleanProperty> PROPERTY_BY_DIRECTION;
    
    public CraftGlowLichen(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftGlowLichen.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftGlowLichen.WATERLOGGED, waterlogged);
    }
    
    @Override
    public boolean hasFace(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        final BooleanProperty property = CraftGlowLichen.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftGlowLichen.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        return this.get((Property<Boolean>)property);
    }
    
    @Override
    public void setFace(final BlockFace blockFace, final boolean face) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        final BooleanProperty property = CraftGlowLichen.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftGlowLichen.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        this.set((Property<Comparable>)property, face);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        final ImmutableSet.Builder<BlockFace> faces = ImmutableSet.builder();
        for (final Map.Entry<BlockFace, BooleanProperty> entry : CraftGlowLichen.PROPERTY_BY_DIRECTION.entrySet()) {
            if (this.get((Property<Boolean>)entry.getValue())) {
                faces.add(entry.getKey());
            }
        }
        return faces.build();
    }
    
    @Override
    public Set<BlockFace> getAllowedFaces() {
        return Collections.unmodifiableSet((Set<? extends BlockFace>)CraftGlowLichen.PROPERTY_BY_DIRECTION.keySet());
    }
    
    static {
        WATERLOGGED = MultifaceBlock.WATERLOGGED;
        PROPERTY_BY_DIRECTION = Map.of(BlockFace.DOWN, BlockStateProperties.DOWN, BlockFace.EAST, BlockStateProperties.EAST, BlockFace.NORTH, BlockStateProperties.NORTH, BlockFace.SOUTH, BlockStateProperties.SOUTH, BlockFace.UP, BlockStateProperties.UP, BlockFace.WEST, BlockStateProperties.WEST);
    }
}
