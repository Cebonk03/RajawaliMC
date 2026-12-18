// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.potion;

import org.bukkit.potion.PotionEffectType;
import com.google.common.base.Suppliers;
import java.util.function.Function;
import io.papermc.paper.registry.RegistryKey;
import java.util.Locale;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import com.google.common.base.Preconditions;
import net.minecraft.core.Holder;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.alchemy.Potion;
import org.bukkit.NamespacedKey;
import org.bukkit.potion.PotionType;

public class CraftPotionType implements PotionType.InternalPotionData
{
    private final NamespacedKey key;
    private final Potion potion;
    private final Supplier<List<PotionEffect>> potionEffects;
    private final Supplier<Boolean> upgradeable;
    private final Supplier<Boolean> extendable;
    private final Supplier<Integer> maxLevel;
    
    public static PotionType minecraftHolderToBukkit(final Holder<Potion> minecraft) {
        return minecraftToBukkit(minecraft.value());
    }
    
    public static PotionType minecraftToBukkit(final Potion minecraft) {
        Preconditions.checkArgument(minecraft != null);
        final Registry<Potion> registry = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<Potion>>)Registries.POTION);
        final PotionType bukkit = org.bukkit.Registry.POTION.get(CraftNamespacedKey.fromMinecraft(registry.getResourceKey(minecraft).orElseThrow().identifier()));
        Preconditions.checkArgument(bukkit != null);
        return bukkit;
    }
    
    public static Potion bukkitToMinecraft(final PotionType bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<Potion>>)Registries.POTION).getOptional(CraftNamespacedKey.toMinecraft(bukkit.getKey())).orElseThrow();
    }
    
    public static Holder<Potion> bukkitToMinecraftHolder(final PotionType bukkit) {
        Preconditions.checkArgument(bukkit != null);
        final Registry<Potion> registry = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<Potion>>)Registries.POTION);
        final Holder<Potion> wrapAsHolder = registry.wrapAsHolder(bukkitToMinecraft(bukkit));
        if (wrapAsHolder instanceof Holder.Reference) {
            final Holder.Reference<Potion> holder = (Holder.Reference<Potion>)wrapAsHolder;
            return holder;
        }
        throw new IllegalArgumentException("No Reference holder found for " + String.valueOf(bukkit) + ", this can happen if a plugin creates its own sound effect with out properly registering it.");
    }
    
    public static String bukkitToString(final PotionType bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return bukkit.getKey().toString();
    }
    
    public static PotionType stringToBukkit(String string) {
        Preconditions.checkArgument(string != null);
        string = FieldRename.convertPotionTypeName(ApiVersion.CURRENT, string);
        string = string.toLowerCase(Locale.ROOT);
        final NamespacedKey key = NamespacedKey.fromString(string);
        if (key == null) {
            return null;
        }
        return CraftRegistry.get(RegistryKey.POTION, key, ApiVersion.CURRENT);
    }
    
    public CraftPotionType(final NamespacedKey key, final Potion potion) {
        this.key = key;
        this.potion = potion;
        this.potionEffects = (Supplier<List<PotionEffect>>)Suppliers.memoize(() -> potion.getEffects().stream().map((Function<? super Object, ?>)CraftPotionUtil::toBukkit).toList());
        this.upgradeable = Suppliers.memoize(() -> org.bukkit.Registry.POTION.get(new NamespacedKey(key.getNamespace(), "strong_" + key.getKey())) != null);
        this.extendable = Suppliers.memoize(() -> org.bukkit.Registry.POTION.get(new NamespacedKey(key.getNamespace(), "long_" + key.getKey())) != null);
        this.maxLevel = Suppliers.memoize(() -> this.isUpgradeable() ? 2 : 1);
    }
    
    @Override
    public PotionEffectType getEffectType() {
        return this.getPotionEffects().isEmpty() ? null : this.getPotionEffects().get(0).getType();
    }
    
    @Override
    public List<PotionEffect> getPotionEffects() {
        return this.potionEffects.get();
    }
    
    @Override
    public boolean isInstant() {
        return this.potion.hasInstantEffects();
    }
    
    @Override
    public boolean isUpgradeable() {
        return this.upgradeable.get();
    }
    
    @Override
    public boolean isExtendable() {
        return this.extendable.get();
    }
    
    @Override
    public int getMaxLevel() {
        return this.maxLevel.get();
    }
}
