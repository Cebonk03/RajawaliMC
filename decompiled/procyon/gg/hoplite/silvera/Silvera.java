// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera;

import org.bukkit.enchantments.EnchantmentOffer;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;
import gg.hoplite.silvera.localization.PlayerLocale;
import gg.hoplite.silvera.localization.options.LocaleFormatOptions;
import org.bukkit.command.CommandSender;
import java.util.function.BiFunction;
import org.jetbrains.annotations.NotNull;

public final class Silvera
{
    private static SilveraServer server;
    
    private Silvera() {
    }
    
    @NotNull
    public static SilveraServer getServer() {
        return Silvera.server;
    }
    
    public static void setServer(@NotNull final SilveraServer server) {
        if (Silvera.server != null) {
            throw new UnsupportedOperationException("Cannot redefine singleton SilveraServer");
        }
        Silvera.server = server;
    }
    
    public static void registerPlayerLocaleFunction(@NotNull final BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> function) {
        Silvera.server.registerPlayerLocaleFunction(function);
    }
    
    public static BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> getPlayerLocaleFunction() {
        return Silvera.server.getPlayerLocaleFunction();
    }
    
    @NotNull
    public static List<EnchantmentOffer> getPredictedEnchantments(@Nullable final Player player, @NotNull final ItemStack item, final int cost) {
        return Silvera.server.getPredictedEnchantments(player, item, cost);
    }
}
