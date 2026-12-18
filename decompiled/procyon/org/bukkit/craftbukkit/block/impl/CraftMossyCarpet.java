// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.MossyCarpetBlock;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.Direction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import com.google.common.base.Preconditions;
import org.bukkit.block.data.type.Wall;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.bukkit.block.BlockFace;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.MossyCarpet;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftMossyCarpet extends CraftBlockData implements MossyCarpet
{
    private static final BooleanProperty BASE;
    private static final Map<BlockFace, EnumProperty<WallSide>> PROPERTY_BY_DIRECTION;
    
    public CraftMossyCarpet(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isBottom() {
        return this.get((Property<Boolean>)CraftMossyCarpet.BASE);
    }
    
    @Override
    public void setBottom(final boolean bottom) {
        this.set((Property<Comparable>)CraftMossyCarpet.BASE, bottom);
    }
    
    @Override
    public Wall.Height getHeight(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        final EnumProperty<WallSide> property = CraftMossyCarpet.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftMossyCarpet.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        return this.get(property, Wall.Height.class);
    }
    
    @Override
    public void setHeight(final BlockFace blockFace, final Wall.Height height) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(height != null, (Object)"height cannot be null!");
        final EnumProperty<WallSide> property = CraftMossyCarpet.PROPERTY_BY_DIRECTION.get(blockFace);
        Preconditions.checkArgument(property != null, "Invalid blockFace, only %s are allowed!", CraftMossyCarpet.PROPERTY_BY_DIRECTION.keySet().stream().map((Function<? super Object, ?>)Enum::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        this.set(property, (Enum<Enum>)height);
    }
    
    static {
        BASE = MossyCarpetBlock.BASE;
        PROPERTY_BY_DIRECTION = MossyCarpetBlock.PROPERTY_BY_DIRECTION.entrySet().stream().collect(Collectors.toMap(entry -> CraftBlock.notchToBlockFace(entry.getKey()), entry -> entry.getValue()));
    }
}
