// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BrewingStandBlock;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.BrewingStand;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBrewingStand extends CraftBlockData implements BrewingStand
{
    private static final BooleanProperty[] HAS_BOTTLE;
    
    public CraftBrewingStand(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean hasBottle(final int index) {
        return this.get((Property<Boolean>)CraftBrewingStand.HAS_BOTTLE[index]);
    }
    
    @Override
    public void setBottle(final int index, final boolean bottle) {
        this.set((Property<Comparable>)CraftBrewingStand.HAS_BOTTLE[index], bottle);
    }
    
    @Override
    public Set<Integer> getBottles() {
        final ImmutableSet.Builder<Integer> bottles = ImmutableSet.builder();
        for (int index = 0, len = CraftBrewingStand.HAS_BOTTLE.length; index < len; ++index) {
            if (this.get((Property<Boolean>)CraftBrewingStand.HAS_BOTTLE[index])) {
                bottles.add(index);
            }
        }
        return bottles.build();
    }
    
    @Override
    public int getMaximumBottles() {
        return CraftBrewingStand.HAS_BOTTLE.length;
    }
    
    static {
        HAS_BOTTLE = BrewingStandBlock.HAS_BOTTLE;
    }
}
