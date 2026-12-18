// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure;

import net.minecraft.world.BossEvent;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;
import com.google.common.collect.Collections2;
import net.minecraft.server.level.ServerPlayer;
import net.kyori.adventure.bossbar.BossBarViewer;
import java.util.Set;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.kyori.adventure.text.Component;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.kyori.adventure.bossbar.BossBarImplementation;
import net.kyori.adventure.bossbar.BossBar;

public final class BossBarImplementationImpl implements BossBar.Listener, BossBarImplementation
{
    private final BossBar bar;
    private ServerBossEvent vanilla;
    
    public BossBarImplementationImpl(final BossBar bar) {
        this.bar = bar;
    }
    
    public void playerShow(final CraftPlayer player) {
        if (this.vanilla == null) {
            this.vanilla = new ServerBossEvent(PaperAdventure.asVanilla(this.bar.name()), PaperAdventure.asVanilla(this.bar.color()), PaperAdventure.asVanilla(this.bar.overlay()));
            this.vanilla.adventure = this.bar;
            this.bar.addListener((BossBar.Listener)this);
        }
        this.vanilla.addPlayer(player.getHandle());
    }
    
    public void playerHide(final CraftPlayer player) {
        if (this.vanilla != null) {
            this.vanilla.removePlayer(player.getHandle());
            if (this.vanilla.getPlayers().isEmpty()) {
                this.bar.removeListener((BossBar.Listener)this);
                this.vanilla = null;
            }
        }
    }
    
    public void bossBarNameChanged(final BossBar bar, final Component oldName, final Component newName) {
        this.maybeBroadcast(ClientboundBossEventPacket::createUpdateNamePacket);
    }
    
    public void bossBarProgressChanged(final BossBar bar, final float oldProgress, final float newProgress) {
        this.maybeBroadcast(ClientboundBossEventPacket::createUpdateProgressPacket);
    }
    
    public void bossBarColorChanged(final BossBar bar, final BossBar.Color oldColor, final BossBar.Color newColor) {
        this.maybeBroadcast(ClientboundBossEventPacket::createUpdateStylePacket);
    }
    
    public void bossBarOverlayChanged(final BossBar bar, final BossBar.Overlay oldOverlay, final BossBar.Overlay newOverlay) {
        this.maybeBroadcast(ClientboundBossEventPacket::createUpdateStylePacket);
    }
    
    public void bossBarFlagsChanged(final BossBar bar, final Set<BossBar.Flag> flagsAdded, final Set<BossBar.Flag> flagsRemoved) {
        this.maybeBroadcast(ClientboundBossEventPacket::createUpdatePropertiesPacket);
    }
    
    @NotNull
    public Iterable<? extends BossBarViewer> viewers() {
        return (Iterable<? extends BossBarViewer>)((this.vanilla == null) ? Set.of() : Collections2.transform(this.vanilla.getPlayers(), ServerPlayer::getBukkitEntity));
    }
    
    private void maybeBroadcast(final Function<BossEvent, ClientboundBossEventPacket> fn) {
        if (this.vanilla != null) {
            this.vanilla.broadcast(fn);
        }
    }
}
