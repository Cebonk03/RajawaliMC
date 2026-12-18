// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.command.modules;

import me.lucko.spark.paper.common.command.Arguments;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.tabcomplete.TabCompleter;
import me.lucko.spark.paper.common.command.Command;
import java.util.function.Consumer;
import java.util.List;
import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.TextComponent;
import java.util.ArrayList;
import java.util.Collection;
import me.lucko.spark.paper.common.command.CommandResponseHandler;
import net.kyori.adventure.text.Component;
import me.lucko.spark.paper.common.activitylog.Activity;
import me.lucko.spark.paper.lib.adventure.pagination.Pagination;
import me.lucko.spark.paper.common.command.CommandModule;

public class ActivityLogModule implements CommandModule, Pagination.Renderer.RowRenderer<Activity>
{
    private final Pagination.Builder pagination;
    
    public ActivityLogModule() {
        this.pagination = Pagination.builder().width(45).renderer(new Pagination.Renderer() {
            @Override
            public Component renderEmpty() {
                return CommandResponseHandler.applyPrefix(Component.text("There are no entries present in the log."));
            }
            
            @Override
            public Component renderUnknownPage(final int page, final int pages) {
                return CommandResponseHandler.applyPrefix(Component.text("Unknown page selected. " + pages + " total pages."));
            }
        }).resultsPerPage(4);
    }
    
    @Override
    public Collection<Component> renderRow(final Activity activity, final int index) {
        final List<Component> reply = new ArrayList<Component>(5);
        reply.add(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text(">", NamedTextColor.DARK_GRAY, TextDecoration.BOLD))).append(Component.space())).append(Component.text("#" + (index + 1), NamedTextColor.WHITE))).append(Component.text(" - ", NamedTextColor.DARK_GRAY))).append(Component.text(activity.getType(), NamedTextColor.YELLOW))).append(Component.text(" - ", NamedTextColor.DARK_GRAY))).append(Component.text(formatDateDiff(activity.getTime()), NamedTextColor.GRAY))).build());
        reply.add(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("  ")).append(Component.text("Created by: ", NamedTextColor.GRAY))).append(Component.text(activity.getUser().getName(), NamedTextColor.WHITE))).build());
        final TextComponent.Builder valueComponent = ((ComponentBuilder<C, TextComponent.Builder>)Component.text().content(activity.getDataValue())).color((TextColor)NamedTextColor.WHITE);
        if (activity.getDataType().equals("url")) {
            valueComponent.clickEvent(ClickEvent.openUrl(activity.getDataValue()));
        }
        reply.add(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("  ")).append(Component.text(Character.toUpperCase(activity.getDataType().charAt(0)) + activity.getDataType().substring(1) + ": ", NamedTextColor.GRAY))).append(valueComponent)).build());
        reply.add(Component.space());
        return reply;
    }
    
    @Override
    public void registerCommands(final Consumer<Command> consumer) {
        consumer.accept(Command.builder().aliases("activity", "activitylog", "log").argumentUsage("page", "page no").executor((platform, sender, resp, arguments) -> {
            final List<Activity> log = platform.getActivityLog().getLog();
            log.removeIf(Activity::shouldExpire);
            if (log.isEmpty()) {
                resp.replyPrefixed(Component.text("There are no entries present in the log."));
            }
            else {
                final int page = Math.max(1, arguments.intFlag("page"));
                final Pagination<Activity> activityPagination = this.pagination.build(Component.text("Recent spark activity", NamedTextColor.GOLD), (Pagination.Renderer.RowRenderer<Activity>)this, value -> "/" + platform.getPlugin().getCommandName() + " activity --page " + value);
                resp.reply(activityPagination.render(log, page));
            }
        }).tabCompleter((platform, sender, arguments) -> TabCompleter.completeForOpts(arguments, new String[] { "--page" })).build());
    }
    
    private static String formatDateDiff(final long time) {
        long seconds = (System.currentTimeMillis() - time) / 1000L;
        if (seconds <= 0L) {
            return "now";
        }
        long minute = seconds / 60L;
        seconds %= 60L;
        long hour = minute / 60L;
        minute %= 60L;
        final long day = hour / 24L;
        hour %= 24L;
        final StringBuilder sb = new StringBuilder();
        if (day != 0L) {
            sb.append(day).append("d ");
        }
        if (hour != 0L) {
            sb.append(hour).append("h ");
        }
        if (minute != 0L) {
            sb.append(minute).append("m ");
        }
        if (seconds != 0L) {
            sb.append(seconds).append("s");
        }
        return sb.toString().trim() + " ago";
    }
}
