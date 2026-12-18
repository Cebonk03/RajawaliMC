/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.transformation.global;

import com.mojang.logging.LogUtils;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.transformation.TransformAction;

public final class LegacyPaperConfig {
    private static final Logger LOGGER = LogUtils.getClassLogger();
    private static transient /* synthetic */ String BCjagaQNPf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LegacyPaperConfig() {
    }

    public static ConfigurationTransformation transformation(YamlConfiguration spigotConfiguration) {
        return ConfigurationTransformation.chain(LegacyPaperConfig.versioned(), LegacyPaperConfig.notVersioned(spigotConfiguration));
    }

    private static ConfigurationTransformation.Versioned versioned() {
        return ConfigurationTransformation.versionedBuilder().versionKey("config-version").addVersion(11, ConfigurationTransformation.builder().addAction(NodePath.path("settings", "play-in-use-item-spam-threshold"), TransformAction.rename("incoming-packet-spam-threshold")).build()).addVersion(14, ConfigurationTransformation.builder().addAction(NodePath.path("settings", "spam-limiter", "tab-spam-increment"), (path, value) -> {
            if (value.getInt() == 10) {
                value.set(2);
            }
            return null;
        }).build()).addVersion(15, ConfigurationTransformation.builder().addAction(NodePath.path("settings"), (path, value) -> {
            value.node("async-chunks", "threads").set(-1);
            return null;
        }).build()).addVersion(21, ConfigurationTransformation.builder().addAction(NodePath.path("use-display-name-in-quit-message"), (path, value) -> new Object[]{"settings", "use-display-name-in-quit-message"}).build()).addVersion(23, ConfigurationTransformation.builder().addAction(NodePath.path("settings", "chunk-loading", "global-max-chunk-load-rate"), (path, value) -> {
            if (value.getDouble() == 300.0) {
                value.set(-1.0);
            }
            return null;
        }).build()).addVersion(25, ConfigurationTransformation.builder().addAction(NodePath.path("settings", "chunk-loading", "player-max-concurrent-loads"), (path, value) -> {
            if (value.getDouble() == 4.0) {
                value.set(20.0);
            }
            return null;
        }).build()).build();
    }

    private static ConfigurationTransformation notVersioned(YamlConfiguration spigotConfiguration) {
        return ConfigurationTransformation.builder().addAction(NodePath.path("settings"), (path, value) -> {
            ConfigurationNode node = value.node("async-chunks");
            if (node.hasChild("load-threads")) {
                if (!node.hasChild("threads")) {
                    node.node("threads").set(node.node("load-threads").getInt());
                }
                node.removeChild("load-threads");
            }
            node.removeChild("generation");
            node.removeChild("enabled");
            node.removeChild("thread-per-world-generation");
            return null;
        }).addAction(NodePath.path("allow-perm-block-break-exploits"), (path, value) -> new Object[]{"settings", "unsupported-settings", "allow-permanent-block-break-exploits"}).addAction(NodePath.path("settings", "unsupported-settings", "allow-tnt-duplication"), TransformAction.rename("allow-piston-duplication")).addAction(NodePath.path("settings", "save-player-data"), (path, value) -> {
            Object val = value.raw();
            if (val instanceof Boolean) {
                Boolean bool = (Boolean)val;
                spigotConfiguration.set("players.disable-saving", bool == false);
            }
            value.raw(null);
            return null;
        }).addAction(NodePath.path("settings", "log-named-entity-deaths"), (path, value) -> {
            Boolean bool;
            Object val = value.raw();
            if (val instanceof Boolean && !(bool = (Boolean)val).booleanValue()) {
                spigotConfiguration.set("settings.log-named-deaths", false);
            }
            value.raw(null);
            return null;
        }).build();
    }

    public static ConfigurationTransformation toNewFormat() {
        return ConfigurationTransformation.chain(ConfigurationTransformation.versionedBuilder().versionKey("config-version").addVersion(28, LegacyPaperConfig.newFormatTransformation()).build(), ConfigurationTransformation.builder().addAction(NodePath.path("config-version"), TransformAction.rename("_version")).build());
    }

    private static ConfigurationTransformation newFormatTransformation() {
        ConfigurationTransformation.Builder builder = ConfigurationTransformation.builder().addAction(NodePath.path("verbose"), TransformAction.remove()).addAction(NodePath.path("unsupported-settings", "allow-headless-pistons-readme"), TransformAction.remove()).addAction(NodePath.path("unsupported-settings", "allow-permanent-block-break-exploits-readme"), TransformAction.remove()).addAction(NodePath.path("unsupported-settings", "allow-piston-duplication-readme"), TransformAction.remove()).addAction(NodePath.path("packet-limiter", "limits", "all"), (path, value) -> new Object[]{"packet-limiter", "all-packets"}).addAction(NodePath.path("packet-limiter", "limits"), (path, value) -> new Object[]{"packet-limiter", "overrides"}).addAction(NodePath.path("packet-limiter", "overrides", ConfigurationTransformation.WILDCARD_OBJECT), (path, value) -> {
            Object keyValue = value.key();
            if (keyValue != null && keyValue.toString().equals("PacketPlayInAutoRecipe")) {
                return path.with(path.size() - 1, ServerboundPlaceRecipePacket.class.getSimpleName()).array();
            }
            return null;
        }).addAction(NodePath.path("loggers"), TransformAction.rename("logging"));
        LegacyPaperConfig.moveFromRootAndRename(builder, "incoming-packet-spam-threshold", "incoming-packet-threshold", "spam-limiter");
        LegacyPaperConfig.moveFromRoot(builder, "save-empty-scoreboard-teams", "scoreboards");
        LegacyPaperConfig.moveFromRoot(builder, "track-plugin-scoreboards", "scoreboards");
        LegacyPaperConfig.moveFromRoot(builder, "suggest-player-names-when-null-tab-completions", "commands");
        LegacyPaperConfig.moveFromRoot(builder, "time-command-affects-all-worlds", "commands");
        LegacyPaperConfig.moveFromRoot(builder, "fix-target-selector-tag-completion", "commands");
        LegacyPaperConfig.moveFromRoot(builder, "log-player-ip-addresses", "loggers");
        LegacyPaperConfig.moveFromRoot(builder, "use-display-name-in-quit-message", "messages");
        LegacyPaperConfig.moveFromRootAndRename(builder, "console-has-all-permissions", "has-all-permissions", "console");
        LegacyPaperConfig.moveFromRootAndRename(builder, "bungee-online-mode", "online-mode", "proxies", "bungee-cord");
        LegacyPaperConfig.moveFromRootAndRename(builder, "velocity-support", "velocity", "proxies");
        LegacyPaperConfig.moveFromRoot(builder, "book-size", "item-validation");
        LegacyPaperConfig.moveFromRoot(builder, "resolve-selectors-in-books", "item-validation");
        LegacyPaperConfig.moveFromRoot(builder, "enable-player-collisions", "collisions");
        LegacyPaperConfig.moveFromRoot(builder, "send-full-pos-for-hard-colliding-entities", "collisions");
        LegacyPaperConfig.moveFromRootAndRename(builder, "player-auto-save-rate", "rate", "player-auto-save");
        LegacyPaperConfig.moveFromRootAndRename(builder, "max-player-auto-save-per-tick", "max-per-tick", "player-auto-save");
        LegacyPaperConfig.moveFromRootToMisc(builder, "max-joins-per-tick");
        LegacyPaperConfig.moveFromRootToMisc(builder, "fix-entity-position-desync");
        LegacyPaperConfig.moveFromRootToMisc(builder, "load-permissions-yml-before-plugins");
        LegacyPaperConfig.moveFromRootToMisc(builder, "region-file-cache-size");
        LegacyPaperConfig.moveFromRootToMisc(builder, "use-alternative-luck-formula");
        LegacyPaperConfig.moveFromRootToMisc(builder, "lag-compensate-block-breaking");
        LegacyPaperConfig.moveFromRootToMisc(builder, "use-dimension-type-for-custom-spawners");
        LegacyPaperConfig.moveFromRoot(builder, "proxy-protocol", "proxies");
        LegacyPaperConfig.miniMessageWithTranslatable(builder, String::isBlank, "multiplayer.disconnect.authservers_down", "messages", "kick", "authentication-servers-down");
        LegacyPaperConfig.miniMessageWithTranslatable(builder, Predicate.isEqual("Flying is not enabled on this server"), "multiplayer.disconnect.flying", "messages", "kick", "flying-player");
        LegacyPaperConfig.miniMessageWithTranslatable(builder, Predicate.isEqual("Flying is not enabled on this server"), "multiplayer.disconnect.flying", "messages", "kick", "flying-vehicle");
        LegacyPaperConfig.miniMessage(builder, "messages", "kick", "connection-throttle");
        LegacyPaperConfig.miniMessage(builder, "messages", "no-permission");
        LegacyPaperConfig.miniMessageWithTranslatable(builder, Predicate.isEqual("&cSent too many packets"), Component.translatable("disconnect.exceeded_packet_rate", (TextColor)NamedTextColor.RED), "packet-limiter", "kick-message");
        return builder.build();
    }

    private static void miniMessageWithTranslatable(ConfigurationTransformation.Builder builder, Predicate<String> englishCheck, String i18nKey, String ... strPath) {
        LegacyPaperConfig.miniMessageWithTranslatable(builder, englishCheck, Component.translatable(i18nKey), strPath);
    }

    private static void miniMessageWithTranslatable(ConfigurationTransformation.Builder builder, Predicate<String> englishCheck, Component component, String ... strPath) {
        builder.addAction(NodePath.path(strPath), (path, value) -> {
            String strVal;
            Object val = value.raw();
            if (val != null && !englishCheck.test(strVal = val.toString())) {
                value.set(LegacyPaperConfig.miniMessage(strVal));
                return null;
            }
            value.set(MiniMessage.miniMessage().serialize(component));
            return null;
        });
    }

    private static void miniMessage(ConfigurationTransformation.Builder builder, String ... strPath) {
        builder.addAction(NodePath.path(strPath), (path, value) -> {
            Object val = value.raw();
            if (val != null) {
                value.set(LegacyPaperConfig.miniMessage(val.toString()));
            }
            return null;
        });
    }

    private static String miniMessage(String input) {
        return (String)MiniMessage.miniMessage().serialize(LegacyComponentSerializer.legacySection().deserialize(ChatColor.translateAlternateColorCodes('&', input)));
    }

    private static void moveFromRootToMisc(ConfigurationTransformation.Builder builder, String key) {
        LegacyPaperConfig.moveFromRoot(builder, key, "misc");
    }

    private static void moveFromRoot(ConfigurationTransformation.Builder builder, String key, String ... parents) {
        LegacyPaperConfig.moveFromRootAndRename(builder, key, key, parents);
    }

    private static void moveFromRootAndRename(ConfigurationTransformation.Builder builder, String oldKey, String newKey, String ... parents) {
        builder.addAction(NodePath.path(oldKey), (path, value) -> {
            Object[] newPath = new Object[parents.length + 1];
            newPath[parents.length] = newKey;
            System.arraycopy(parents, 0, newPath, 0, parents.length);
            return newPath;
        });
    }
}

