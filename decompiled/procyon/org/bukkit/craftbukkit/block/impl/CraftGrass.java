// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Snowable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftGrass extends CraftBlockData implements Snowable
{
    private static final BooleanProperty SNOWY;
    
    public CraftGrass(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isSnowy() {
        return this.get((Property<Boolean>)CraftGrass.SNOWY);
    }
    
    @Override
    public void setSnowy(final boolean snowy) {
        this.set((Property<Comparable>)CraftGrass.SNOWY, snowy);
    }
    
    static {
        SNOWY = SnowyDirtBlock.SNOWY;
    }
}
