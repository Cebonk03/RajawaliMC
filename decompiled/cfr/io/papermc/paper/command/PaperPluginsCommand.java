/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.leangen.geantyref.GenericTypeReflector;
import io.leangen.geantyref.TypeToken;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.provider.ProviderStatus;
import io.papermc.paper.plugin.provider.ProviderStatusHolder;
import io.papermc.paper.plugin.provider.type.paper.PaperPluginParent;
import io.papermc.paper.plugin.provider.type.spigot.SpigotPluginProvider;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperPluginsCommand {
    public static final String DESCRIPTION = "Gets a list of plugins running on the server";
    private static final TextColor INFO_COLOR = TextColor.color(52, 159, 218);
    private static final Component SERVER_PLUGIN_INFO = Component.text("\u2139 What is a server plugin?", INFO_COLOR).append(PaperPluginsCommand.asPlainComponents("Server plugins can add new behavior to your server!\nYou can find new plugins on Paper's plugin repository, Hangar.\n\nhttps://hangar.papermc.io/\n"));
    private static final Component LEGACY_PLUGIN_INFO = Component.text("\u2139 What is a legacy plugin?", INFO_COLOR).append(PaperPluginsCommand.asPlainComponents("A legacy plugin is a plugin that was made on\nvery old unsupported versions of the game.\n\nIt is encouraged that you replace this plugin,\nas they might not work in the future and may cause\nperformance issues.\n"));
    private static final Component LEGACY_PLUGIN_STAR = Component.text('*', TextColor.color(255, 212, 42)).hoverEvent((HoverEventSource)LEGACY_PLUGIN_INFO);
    private static final Component INFO_ICON_START = Component.text("\u2139 ", INFO_COLOR);
    private static final Component PLUGIN_TICK = Component.text("- ", (TextColor)NamedTextColor.DARK_GRAY);
    private static final Component PLUGIN_TICK_EMPTY = Component.text(" ");
    private static final Component INFO_ICON_SERVER_PLUGIN = INFO_ICON_START.hoverEvent((HoverEventSource)SERVER_PLUGIN_INFO).clickEvent(ClickEvent.openUrl("https://docs.papermc.io/paper/adding-plugins"));
    private static final Type JAVA_PLUGIN_PROVIDER_TYPE = new TypeToken<PluginProvider<JavaPlugin>>(){
        private static transient /* synthetic */ String ERaqtoglXD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }.getType();
    private static transient /* synthetic */ String dlidKiGffX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static LiteralCommandNode<CommandSourceStack> create() {
        PaperPluginsCommand command = new PaperPluginsCommand();
        return ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("plugins").requires(source -> source.getSender().hasPermission("bukkit.command.plugins"))).executes(command::execute)).build();
    }

    private static <T> List<Component> formatProviders(TreeMap<String, PluginProvider<T>> plugins) {
        ArrayList<Component> components = new ArrayList<Component>(plugins.size());
        for (PluginProvider<T> entry : plugins.values()) {
            components.add(PaperPluginsCommand.formatProvider(entry));
        }
        boolean isFirst = true;
        ArrayList<Component> formattedSubLists = new ArrayList<Component>();
        for (List componentSublist : Lists.partition(components, 10)) {
            Component component = Component.space();
            if (isFirst) {
                component = component.append(PLUGIN_TICK);
                isFirst = false;
            } else {
                component = PLUGIN_TICK_EMPTY;
            }
            formattedSubLists.add(component.append(Component.join(JoinConfiguration.commas(true), componentSublist)));
        }
        return formattedSubLists;
    }

    private static Component formatProvider(PluginProvider<?> provider) {
        SpigotPluginProvider spigotPluginProvider;
        TextComponent.Builder builder = Component.text();
        if (provider instanceof SpigotPluginProvider && CraftMagicNumbers.isLegacy((spigotPluginProvider = (SpigotPluginProvider)provider).getMeta())) {
            builder.append(LEGACY_PLUGIN_STAR);
        }
        String name = provider.getMeta().getName();
        Component pluginName = Component.text(name, PaperPluginsCommand.fromStatus(provider)).clickEvent(ClickEvent.runCommand("/version " + name));
        builder.append(pluginName);
        return builder.build();
    }

    private static Component header(String header, int color, int count, boolean showSize) {
        TextComponent.Builder componentHeader = (TextComponent.Builder)((TextComponent.Builder)Component.text().color(TextColor.color(color))).append((Component)Component.text(header));
        if (showSize) {
            ((TextComponent.Builder)componentHeader.appendSpace()).append((Component)Component.text("(" + count + ")"));
        }
        return ((TextComponent.Builder)componentHeader.append((Component)Component.text(":"))).build();
    }

    private static Component asPlainComponents(String strings) {
        TextComponent.Builder builder = Component.text();
        for (String string : strings.split("\n")) {
            builder.append((Component)Component.newline());
            builder.append((Component)Component.text(string, (TextColor)NamedTextColor.WHITE));
        }
        return builder.build();
    }

    private static TextColor fromStatus(PluginProvider<?> provider) {
        PaperPluginParent.PaperServerPluginProvider serverPluginProvider;
        ProviderStatusHolder statusHolder;
        if (provider instanceof ProviderStatusHolder && (statusHolder = (ProviderStatusHolder)((Object)provider)).getLastProvidedStatus() != null) {
            ProviderStatus status = statusHolder.getLastProvidedStatus();
            if (status == ProviderStatus.INITIALIZED && GenericTypeReflector.isSuperType(JAVA_PLUGIN_PROVIDER_TYPE, provider.getClass())) {
                Plugin plugin = Bukkit.getPluginManager().getPlugin(provider.getMeta().getName());
                if (plugin == null) {
                    return NamedTextColor.RED;
                }
                return plugin.isEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED;
            }
            return switch (status) {
                default -> throw new MatchException(null, null);
                case ProviderStatus.INITIALIZED -> NamedTextColor.GREEN;
                case ProviderStatus.ERRORED -> NamedTextColor.RED;
            };
        }
        if (provider instanceof PaperPluginParent.PaperServerPluginProvider && (serverPluginProvider = (PaperPluginParent.PaperServerPluginProvider)provider).shouldSkipCreation()) {
            return NamedTextColor.RED;
        }
        return NamedTextColor.RED;
    }

    private int execute(CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.getSource().getSender();
        TreeMap paperPlugins = new TreeMap(String.CASE_INSENSITIVE_ORDER);
        TreeMap spigotPlugins = new TreeMap(String.CASE_INSENSITIVE_ORDER);
        for (PluginProvider<JavaPlugin> provider : LaunchEntryPointHandler.INSTANCE.get(Entrypoint.PLUGIN).getRegisteredProviders()) {
            PluginMeta configuration = provider.getMeta();
            if (provider instanceof SpigotPluginProvider) {
                spigotPlugins.put(configuration.getDisplayName(), provider);
                continue;
            }
            if (!(provider instanceof PaperPluginParent.PaperServerPluginProvider)) continue;
            paperPlugins.put(configuration.getDisplayName(), provider);
        }
        int sizePaperPlugins = paperPlugins.size();
        int sizeSpigotPlugins = spigotPlugins.size();
        int sizePlugins = sizePaperPlugins + sizeSpigotPlugins;
        boolean hasAllPluginTypes = sizePaperPlugins > 0 && sizeSpigotPlugins > 0;
        Object infoMessage = ((TextComponent.Builder)((TextComponent.Builder)Component.text().append(INFO_ICON_SERVER_PLUGIN)).append((Component)Component.text("Server Plugins (%s):".formatted(sizePlugins), (TextColor)NamedTextColor.WHITE))).build();
        sender.sendMessage((Component)infoMessage);
        if (!paperPlugins.isEmpty()) {
            sender.sendMessage(PaperPluginsCommand.header("Paper Plugins", 166097, sizePaperPlugins, hasAllPluginTypes));
        }
        for (Component component : PaperPluginsCommand.formatProviders(paperPlugins)) {
            sender.sendMessage(component);
        }
        if (!spigotPlugins.isEmpty()) {
            sender.sendMessage(PaperPluginsCommand.header("Bukkit Plugins", 15565062, sizeSpigotPlugins, hasAllPluginTypes));
        }
        for (Component component : PaperPluginsCommand.formatProviders(spigotPlugins)) {
            sender.sendMessage(component);
        }
        return 1;
    }
}

