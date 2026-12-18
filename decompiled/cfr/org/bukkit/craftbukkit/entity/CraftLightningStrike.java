/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LightningBolt;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public class CraftLightningStrike
extends CraftEntity
implements LightningStrike {
    private final LightningStrike.Spigot spigot = new LightningStrike.Spigot(this){
        private static transient /* synthetic */ String xhVjFkBAcR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public boolean isSilent() {
            return false;
        }
    };
    private static transient /* synthetic */ String DZRbkSDLsm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftLightningStrike(CraftServer server, LightningBolt entity) {
        super(server, entity);
    }

    @Override
    public LightningBolt getHandle() {
        return (LightningBolt)this.entity;
    }

    @Override
    public boolean isEffect() {
        return this.getHandle().isEffect;
    }

    @Override
    public int getFlashes() {
        return this.getHandle().flashes;
    }

    @Override
    public void setFlashes(int flashes) {
        this.getHandle().flashes = flashes;
    }

    @Override
    public int getLifeTicks() {
        return this.getHandle().life;
    }

    @Override
    public void setLifeTicks(int ticks) {
        this.getHandle().life = ticks;
    }

    @Override
    public Player getCausingPlayer() {
        ServerPlayer player = this.getHandle().getCause();
        return player != null ? player.getBukkitEntity() : null;
    }

    @Override
    public void setCausingPlayer(Player player) {
        this.getHandle().setCause(player != null ? ((CraftPlayer)player).getHandle() : null);
    }

    @Override
    public LightningStrike.Spigot spigot() {
        return this.spigot;
    }

    @Override
    public int getFlashCount() {
        return this.getHandle().flashes;
    }

    @Override
    public void setFlashCount(int flashes) {
        Preconditions.checkArgument(flashes >= 0, "Flashes has to be a positive number!");
        this.getHandle().flashes = flashes;
    }

    @Override
    @Nullable
    public Entity getCausingEntity() {
        ServerPlayer cause = this.getHandle().getCause();
        return cause == null ? null : cause.getBukkitEntity();
    }
}

