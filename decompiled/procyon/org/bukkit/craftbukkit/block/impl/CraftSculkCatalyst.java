// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SculkCatalystBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.SculkCatalyst;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftSculkCatalyst extends CraftBlockData implements SculkCatalyst
{
    private static final BooleanProperty PULSE;
    
    public CraftSculkCatalyst(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isBloom() {
        return this.get((Property<Boolean>)CraftSculkCatalyst.PULSE);
    }
    
    @Override
    public void setBloom(final boolean bloom) {
        this.set((Property<Comparable>)CraftSculkCatalyst.PULSE, bloom);
    }
    
    static {
        PULSE = SculkCatalystBlock.PULSE;
    }
}
