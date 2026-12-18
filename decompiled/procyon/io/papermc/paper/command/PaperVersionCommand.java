// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command;

import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minecraft.server.MinecraftServer;
import net.kyori.adventure.text.ComponentLike;
import java.util.function.Function;
import java.util.List;
import io.papermc.paper.plugin.configuration.PluginMeta;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.util.StringUtil;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import org.bukkit.command.CommandSender;
import java.util.Arrays;
import org.bukkit.plugin.Plugin;
import org.bukkit.Bukkit;
import java.util.Locale;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import java.util.Objects;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.papermc.paper.command.brigadier.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.mojang.brigadier.tree.LiteralCommandNode;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import java.util.concurrent.CompletableFuture;
import com.destroystokyo.paper.util.VersionFetcher;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperVersionCommand
{
    public static final String DESCRIPTION = "Gets the version of this server including any plugins in use";
    private static final Component NOT_RUNNING;
    private static final JoinConfiguration PLAYER_JOIN_CONFIGURATION;
    private static final Component FAILED_TO_FETCH;
    private static final Component FETCHING;
    private final VersionFetcher versionFetcher;
    private CompletableFuture<ComputedVersion> computedVersion;
    
    public PaperVersionCommand() {
        this.versionFetcher = CraftMagicNumbers.INSTANCE.getVersionFetcher();
        this.computedVersion = CompletableFuture.completedFuture(new ComputedVersion(Component.empty(), -1L));
    }
    
    public static LiteralCommandNode<CommandSourceStack> create() {
        final PaperVersionCommand command = new PaperVersionCommand();
        final LiteralArgumentBuilder literalArgumentBuilder = Commands.literal("version").requires(source -> source.getSender().hasPermission("bukkit.command.version"));
        final RequiredArgumentBuilder<CommandSourceStack, Object> argument = Commands.argument("plugin", (ArgumentType<Object>)StringArgumentType.word());
        final PaperVersionCommand obj = command;
        Objects.requireNonNull(obj);
        final RequiredArgumentBuilder<CommandSourceStack, Object> suggests = argument.suggests(obj::suggestPlugins);
        final PaperVersionCommand obj2 = command;
        Objects.requireNonNull(obj2);
        final ArgumentBuilder argumentBuilder = literalArgumentBuilder.then(suggests.executes(obj2::pluginVersion));
        final PaperVersionCommand obj3 = command;
        Objects.requireNonNull(obj3);
        return ((LiteralArgumentBuilder)argumentBuilder.executes(obj3::serverVersion)).build();
    }
    
    private int pluginVersion(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final String pluginName = context.getArgument("plugin", String.class).toLowerCase(Locale.ROOT);
        Plugin plugin = Bukkit.getPluginManager().getPlugin(pluginName);
        if (plugin == null) {
            plugin = Arrays.stream(Bukkit.getPluginManager().getPlugins()).filter(checkPlugin -> checkPlugin.getName().toLowerCase(Locale.ROOT).contains(pluginName)).findAny().orElse(null);
        }
        if (plugin != null) {
            this.sendPluginInfo(plugin, sender);
        }
        else {
            sender.sendMessage(PaperVersionCommand.NOT_RUNNING);
        }
        return 1;
    }
    
    private CompletableFuture<Suggestions> suggestPlugins(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            final String name = plugin.getName();
            if (StringUtil.startsWithIgnoreCase(name, builder.getRemainingLowerCase())) {
                builder.suggest(name);
            }
        }
        return CompletableFuture.completedFuture(builder.build());
    }
    
    private void sendPluginInfo(final Plugin plugin, final CommandSender sender) {
        final PluginMeta meta = plugin.getPluginMeta();
        final TextComponent.Builder builder = ((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text(meta.getName()))).append(Component.text(" version "))).append(Component.text(meta.getVersion(), NamedTextColor.GREEN).hoverEvent((HoverEventSource<?>)Component.translatable("chat.copy.click")).clickEvent(ClickEvent.copyToClipboard(meta.getVersion())));
        if (meta.getDescription() != null) {
            ((ComponentBuilder<C, TextComponent.Builder>)builder).appendNewline().append(Component.text(meta.getDescription()));
        }
        if (meta.getWebsite() != null) {
            final Component websiteComponent = Component.text(meta.getWebsite(), NamedTextColor.GREEN).clickEvent(ClickEvent.openUrl(meta.getWebsite()));
            ((ComponentBuilder<C, TextComponent.Builder>)builder).appendNewline().append(Component.text("Website: ").append(websiteComponent));
        }
        if (!meta.getAuthors().isEmpty()) {
            final String prefix = (meta.getAuthors().size() == 1) ? "Author: " : "Authors: ";
            ((ComponentBuilder<C, TextComponent.Builder>)builder).appendNewline().append(Component.text(prefix).append(formatNameList(meta.getAuthors())));
        }
        if (!meta.getContributors().isEmpty()) {
            ((ComponentBuilder<C, TextComponent.Builder>)builder).appendNewline().append(Component.text("Contributors: ").append(formatNameList(meta.getContributors())));
        }
        sender.sendMessage(((ComponentBuilder<Component, B>)builder).build());
    }
    
    private static Component formatNameList(final List<String> names) {
        return Component.join(PaperVersionCommand.PLAYER_JOIN_CONFIGURATION, (Iterable<? extends ComponentLike>)names.stream().map((Function<? super Object, ?>)Component::text).toList()).color((TextColor)NamedTextColor.GREEN);
    }
    
    private int serverVersion(final CommandContext<CommandSourceStack> context) {
        this.sendVersion(context.getSource().getSender());
        return 1;
    }
    
    private void sendVersion(final CommandSender sender) {
        final CompletableFuture<ComputedVersion> version = this.getVersionOrFetch();
        if (!version.isDone()) {
            sender.sendMessage(PaperVersionCommand.FETCHING);
        }
        version.whenComplete((computedVersion, throwable) -> {
            if (computedVersion != null) {
                sender.sendMessage(computedVersion.message);
            }
            else if (throwable != null) {
                sender.sendMessage(PaperVersionCommand.FAILED_TO_FETCH);
                MinecraftServer.LOGGER.warn("Could not fetch version information!", throwable);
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
            final Component message = Component.textOfChildren(Component.text(Bukkit.getVersionMessage(), NamedTextColor.WHITE), Component.newline(), this.versionFetcher.getVersionMessage());
            return new ComputedVersion(message.hoverEvent((HoverEventSource<?>)Component.translatable("chat.copy.click", NamedTextColor.WHITE)).clickEvent(ClickEvent.copyToClipboard(PlainTextComponentSerializer.plainText().serialize(message))), System.currentTimeMillis());
        });
    }
    
    static {
        NOT_RUNNING = ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("This server is not running any plugin by that name."))).appendNewline()).append(Component.text("Use /plugins to get a list of plugins.").clickEvent(ClickEvent.suggestCommand("/plugins")))).build();
        PLAYER_JOIN_CONFIGURATION = JoinConfiguration.separators(Component.text(", ", NamedTextColor.WHITE), Component.text(", and ", NamedTextColor.WHITE));
        FAILED_TO_FETCH = Component.text("Could not fetch version information!", NamedTextColor.RED);
        FETCHING = Component.text("Checking version, please wait...", NamedTextColor.WHITE, TextDecoration.ITALIC);
    }
    
    record ComputedVersion(Component message, long computedTime) {}
}
