/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite.silvera;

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

public interface SilveraServer {
    public void registerPlayerLocaleFunction(BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> var1);

    public BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> getPlayerLocaleFunction();

    @NotNull
    public List<EnchantmentOffer> getPredictedEnchantments(@Nullable Player var1, @NotNull ItemStack var2, int var3);
}

