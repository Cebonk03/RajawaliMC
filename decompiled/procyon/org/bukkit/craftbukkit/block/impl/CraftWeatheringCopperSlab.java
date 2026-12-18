// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.Property;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Slab;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftWeatheringCopperSlab extends CraftBlockData implements Slab
{
    private static final EnumProperty<SlabType> TYPE;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftWeatheringCopperSlab(final BlockState state) {
        super(state);
    }
    
    @Override
    public Type getType() {
        return this.get(CraftWeatheringCopperSlab.TYPE, Type.class);
    }
    
    @Override
    public void setType(final Type type) {
        Preconditions.checkArgument(type != null, (Object)"type cannot be null!");
        this.set(CraftWeatheringCopperSlab.TYPE, (Enum<Enum>)type);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftWeatheringCopperSlab.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftWeatheringCopperSlab.WATERLOGGED, waterlogged);
    }
    
    static {
        TYPE = SlabBlock.TYPE;
        WATERLOGGED = SlabBlock.WATERLOGGED;
    }
}
