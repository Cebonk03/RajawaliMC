// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.HangingMoss;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftHangingMoss extends CraftBlockData implements HangingMoss
{
    private static final BooleanProperty TIP;
    
    public CraftHangingMoss(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isTip() {
        return this.get((Property<Boolean>)CraftHangingMoss.TIP);
    }
    
    @Override
    public void setTip(final boolean tip) {
        this.set((Property<Comparable>)CraftHangingMoss.TIP, tip);
    }
    
    static {
        TIP = HangingMossBlock.TIP;
    }
}
