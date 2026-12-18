/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite.silvera;

import gg.hoplite.silvera.SilveraServer;
import gg.hoplite.silvera.localization.PlayerLocale;
import gg.hoplite.silvera.localization.options.LocaleFormatOptions;
import java.util.List;
import java.util.function.BiFunction;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Silvera {
    private static SilveraServer server;
    private static transient /* synthetic */ String zXLDvzOZhF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Silvera() {
    }

    @NotNull
    public static SilveraServer getServer() {
        return server;
    }

    public static void setServer(@NotNull SilveraServer server) {
        if (Silvera.server != null) {
            throw new UnsupportedOperationException("Cannot redefine singleton SilveraServer");
        }
        Silvera.server = server;
    }

    public static void registerPlayerLocaleFunction(@NotNull BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> function) {
        server.registerPlayerLocaleFunction(function);
    }

    public static BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> getPlayerLocaleFunction() {
        return server.getPlayerLocaleFunction();
    }

    @NotNull
    public static List<EnchantmentOffer> getPredictedEnchantments(@Nullable Player player, @NotNull ItemStack item, int cost) {
        return server.getPredictedEnchantments(player, item, cost);
    }
}

