// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Lightable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftRedStoneOre extends CraftBlockData implements Lightable
{
    private static final BooleanProperty LIT;
    
    public CraftRedStoneOre(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isLit() {
        return this.get((Property<Boolean>)CraftRedStoneOre.LIT);
    }
    
    @Override
    public void setLit(final boolean lit) {
        this.set((Property<Comparable>)CraftRedStoneOre.LIT, lit);
    }
    
    static {
        LIT = RedStoneOreBlock.LIT;
    }
}
