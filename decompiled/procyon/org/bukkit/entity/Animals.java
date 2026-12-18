// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public interface Animals extends Breedable
{
    @Nullable
    UUID getBreedCause();
    
    void setBreedCause(@Nullable final UUID p0);
    
    boolean isLoveMode();
    
    int getLoveModeTicks();
    
    void setLoveModeTicks(final int p0);
    
    boolean isBreedItem(@NotNull final ItemStack p0);
    
    boolean isBreedItem(@NotNull final Material p0);
}
