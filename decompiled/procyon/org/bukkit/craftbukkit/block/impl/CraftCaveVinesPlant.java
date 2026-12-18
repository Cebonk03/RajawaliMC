// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.CaveVinesPlantBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.CaveVinesPlant;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCaveVinesPlant extends CraftBlockData implements CaveVinesPlant
{
    private static final BooleanProperty BERRIES;
    
    public CraftCaveVinesPlant(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean hasBerries() {
        return this.get((Property<Boolean>)CraftCaveVinesPlant.BERRIES);
    }
    
    @Override
    public void setBerries(final boolean berries) {
        this.set((Property<Comparable>)CraftCaveVinesPlant.BERRIES, berries);
    }
    
    static {
        BERRIES = CaveVinesPlantBlock.BERRIES;
    }
}
