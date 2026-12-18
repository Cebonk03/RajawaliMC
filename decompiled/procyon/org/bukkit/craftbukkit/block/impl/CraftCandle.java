// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Candle;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCandle extends CraftBlockData implements Candle
{
    private static final IntegerProperty CANDLES;
    private static final BooleanProperty LIT;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftCandle(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getCandles() {
        return this.get((Property<Integer>)CraftCandle.CANDLES);
    }
    
    @Override
    public void setCandles(final int candles) {
        this.set((Property<Comparable>)CraftCandle.CANDLES, candles);
    }
    
    @Override
    public int getMinimumCandles() {
        return CraftCandle.CANDLES.min;
    }
    
    @Override
    public int getMaximumCandles() {
        return CraftCandle.CANDLES.max;
    }
    
    @Override
    public boolean isLit() {
        return this.get((Property<Boolean>)CraftCandle.LIT);
    }
    
    @Override
    public void setLit(final boolean lit) {
        this.set((Property<Comparable>)CraftCandle.LIT, lit);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftCandle.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftCandle.WATERLOGGED, waterlogged);
    }
    
    static {
        CANDLES = CandleBlock.CANDLES;
        LIT = CandleBlock.LIT;
        WATERLOGGED = CandleBlock.WATERLOGGED;
    }
}
