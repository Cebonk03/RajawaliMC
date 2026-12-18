// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public interface ZombieVillager extends Zombie
{
    void setVillagerProfession(@NotNull final Villager.Profession p0);
    
    @NotNull
    Villager.Profession getVillagerProfession();
    
    @NotNull
    Villager.Type getVillagerType();
    
    void setVillagerType(@NotNull final Villager.Type p0);
    
    boolean isConverting();
    
    int getConversionTime();
    
    void setConversionTime(final int p0);
    
    @Nullable
    OfflinePlayer getConversionPlayer();
    
    void setConversionPlayer(@Nullable final OfflinePlayer p0);
    
    void setConversionTime(final int p0, final boolean p1);
}
