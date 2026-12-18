/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command;

import com.destroystokyo.paper.util.VersionFetcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.StringUtil;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperVersionCommand {
    public static final String DESCRIPTION = "Gets the version of this server including any plugins in use";
    private static final Component NOT_RUNNING = ((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append((Component)Component.text("This server is not running any plugin by that name."))).appendNewline()).append(Component.text("Use /plugins to get a list of plugins.").clickEvent(ClickEvent.suggestCommand("/plugins")))).build();
    private static final JoinConfiguration PLAYER_JOIN_CONFIGURATION = JoinConfiguration.separators(Component.text(", ", (TextColor)NamedTextColor.WHITE), Component.text(", and ", (TextColor)NamedTextColor.WHITE));
    private static final Component FAILED_TO_FETCH = Component.text("Could not fetch version information!", (TextColor)NamedTextColor.RED);
    private static final Component FETCHING = Component.text("Checking version, please wait...", (TextColor)NamedTextColor.WHITE, TextDecoration.ITALIC);
    private final VersionFetcher versionFetcher = CraftMagicNumbers.INSTANCE.getVersionFetcher();
    private CompletableFuture<ComputedVersion> computedVersion = CompletableFuture.completedFuture(new ComputedVersion(Component.empty(), -1L));
    private static transient /* synthetic */ String mqvgorcFnh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static LiteralCommandNode<CommandSourceStack> create() {
        PaperVersionCommand command = new PaperVersionCommand();
        return ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("version").requires(source -> source.getSender().hasPermission("bukkit.command.version"))).then(Commands.argument("plugin", StringArgumentType.word()).suggests(command::suggestPlugins).executes(command::pluginVersion))).executes(command::serverVersion)).build();
    }

    private int pluginVersion(CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.getSource().getSender();
        String pluginName = context.getArgument("plugin", String.class).toLowerCase(Locale.ROOT);
        Plugin plugin = Bukkit.getPluginManager().getPlugin(pluginName);
        if (plugin == null) {
            plugin = Arrays.stream(Bukkit.getPluginManager().getPlugins()).filter(checkPlugin -> checkPlugin.getName().toLowerCase(Locale.ROOT).contains(pluginName)).findAny().orElse(null);
        }
        if (plugin != null) {
            this.sendPluginInfo(plugin, sender);
        } else {
            sender.sendMessage(NOT_RUNNING);
        }
        return 1;
    }

    private CompletableFuture<Suggestions> suggestPlugins(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        for (Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            String name = plugin.getName();
            if (!StringUtil.startsWithIgnoreCase(name, builder.getRemainingLowerCase())) continue;
            builder.suggest(name);
        }
        return CompletableFuture.completedFuture(builder.build());
    }

    private void sendPluginInfo(Plugin plugin, CommandSender sender) {
        PluginMeta meta = plugin.getPluginMeta();
        TextComponent.Builder builder = (TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append((Component)Component.text(meta.getName()))).append((Component)Component.text(" version "))).append(((TextComponent)Component.text(meta.getVersion(), (TextColor)NamedTextColor.GREEN).hoverEvent((HoverEventSource)Component.translatable("chat.copy.click"))).clickEvent(ClickEvent.copyToClipboard(meta.getVersion())));
        if (meta.getDescription() != null) {
            ((TextComponent.Builder)builder.appendNewline()).append((Component)Component.text(meta.getDescription()));
        }
        if (meta.getWebsite() != null) {
            Component websiteComponent = Component.text(meta.getWebsite(), (TextColor)NamedTextColor.GREEN).clickEvent(ClickEvent.openUrl(meta.getWebsite()));
            ((TextComponent.Builder)builder.appendNewline()).append(Component.text("Website: ").append(websiteComponent));
        }
        if (!meta.getAuthors().isEmpty()) {
            String prefix = meta.getAuthors().size() == 1 ? "Author: " : "Authors: ";
            ((TextComponent.Builder)builder.appendNewline()).append(Component.text(prefix).append(PaperVersionCommand.formatNameList(meta.getAuthors())));
        }
        if (!meta.getContributors().isEmpty()) {
            ((TextComponent.Builder)builder.appendNewline()).append(Component.text("Contributors: ").append(PaperVersionCommand.formatNameList(meta.getContributors())));
        }
        sender.sendMessage((Component)builder.build());
    }

    private static Component formatNameList(List<String> names) {
        return Component.join(PLAYER_JOIN_CONFIGURATION, names.stream().map(Component::text).toList()).color(NamedTextColor.GREEN);
    }

    private int serverVersion(CommandContext<CommandSourceStack> context) {
        this.sendVersion(context.getSource().getSender());
        return 1;
    }

    private void sendVersion(CommandSender sender) {
        CompletableFuture<ComputedVersion> version = this.getVersionOrFetch();
        if (!version.isDone()) {
            sender.sendMessage(FETCHING);
        }
        version.whenComplete((computedVersion, throwable) -> {
            if (computedVersion != null) {
                sender.sendMessage(computedVersion.message);
            } else if (throwable != null) {
                sender.sendMessage(FAILED_TO_FETCH);
                MinecraftServer.LOGGER.warn("Could not fetch version information!", (Throwable)throwable);
            }
        });
    }

    private CompletableFuture<ComputedVersion> getVersionOrFetch() {
        if (!this.computedVersion.isDone()) {
            return this.computedVersion;
        }
        if (this.computedVersion.isCompletedExceptionally() || System.currentTimeMillis() - this.computedVersion.resultNow().computedTime() > this.versionFetcher.getCacheTime()) {
            this.computedVersion = this.fetchVersionMessage();
        }
        return this.computedVersion;
    }

    private CompletableFuture<ComputedVersion> fetchVersionMessage() {
        return CompletableFuture.supplyAsync(() -> {
            TextComponent message = Component.textOfChildren(Component.text(Bukkit.getVersionMessage(), (TextColor)NamedTextColor.WHITE), Component.newline(), this.versionFetcher.getVersionMessage());
            return new ComputedVersion(message.hoverEvent((HoverEventSource)Component.translatable("chat.copy.click", (TextColor)NamedTextColor.WHITE)).clickEvent(ClickEvent.copyToClipboard(PlainTextComponentSerializer.plainText().serialize(message))), System.currentTimeMillis());
        });
    }

    record ComputedVersion(Component message, long computedTime) {
        private static transient /* synthetic */ String YwlMtzxFXG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

