// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.Collections;
import net.minecraft.world.level.Level;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;

public interface Shearable
{
    default void shear(final ServerLevel level, final SoundSource source, final ItemStack shears, final List<ItemStack> drops) {
        this.shear(level, source, shears);
    }
    
    void shear(final ServerLevel p0, final SoundSource p1, final ItemStack p2);
    
    boolean readyForShearing();
    
    Level level();
    
    default List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack shears) {
        return Collections.emptyList();
    }
}
