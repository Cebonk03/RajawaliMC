// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command;

import net.kyori.adventure.text.ComponentBuilder;
import io.leangen.geantyref.TypeToken;
import net.kyori.adventure.text.event.HoverEventSource;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.command.CommandSender;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import java.util.Comparator;
import org.bukkit.plugin.java.JavaPlugin;
import com.mojang.brigadier.context.CommandContext;
import org.bukkit.plugin.Plugin;
import io.papermc.paper.plugin.provider.type.paper.PaperPluginParent;
import org.bukkit.Bukkit;
import io.leangen.geantyref.GenericTypeReflector;
import io.papermc.paper.plugin.provider.ProviderStatus;
import io.papermc.paper.plugin.provider.ProviderStatusHolder;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import io.papermc.paper.plugin.provider.type.spigot.SpigotPluginProvider;
import java.util.Iterator;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.TreeMap;
import com.mojang.brigadier.Command;
import java.util.Objects;
import io.papermc.paper.command.brigadier.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.lang.reflect.Type;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperPluginsCommand
{
    public static final String DESCRIPTION = "Gets a list of plugins running on the server";
    private static final TextColor INFO_COLOR;
    private static final Component SERVER_PLUGIN_INFO;
    private static final Component LEGACY_PLUGIN_INFO;
    private static final Component LEGACY_PLUGIN_STAR;
    private static final Component INFO_ICON_START;
    private static final Component PLUGIN_TICK;
    private static final Component PLUGIN_TICK_EMPTY;
    private static final Component INFO_ICON_SERVER_PLUGIN;
    private static final Type JAVA_PLUGIN_PROVIDER_TYPE;
    
    public static LiteralCommandNode<CommandSourceStack> create() {
        final PaperPluginsCommand command = new PaperPluginsCommand();
        final LiteralArgumentBuilder literalArgumentBuilder = Commands.literal("plugins").requires(source -> source.getSender().hasPermission("bukkit.command.plugins"));
        final PaperPluginsCommand obj = command;
        Objects.requireNonNull(obj);
        return ((LiteralArgumentBuilder)literalArgumentBuilder.executes(obj::execute)).build();
    }
    
    private static <T> List<Component> formatProviders(final TreeMap<String, PluginProvider<T>> plugins) {
        final List<Component> components = new ArrayList<Component>(plugins.size());
        for (final PluginProvider<T> entry : plugins.values()) {
            components.add(formatProvider(entry));
        }
        boolean isFirst = true;
        final List<Component> formattedSubLists = new ArrayList<Component>();
        for (final List<Component> componentSublist : Lists.partition(components, 10)) {
            Component component = Component.space();
            if (isFirst) {
                component = component.append(PaperPluginsCommand.PLUGIN_TICK);
                isFirst = false;
            }
            else {
                component = PaperPluginsCommand.PLUGIN_TICK_EMPTY;
            }
            formattedSubLists.add(component.append(Component.join(JoinConfiguration.commas(true), componentSublist)));
        }
        return formattedSubLists;
    }
    
    private static Component formatProvider(final PluginProvider<?> provider) {
        final TextComponent.Builder builder = Component.text();
        if (provider instanceof final SpigotPluginProvider spigotPluginProvider) {
            if (CraftMagicNumbers.isLegacy(spigotPluginProvider.getMeta())) {
                builder.append(PaperPluginsCommand.LEGACY_PLUGIN_STAR);
            }
        }
        final String name = provider.getMeta().getName();
        final Component pluginName = Component.text(name, fromStatus(provider)).clickEvent(ClickEvent.runCommand("/version " + name));
        builder.append(pluginName);
        return ((ComponentBuilder<Component, B>)builder).build();
    }
    
    private static Component header(final String header, final int color, final int count, final boolean showSize) {
        final TextComponent.Builder componentHeader = ((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color(TextColor.color(color))).append(Component.text(header));
        if (showSize) {
            ((ComponentBuilder<C, TextComponent.Builder>)componentHeader).appendSpace().append(Component.text("(" + count));
        }
        return ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)componentHeader).append(Component.text(":"))).build();
    }
    
    private static Component asPlainComponents(final String strings) {
        final TextComponent.Builder builder = Component.text();
        for (final String string : strings.split("\n")) {
            builder.append(Component.newline());
            builder.append(Component.text(string, NamedTextColor.WHITE));
        }
        return ((ComponentBuilder<Component, B>)builder).build();
    }
    
    private static TextColor fromStatus(final PluginProvider<?> provider) {
        if (provider instanceof final ProviderStatusHolder statusHolder) {
            if (statusHolder.getLastProvidedStatus() != null) {
                final ProviderStatus status = statusHolder.getLastProvidedStatus();
                if (status != ProviderStatus.INITIALIZED || !GenericTypeReflector.isSuperType(PaperPluginsCommand.JAVA_PLUGIN_PROVIDER_TYPE, (Type)provider.getClass())) {
                    return switch (status) {
                        default -> throw new MatchException(null, null);
                        case INITIALIZED -> NamedTextColor.GREEN;
                        case ERRORED -> NamedTextColor.RED;
                    };
                }
                final Plugin plugin = Bukkit.getPluginManager().getPlugin(provider.getMeta().getName());
                if (plugin == null) {
                    return NamedTextColor.RED;
                }
                return plugin.isEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED;
            }
        }
        if (provider instanceof final PaperPluginParent.PaperServerPluginProvider serverPluginProvider) {
            if (serverPluginProvider.shouldSkipCreation()) {
                return NamedTextColor.RED;
            }
        }
        return NamedTextColor.RED;
    }
    
    private int execute(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final TreeMap<String, PluginProvider<JavaPlugin>> paperPlugins = new TreeMap<String, PluginProvider<JavaPlugin>>(String.CASE_INSENSITIVE_ORDER);
        final TreeMap<String, PluginProvider<JavaPlugin>> spigotPlugins = new TreeMap<String, PluginProvider<JavaPlugin>>(String.CASE_INSENSITIVE_ORDER);
        for (final PluginProvider<JavaPlugin> provider : LaunchEntryPointHandler.INSTANCE.get(Entrypoint.PLUGIN).getRegisteredProviders()) {
            final PluginMeta configuration = provider.getMeta();
            if (provider instanceof SpigotPluginProvider) {
                spigotPlugins.put(configuration.getDisplayName(), provider);
            }
            else {
                if (!(provider instanceof PaperPluginParent.PaperServerPluginProvider)) {
                    continue;
                }
                paperPlugins.put(configuration.getDisplayName(), provider);
            }
        }
        final int sizePaperPlugins = paperPlugins.size();
        final int sizeSpigotPlugins = spigotPlugins.size();
        final int sizePlugins = sizePaperPlugins + sizeSpigotPlugins;
        final boolean hasAllPluginTypes = sizePaperPlugins > 0 && sizeSpigotPlugins > 0;
        final Component infoMessage = ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(PaperPluginsCommand.INFO_ICON_SERVER_PLUGIN)).append(Component.text("Server Plugins (%s):".formatted(sizePlugins), NamedTextColor.WHITE))).build();
        sender.sendMessage(infoMessage);
        if (!paperPlugins.isEmpty()) {
            sender.sendMessage(header("Paper Plugins", 166097, sizePaperPlugins, hasAllPluginTypes));
        }
        for (final Component component : formatProviders(paperPlugins)) {
            sender.sendMessage(component);
        }
        if (!spigotPlugins.isEmpty()) {
            sender.sendMessage(header("Bukkit Plugins", 15565062, sizeSpigotPlugins, hasAllPluginTypes));
        }
        for (final Component component : formatProviders(spigotPlugins)) {
            sender.sendMessage(component);
        }
        return 1;
    }
    
    static {
        INFO_COLOR = TextColor.color(52, 159, 218);
        SERVER_PLUGIN_INFO = Component.text("\u2139 What is a server plugin?", PaperPluginsCommand.INFO_COLOR).append(asPlainComponents("""
                                                                                                                                        Server plugins can add new behavior to your server!
                                                                                                                                        You can find new plugins on Paper's plugin repository, Hangar.
                                                                                                                                        
                                                                                                                                        https://hangar.papermc.io/
                                                                                                                                        """));
        LEGACY_PLUGIN_INFO = Component.text("\u2139 What is a legacy plugin?", PaperPluginsCommand.INFO_COLOR).append(asPlainComponents("""
                                                                                                                                        A legacy plugin is a plugin that was made on
                                                                                                                                        very old unsupported versions of the game.
                                                                                                                                        
                                                                                                                                        It is encouraged that you replace this plugin,
                                                                                                                                        as they might not work in the future and may cause
                                                                                                                                        performance issues.
                                                                                                                                        """));
        LEGACY_PLUGIN_STAR = Component.text('*', TextColor.color(255, 212, 42)).hoverEvent((HoverEventSource<?>)PaperPluginsCommand.LEGACY_PLUGIN_INFO);
        INFO_ICON_START = Component.text("\u2139 ", PaperPluginsCommand.INFO_COLOR);
        PLUGIN_TICK = Component.text("- ", NamedTextColor.DARK_GRAY);
        PLUGIN_TICK_EMPTY = Component.text(" ");
        INFO_ICON_SERVER_PLUGIN = PaperPluginsCommand.INFO_ICON_START.hoverEvent((HoverEventSource<?>)PaperPluginsCommand.SERVER_PLUGIN_INFO).clickEvent(ClickEvent.openUrl("https://docs.papermc.io/paper/adding-plugins"));
        JAVA_PLUGIN_PROVIDER_TYPE = new TypeToken<PluginProvider<JavaPlugin>>() {}.getType();
    }
}
