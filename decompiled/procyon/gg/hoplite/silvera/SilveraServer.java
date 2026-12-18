// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera;

import org.bukkit.enchantments.EnchantmentOffer;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;
import gg.hoplite.silvera.localization.PlayerLocale;
import gg.hoplite.silvera.localization.options.LocaleFormatOptions;
import org.bukkit.command.CommandSender;
import java.util.function.BiFunction;

public interface SilveraServer
{
    void registerPlayerLocaleFunction(final BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> p0);
    
    BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> getPlayerLocaleFunction();
    
    @NotNull
    List<EnchantmentOffer> getPredictedEnchantments(@Nullable final Player p0, @NotNull final ItemStack p1, final int p2);
}
