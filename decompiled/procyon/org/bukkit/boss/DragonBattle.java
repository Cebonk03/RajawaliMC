// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.boss;

import java.util.List;
import io.papermc.paper.math.Position;
import org.bukkit.entity.EnderCrystal;
import java.util.Collection;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.EnderDragon;

public interface DragonBattle
{
    @Nullable
    EnderDragon getEnderDragon();
    
    @NotNull
    BossBar getBossBar();
    
    @Nullable
    Location getEndPortalLocation();
    
    boolean generateEndPortal(final boolean p0);
    
    boolean hasBeenPreviouslyKilled();
    
    void setPreviouslyKilled(final boolean p0);
    
    void initiateRespawn();
    
    boolean initiateRespawn(@Nullable final Collection<EnderCrystal> p0);
    
    @NotNull
    RespawnPhase getRespawnPhase();
    
    boolean setRespawnPhase(@NotNull final RespawnPhase p0);
    
    void resetCrystals();
    
    int getGatewayCount();
    
    boolean spawnNewGateway();
    
    void spawnNewGateway(@NotNull final Position p0);
    
    List<EnderCrystal> getRespawnCrystals();
    
    List<EnderCrystal> getHealingCrystals();
    
    public enum RespawnPhase
    {
        START, 
        PREPARING_TO_SUMMON_PILLARS, 
        SUMMONING_PILLARS, 
        SUMMONING_DRAGON, 
        END, 
        NONE;
    }
}
