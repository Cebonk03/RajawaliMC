// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.transformation.global;

import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.bukkit.ChatColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import java.util.function.Predicate;
import org.spongepowered.configurate.transformation.TransformAction;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.bukkit.configuration.file.YamlConfiguration;
import org.slf4j.Logger;

public final class LegacyPaperConfig
{
    private static final Logger LOGGER;
    
    private LegacyPaperConfig() {
    }
    
    public static ConfigurationTransformation transformation(final YamlConfiguration spigotConfiguration) {
        return ConfigurationTransformation.chain(new ConfigurationTransformation[] { (ConfigurationTransformation)versioned(), notVersioned(spigotConfiguration) });
    }
    
    private static ConfigurationTransformation.Versioned versioned() {
        return ConfigurationTransformation.versionedBuilder().versionKey(new Object[] { "config-version" }).addVersion(11, ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "settings", "play-in-use-item-spam-threshold" }), TransformAction.rename((Object)"incoming-packet-spam-threshold")).build()).addVersion(14, ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "settings", "spam-limiter", "tab-spam-increment" }), (path, value) -> {
            if (value.getInt() == 10) {
                value.set((Object)2);
            }
            return null;
        }).build()).addVersion(15, ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "settings" }), (path, value) -> {
            value.node(new Object[] { "async-chunks", "threads" }).set((Object)(-1));
            return null;
        }).build()).addVersion(21, ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "use-display-name-in-quit-message" }), (path, value) -> new Object[] { "settings", "use-display-name-in-quit-message" }).build()).addVersion(23, ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "settings", "chunk-loading", "global-max-chunk-load-rate" }), (path, value) -> {
            if (value.getDouble() == 300.0) {
                value.set((Object)(-1.0));
            }
            return null;
        }).build()).addVersion(25, ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "settings", "chunk-loading", "player-max-concurrent-loads" }), (path, value) -> {
            if (value.getDouble() == 4.0) {
                value.set((Object)20.0);
            }
            return null;
        }).build()).build();
    }
    
    private static ConfigurationTransformation notVersioned(final YamlConfiguration spigotConfiguration) {
        return ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "settings" }), (path, value) -> {
            final ConfigurationNode node = value.node(new Object[] { "async-chunks" });
            if (node.hasChild(new Object[] { "load-threads" })) {
                if (!node.hasChild(new Object[] { "threads" })) {
                    node.node(new Object[] { "threads" }).set((Object)node.node(new Object[] { "load-threads" }).getInt());
                }
                node.removeChild((Object)"load-threads");
            }
            node.removeChild((Object)"generation");
            node.removeChild((Object)"enabled");
            node.removeChild((Object)"thread-per-world-generation");
            return null;
        }).addAction(NodePath.path(new Object[] { "allow-perm-block-break-exploits" }), (path, value) -> new Object[] { "settings", "unsupported-settings", "allow-permanent-block-break-exploits" }).addAction(NodePath.path(new Object[] { "settings", "unsupported-settings", "allow-tnt-duplication" }), TransformAction.rename((Object)"allow-piston-duplication")).addAction(NodePath.path(new Object[] { "settings", "save-player-data" }), (path, value) -> {
            final Object val = value.raw();
            if (val instanceof final Boolean bool) {
                spigotConfiguration.set("players.disable-saving", !bool);
            }
            value.raw((Object)null);
            return null;
        }).addAction(NodePath.path(new Object[] { "settings", "log-named-entity-deaths" }), (path, value) -> {
            final Object val = value.raw();
            if (val instanceof final Boolean bool) {
                if (!bool) {
                    spigotConfiguration.set("settings.log-named-deaths", false);
                }
            }
            value.raw((Object)null);
            return null;
        }).build();
    }
    
    public static ConfigurationTransformation toNewFormat() {
        return ConfigurationTransformation.chain(new ConfigurationTransformation[] { (ConfigurationTransformation)ConfigurationTransformation.versionedBuilder().versionKey(new Object[] { "config-version" }).addVersion(28, newFormatTransformation()).build(), ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "config-version" }), TransformAction.rename((Object)"_version")).build() });
    }
    
    private static ConfigurationTransformation newFormatTransformation() {
        final ConfigurationTransformation.Builder builder = ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "verbose" }), TransformAction.remove()).addAction(NodePath.path(new Object[] { "unsupported-settings", "allow-headless-pistons-readme" }), TransformAction.remove()).addAction(NodePath.path(new Object[] { "unsupported-settings", "allow-permanent-block-break-exploits-readme" }), TransformAction.remove()).addAction(NodePath.path(new Object[] { "unsupported-settings", "allow-piston-duplication-readme" }), TransformAction.remove()).addAction(NodePath.path(new Object[] { "packet-limiter", "limits", "all" }), (path, value) -> new Object[] { "packet-limiter", "all-packets" }).addAction(NodePath.path(new Object[] { "packet-limiter", "limits" }), (path, value) -> new Object[] { "packet-limiter", "overrides" }).addAction(NodePath.path(new Object[] { "packet-limiter", "overrides", ConfigurationTransformation.WILDCARD_OBJECT }), (path, value) -> {
            final Object keyValue = value.key();
            if (keyValue != null && keyValue.toString().equals("PacketPlayInAutoRecipe")) {
                return path.with(path.size() - 1, (Object)ServerboundPlaceRecipePacket.class.getSimpleName()).array();
            }
            return null;
        }).addAction(NodePath.path(new Object[] { "loggers" }), TransformAction.rename((Object)"logging"));
        moveFromRootAndRename(builder, "incoming-packet-spam-threshold", "incoming-packet-threshold", "spam-limiter");
        moveFromRoot(builder, "save-empty-scoreboard-teams", "scoreboards");
        moveFromRoot(builder, "track-plugin-scoreboards", "scoreboards");
        moveFromRoot(builder, "suggest-player-names-when-null-tab-completions", "commands");
        moveFromRoot(builder, "time-command-affects-all-worlds", "commands");
        moveFromRoot(builder, "fix-target-selector-tag-completion", "commands");
        moveFromRoot(builder, "log-player-ip-addresses", "loggers");
        moveFromRoot(builder, "use-display-name-in-quit-message", "messages");
        moveFromRootAndRename(builder, "console-has-all-permissions", "has-all-permissions", "console");
        moveFromRootAndRename(builder, "bungee-online-mode", "online-mode", "proxies", "bungee-cord");
        moveFromRootAndRename(builder, "velocity-support", "velocity", "proxies");
        moveFromRoot(builder, "book-size", "item-validation");
        moveFromRoot(builder, "resolve-selectors-in-books", "item-validation");
        moveFromRoot(builder, "enable-player-collisions", "collisions");
        moveFromRoot(builder, "send-full-pos-for-hard-colliding-entities", "collisions");
        moveFromRootAndRename(builder, "player-auto-save-rate", "rate", "player-auto-save");
        moveFromRootAndRename(builder, "max-player-auto-save-per-tick", "max-per-tick", "player-auto-save");
        moveFromRootToMisc(builder, "max-joins-per-tick");
        moveFromRootToMisc(builder, "fix-entity-position-desync");
        moveFromRootToMisc(builder, "load-permissions-yml-before-plugins");
        moveFromRootToMisc(builder, "region-file-cache-size");
        moveFromRootToMisc(builder, "use-alternative-luck-formula");
        moveFromRootToMisc(builder, "lag-compensate-block-breaking");
        moveFromRootToMisc(builder, "use-dimension-type-for-custom-spawners");
        moveFromRoot(builder, "proxy-protocol", "proxies");
        miniMessageWithTranslatable(builder, String::isBlank, "multiplayer.disconnect.authservers_down", "messages", "kick", "authentication-servers-down");
        miniMessageWithTranslatable(builder, Predicate.isEqual("Flying is not enabled on this server"), "multiplayer.disconnect.flying", "messages", "kick", "flying-player");
        miniMessageWithTranslatable(builder, Predicate.isEqual("Flying is not enabled on this server"), "multiplayer.disconnect.flying", "messages", "kick", "flying-vehicle");
        miniMessage(builder, "messages", "kick", "connection-throttle");
        miniMessage(builder, "messages", "no-permission");
        miniMessageWithTranslatable(builder, Predicate.isEqual("&cSent too many packets"), Component.translatable("disconnect.exceeded_packet_rate", NamedTextColor.RED), "packet-limiter", "kick-message");
        return builder.build();
    }
    
    private static void miniMessageWithTranslatable(final ConfigurationTransformation.Builder builder, final Predicate<String> englishCheck, final String i18nKey, final String... strPath) {
        miniMessageWithTranslatable(builder, englishCheck, Component.translatable(i18nKey), strPath);
    }
    
    private static void miniMessageWithTranslatable(final ConfigurationTransformation.Builder builder, final Predicate<String> englishCheck, final Component component, final String... strPath) {
        builder.addAction(NodePath.path((Object[])strPath), (path, value) -> {
            final Object val = value.raw();
            if (val != null) {
                final String strVal = val.toString();
                if (!englishCheck.test(strVal)) {
                    value.set((Object)miniMessage(strVal));
                    return null;
                }
            }
            value.set(((ComponentSerializer<Component, O, Object>)MiniMessage.miniMessage()).serialize(component));
            return null;
        });
    }
    
    private static void miniMessage(final ConfigurationTransformation.Builder builder, final String... strPath) {
        builder.addAction(NodePath.path((Object[])strPath), (path, value) -> {
            final Object val = value.raw();
            if (val != null) {
                value.set((Object)miniMessage(val.toString()));
            }
            return null;
        });
    }
    
    private static String miniMessage(final String input) {
        return ((ComponentSerializer<TextComponent, O, String>)MiniMessage.miniMessage()).serialize(LegacyComponentSerializer.legacySection().deserialize(ChatColor.translateAlternateColorCodes('&', input)));
    }
    
    private static void moveFromRootToMisc(final ConfigurationTransformation.Builder builder, final String key) {
        moveFromRoot(builder, key, "misc");
    }
    
    private static void moveFromRoot(final ConfigurationTransformation.Builder builder, final String key, final String... parents) {
        moveFromRootAndRename(builder, key, key, parents);
    }
    
    private static void moveFromRootAndRename(final ConfigurationTransformation.Builder builder, final String oldKey, final String newKey, final String... parents) {
        builder.addAction(NodePath.path(new Object[] { oldKey }), (path, value) -> {
            final Object[] newPath = new Object[parents.length + 1];
            newPath[parents.length] = newKey;
            System.arraycopy(parents, 0, newPath, 0, parents.length);
            return newPath;
        });
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
