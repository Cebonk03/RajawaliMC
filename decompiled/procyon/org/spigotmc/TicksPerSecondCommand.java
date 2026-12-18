// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc;

import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import net.kyori.adventure.text.Component;
import java.text.DecimalFormat;
import org.bukkit.command.Command;

public class TicksPerSecondCommand extends Command
{
    private boolean hasShownMemoryWarning;
    private static final ThreadLocal<DecimalFormat> ONE_DECIMAL_PLACES;
    private static final Component WARN_MSG;
    
    public TicksPerSecondCommand(final String name) {
        super(name);
        this.description = "Gets the current ticks per second for the server";
        this.usageMessage = "/tps";
        this.setPermission("bukkit.command.tps");
    }
    
    @Override
    public boolean execute(final CommandSender sender, final String currentAlias, final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        final double[] tps = Bukkit.getTPS();
        final Component[] tpsAvg = new Component[tps.length];
        for (int i = 0; i < tps.length; ++i) {
            tpsAvg[i] = format(tps[i]);
        }
        final TextComponent.Builder builder = Component.text();
        builder.append(Component.text("TPS from last 1m, 5m, 15m: ", NamedTextColor.GOLD));
        builder.append(Component.join(JoinConfiguration.commas(true), (ComponentLike[])tpsAvg));
        sender.sendMessage(builder.asComponent());
        if (args.length > 0 && args[0].equals("mem") && sender.hasPermission("bukkit.command.tpsmemory")) {
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("Current Memory Usage: ", NamedTextColor.GOLD))).append(Component.text((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576L + "/" + Runtime.getRuntime().totalMemory() / 1048576L + " mb (Max: " + Runtime.getRuntime().maxMemory() / 1048576L + " mb)", (TextColor)NamedTextColor.GREEN)));
            if (!this.hasShownMemoryWarning) {
                sender.sendMessage(TicksPerSecondCommand.WARN_MSG);
                this.hasShownMemoryWarning = true;
            }
        }
        return true;
    }
    
    private static Component format(final double tps) {
        final TextColor color = (tps > 18.0) ? NamedTextColor.GREEN : ((tps > 16.0) ? NamedTextColor.YELLOW : NamedTextColor.RED);
        final String amount = TicksPerSecondCommand.ONE_DECIMAL_PLACES.get().format(tps);
        return Component.text(amount, color);
    }
    
    static {
        ONE_DECIMAL_PLACES = ThreadLocal.withInitial(() -> new DecimalFormat("########0.0"));
        WARN_MSG = ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("Warning: ", NamedTextColor.RED))).append(Component.text("Memory usage on modern garbage collectors is not a stable value and it is perfectly normal to see it reach max. Please do not pay it much attention.", NamedTextColor.GOLD))).build();
    }
}
