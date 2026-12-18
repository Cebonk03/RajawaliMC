/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.boss;

import io.papermc.paper.math.Position;
import java.util.Collection;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.EnderDragon;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

public interface DragonBattle {
    @Nullable
    public EnderDragon getEnderDragon();

    @NotNull
    public BossBar getBossBar();

    @Nullable
    public Location getEndPortalLocation();

    public boolean generateEndPortal(boolean var1);

    public boolean hasBeenPreviouslyKilled();

    public void setPreviouslyKilled(boolean var1);

    public void initiateRespawn();

    public boolean initiateRespawn(@Nullable Collection<EnderCrystal> var1);

    @NotNull
    public RespawnPhase getRespawnPhase();

    public boolean setRespawnPhase(@NotNull RespawnPhase var1);

    public void resetCrystals();

    public int getGatewayCount();

    public boolean spawnNewGateway();

    public void spawnNewGateway(@NotNull Position var1);

    public @NotNull @Unmodifiable List<EnderCrystal> getRespawnCrystals();

    public @NotNull @Unmodifiable List<EnderCrystal> getHealingCrystals();

    public static enum RespawnPhase {
        START,
        PREPARING_TO_SUMMON_PILLARS,
        SUMMONING_PILLARS,
        SUMMONING_DRAGON,
        END,
        NONE;

    }
}

