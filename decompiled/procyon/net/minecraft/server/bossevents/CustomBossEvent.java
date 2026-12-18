// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.bossevents;

import com.mojang.datafixers.util.Function10;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Style;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerPlayer;
import com.google.common.collect.Sets;
import net.minecraft.world.BossEvent;
import net.minecraft.network.chat.Component;
import org.bukkit.craftbukkit.boss.CraftKeyedBossbar;
import javax.annotation.Nullable;
import org.bukkit.boss.KeyedBossBar;
import java.util.UUID;
import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;

public class CustomBossEvent extends ServerBossEvent
{
    private static final int DEFAULT_MAX = 100;
    private final Identifier id;
    private final Set<UUID> players;
    private int value;
    private int max;
    @Nullable
    private KeyedBossBar bossBar;
    
    public KeyedBossBar getBukkitEntity() {
        if (this.bossBar == null) {
            this.bossBar = new CraftKeyedBossbar(this);
        }
        return this.bossBar;
    }
    
    public CustomBossEvent(final Identifier id, final Component name) {
        super(name, BossBarColor.WHITE, BossBarOverlay.PROGRESS);
        this.players = (Set<UUID>)Sets.newHashSet();
        this.max = 100;
        this.id = id;
        this.setProgress(0.0f);
    }
    
    public Identifier getTextId() {
        return this.id;
    }
    
    @Override
    public void addPlayer(final ServerPlayer player) {
        super.addPlayer(player);
        this.players.add(player.getUUID());
    }
    
    public void addOfflinePlayer(final UUID player) {
        this.players.add(player);
    }
    
    @Override
    public void removePlayer(final ServerPlayer player) {
        super.removePlayer(player);
        this.players.remove(player.getUUID());
    }
    
    @Override
    public void removeAllPlayers() {
        super.removeAllPlayers();
        this.players.clear();
    }
    
    public int getValue() {
        return this.value;
    }
    
    public int getMax() {
        return this.max;
    }
    
    public void setValue(final int value) {
        this.value = value;
        this.setProgress(Mth.clamp(value / (float)this.max, 0.0f, 1.0f));
    }
    
    public void setMax(final int max) {
        this.max = max;
        this.setProgress(Mth.clamp(this.value / (float)max, 0.0f, 1.0f));
    }
    
    public final Component getDisplayName() {
        return ComponentUtils.wrapInSquareBrackets(this.getName()).withStyle(style -> style.withColor(this.getColor().getFormatting()).withHoverEvent(new HoverEvent.ShowText(Component.literal(this.getTextId().toString()))).withInsertion(this.getTextId().toString()));
    }
    
    public boolean setPlayers(final Collection<ServerPlayer> players) {
        final Set<UUID> set = (Set<UUID>)Sets.newHashSet();
        final Set<ServerPlayer> set2 = (Set<ServerPlayer>)Sets.newHashSet();
        for (final UUID uuid : this.players) {
            boolean flag = false;
            for (final ServerPlayer serverPlayer : players) {
                if (serverPlayer.getUUID().equals(uuid)) {
                    flag = true;
                    break;
                }
            }
            if (!flag) {
                set.add(uuid);
            }
        }
        for (final ServerPlayer serverPlayer2 : players) {
            boolean flag = false;
            for (final UUID uuid2 : this.players) {
                if (serverPlayer2.getUUID().equals(uuid2)) {
                    flag = true;
                    break;
                }
            }
            if (!flag) {
                set2.add(serverPlayer2);
            }
        }
        for (final UUID uuid : set) {
            for (final ServerPlayer serverPlayer3 : this.getPlayers()) {
                if (serverPlayer3.getUUID().equals(uuid)) {
                    this.removePlayer(serverPlayer3);
                    break;
                }
            }
            this.players.remove(uuid);
        }
        for (final ServerPlayer serverPlayer2 : set2) {
            this.addPlayer(serverPlayer2);
        }
        return !set.isEmpty() || !set2.isEmpty();
    }
    
    public static CustomBossEvent load(final Identifier id, final Packed packed) {
        final CustomBossEvent customBossEvent = new CustomBossEvent(id, packed.name);
        customBossEvent.setVisible(packed.visible);
        customBossEvent.setValue(packed.value);
        customBossEvent.setMax(packed.max);
        customBossEvent.setColor(packed.color);
        customBossEvent.setOverlay(packed.overlay);
        customBossEvent.setDarkenScreen(packed.darkenScreen);
        customBossEvent.setPlayBossMusic(packed.playBossMusic);
        customBossEvent.setCreateWorldFog(packed.createWorldFog);
        final Set<UUID> players = packed.players;
        final CustomBossEvent obj = customBossEvent;
        Objects.requireNonNull(obj);
        players.forEach(obj::addOfflinePlayer);
        return customBossEvent;
    }
    
    public Packed pack() {
        return new Packed(this.getName(), this.isVisible(), this.getValue(), this.getMax(), this.getColor(), this.getOverlay(), this.shouldDarkenScreen(), this.shouldPlayBossMusic(), this.shouldCreateWorldFog(), Set.copyOf((Collection<? extends UUID>)this.players));
    }
    
    public void onPlayerConnect(final ServerPlayer player) {
        if (this.players.contains(player.getUUID())) {
            this.addPlayer(player);
        }
    }
    
    public void onPlayerDisconnect(final ServerPlayer player) {
        super.removePlayer(player);
    }
    
    record Packed(Component name, boolean visible, int value, int max, BossBarColor color, BossBarOverlay overlay, boolean darkenScreen, boolean playBossMusic, boolean createWorldFog, Set<UUID> players) {
        public static final Codec<Packed> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(ComponentSerialization.CODEC.fieldOf("Name").forGetter(Packed::name), Codec.BOOL.optionalFieldOf("Visible", false).forGetter(Packed::visible), Codec.INT.optionalFieldOf("Value", 0).forGetter(Packed::value), Codec.INT.optionalFieldOf("Max", 100).forGetter(Packed::max), BossBarColor.CODEC.optionalFieldOf("Color", BossBarColor.WHITE).forGetter(Packed::color), BossBarOverlay.CODEC.optionalFieldOf("Overlay", BossBarOverlay.PROGRESS).forGetter(Packed::overlay), Codec.BOOL.optionalFieldOf("DarkenScreen", false).forGetter(Packed::darkenScreen), Codec.BOOL.optionalFieldOf("PlayBossMusic", false).forGetter(Packed::playBossMusic), Codec.BOOL.optionalFieldOf("CreateWorldFog", false).forGetter(Packed::createWorldFog), UUIDUtil.CODEC_SET.optionalFieldOf("Players", Set.of()).forGetter(Packed::players)).apply(instance, Packed::new));
        }
    }
}
