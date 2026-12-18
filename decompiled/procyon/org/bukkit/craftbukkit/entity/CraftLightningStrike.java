// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.Nullable;
import com.google.common.base.Preconditions;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.entity.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.LightningStrike;

public class CraftLightningStrike extends CraftEntity implements LightningStrike
{
    private final LightningStrike.Spigot spigot;
    
    public CraftLightningStrike(final CraftServer server, final LightningBolt entity) {
        super(server, entity);
        this.spigot = new LightningStrike.Spigot() {
            @Override
            public boolean isSilent() {
                return false;
            }
        };
    }
    
    @Override
    public LightningBolt getHandle() {
        return (LightningBolt)super.entity;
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
    public void setFlashes(final int flashes) {
        this.getHandle().flashes = flashes;
    }
    
    @Override
    public int getLifeTicks() {
        return this.getHandle().life;
    }
    
    @Override
    public void setLifeTicks(final int ticks) {
        this.getHandle().life = ticks;
    }
    
    @Override
    public Player getCausingPlayer() {
        final ServerPlayer player = this.getHandle().getCause();
        return (player != null) ? player.getBukkitEntity() : null;
    }
    
    @Override
    public void setCausingPlayer(final Player player) {
        this.getHandle().setCause((player != null) ? ((CraftPlayer)player).getHandle() : null);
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
    public void setFlashCount(final int flashes) {
        Preconditions.checkArgument(flashes >= 0, (Object)"Flashes has to be a positive number!");
        this.getHandle().flashes = flashes;
    }
    
    @Nullable
    @Override
    public Entity getCausingEntity() {
        final ServerPlayer cause = this.getHandle().getCause();
        return (cause == null) ? null : cause.getBukkitEntity();
    }
}
