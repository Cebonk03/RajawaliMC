// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.boss;

import java.util.function.Consumer;
import java.util.Iterator;
import net.minecraft.server.level.ServerPlayer;
import com.google.common.collect.ImmutableList;
import java.util.List;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import com.google.common.base.Preconditions;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.world.BossEvent;
import java.util.function.Supplier;
import java.util.Objects;
import java.util.HashMap;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import java.util.Map;
import net.minecraft.server.level.ServerBossEvent;
import org.bukkit.boss.BossBar;

public class CraftBossBar implements BossBar
{
    private final ServerBossEvent handle;
    private Map<BarFlag, FlagContainer> flags;
    
    public CraftBossBar(final String title, final BarColor color, final BarStyle style, final BarFlag... flags) {
        this.handle = new ServerBossEvent(CraftChatMessage.fromString(title, true)[0], this.convertColor(color), this.convertStyle(style));
        this.initialize();
        for (final BarFlag flag : flags) {
            this.addFlag(flag);
        }
        this.setColor(color);
        this.setStyle(style);
    }
    
    public CraftBossBar(final ServerBossEvent bossBattleServer) {
        this.handle = bossBattleServer;
        this.initialize();
    }
    
    private void initialize() {
        this.flags = new HashMap<BarFlag, FlagContainer>();
        final Map<BarFlag, FlagContainer> flags = this.flags;
        final BarFlag darken_SKY = BarFlag.DARKEN_SKY;
        final ServerBossEvent handle = this.handle;
        Objects.requireNonNull(handle);
        final Supplier<Boolean> get = handle::shouldDarkenScreen;
        final ServerBossEvent handle2 = this.handle;
        Objects.requireNonNull(handle2);
        flags.put(darken_SKY, new FlagContainer(get, handle2::setDarkenScreen));
        final Map<BarFlag, FlagContainer> flags2 = this.flags;
        final BarFlag play_BOSS_MUSIC = BarFlag.PLAY_BOSS_MUSIC;
        final ServerBossEvent handle3 = this.handle;
        Objects.requireNonNull(handle3);
        final Supplier<Boolean> get2 = handle3::shouldPlayBossMusic;
        final ServerBossEvent handle4 = this.handle;
        Objects.requireNonNull(handle4);
        flags2.put(play_BOSS_MUSIC, new FlagContainer(get2, handle4::setPlayBossMusic));
        final Map<BarFlag, FlagContainer> flags3 = this.flags;
        final BarFlag create_FOG = BarFlag.CREATE_FOG;
        final ServerBossEvent handle5 = this.handle;
        Objects.requireNonNull(handle5);
        final Supplier<Boolean> get3 = handle5::shouldCreateWorldFog;
        final ServerBossEvent handle6 = this.handle;
        Objects.requireNonNull(handle6);
        flags3.put(create_FOG, new FlagContainer(get3, handle6::setCreateWorldFog));
    }
    
    private BarColor convertColor(final BossEvent.BossBarColor color) {
        return BarColor.valueOf(color.name());
    }
    
    private BossEvent.BossBarColor convertColor(final BarColor color) {
        return BossEvent.BossBarColor.valueOf(color.name());
    }
    
    private BossEvent.BossBarOverlay convertStyle(final BarStyle style) {
        return switch (style) {
            default -> throw new MatchException(null, null);
            case SOLID -> BossEvent.BossBarOverlay.PROGRESS;
            case SEGMENTED_6 -> BossEvent.BossBarOverlay.NOTCHED_6;
            case SEGMENTED_10 -> BossEvent.BossBarOverlay.NOTCHED_10;
            case SEGMENTED_12 -> BossEvent.BossBarOverlay.NOTCHED_12;
            case SEGMENTED_20 -> BossEvent.BossBarOverlay.NOTCHED_20;
        };
    }
    
    private BarStyle convertStyle(final BossEvent.BossBarOverlay style) {
        return switch (style) {
            default -> throw new MatchException(null, null);
            case PROGRESS -> BarStyle.SOLID;
            case NOTCHED_6 -> BarStyle.SEGMENTED_6;
            case NOTCHED_10 -> BarStyle.SEGMENTED_10;
            case NOTCHED_12 -> BarStyle.SEGMENTED_12;
            case NOTCHED_20 -> BarStyle.SEGMENTED_20;
        };
    }
    
    @Override
    public String getTitle() {
        return CraftChatMessage.fromComponent(this.handle.name);
    }
    
    @Override
    public void setTitle(final String title) {
        this.handle.name = CraftChatMessage.fromString(title, true)[0];
        this.handle.broadcast(ClientboundBossEventPacket::createUpdateNamePacket);
    }
    
    @Override
    public BarColor getColor() {
        return this.convertColor(this.handle.color);
    }
    
    @Override
    public void setColor(final BarColor color) {
        this.handle.color = this.convertColor(color);
        this.handle.broadcast(ClientboundBossEventPacket::createUpdateStylePacket);
    }
    
    @Override
    public BarStyle getStyle() {
        return this.convertStyle(this.handle.overlay);
    }
    
    @Override
    public void setStyle(final BarStyle style) {
        this.handle.overlay = this.convertStyle(style);
        this.handle.broadcast(ClientboundBossEventPacket::createUpdateStylePacket);
    }
    
    @Override
    public void addFlag(final BarFlag flag) {
        final FlagContainer flagContainer = this.flags.get(flag);
        if (flagContainer != null) {
            flagContainer.set.accept(true);
        }
    }
    
    @Override
    public void removeFlag(final BarFlag flag) {
        final FlagContainer flagContainer = this.flags.get(flag);
        if (flagContainer != null) {
            flagContainer.set.accept(false);
        }
    }
    
    @Override
    public boolean hasFlag(final BarFlag flag) {
        final FlagContainer flagContainer = this.flags.get(flag);
        return flagContainer != null && flagContainer.get.get();
    }
    
    @Override
    public void setProgress(final double progress) {
        Preconditions.checkArgument(progress >= 0.0 && progress <= 1.0, "Progress must be between 0.0 and 1.0 (%s)", (Object)progress);
        this.handle.setProgress((float)progress);
    }
    
    @Override
    public double getProgress() {
        return this.handle.getProgress();
    }
    
    @Override
    public void addPlayer(final Player player) {
        Preconditions.checkArgument(player != null, (Object)"player == null");
        Preconditions.checkArgument(((CraftPlayer)player).getHandle().connection != null, (Object)"player is not fully connected (wait for PlayerJoinEvent)");
        this.handle.addPlayer(((CraftPlayer)player).getHandle());
    }
    
    @Override
    public void removePlayer(final Player player) {
        Preconditions.checkArgument(player != null, (Object)"player == null");
        this.handle.removePlayer(((CraftPlayer)player).getHandle());
    }
    
    @Override
    public List<Player> getPlayers() {
        final ImmutableList.Builder<Player> players = ImmutableList.builder();
        for (final ServerPlayer p : this.handle.getPlayers()) {
            players.add(p.getBukkitEntity());
        }
        return players.build();
    }
    
    @Override
    public void setVisible(final boolean visible) {
        this.handle.setVisible(visible);
    }
    
    @Override
    public boolean isVisible() {
        return this.handle.visible;
    }
    
    @Override
    public void show() {
        this.handle.setVisible(true);
    }
    
    @Override
    public void hide() {
        this.handle.setVisible(false);
    }
    
    @Override
    public void removeAll() {
        for (final Player player : this.getPlayers()) {
            this.removePlayer(player);
        }
    }
    
    public ServerBossEvent getHandle() {
        return this.handle;
    }
    
    private final class FlagContainer
    {
        private final Supplier<Boolean> get;
        private final Consumer<Boolean> set;
        
        private FlagContainer(final CraftBossBar craftBossBar, final Supplier<Boolean> get, final Consumer<Boolean> set) {
            this.get = get;
            this.set = set;
        }
    }
}
