// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.HolderSet;
import java.util.Optional;

record EnchantmentPredicate(Optional<HolderSet<Enchantment>> enchantments, MinMaxBounds.Ints level) {
    public static final Codec<EnchantmentPredicate> CODEC;
    
    public EnchantmentPredicate(final Holder<Enchantment> enchantment, final MinMaxBounds.Ints level) {
        this((Optional<HolderSet<Enchantment>>)Optional.of(HolderSet.direct(enchantment)), level);
    }
    
    public EnchantmentPredicate(final HolderSet<Enchantment> enchantments, final MinMaxBounds.Ints level) {
        this(Optional.of(enchantments), level);
    }
    
    public boolean containedIn(final ItemEnchantments enchantments) {
        if (this.enchantments.isPresent()) {
            for (final Holder<Enchantment> holder : this.enchantments.get()) {
                if (this.matchesEnchantment(enchantments, holder)) {
                    return true;
                }
            }
            return false;
        }
        if (this.level != MinMaxBounds.Ints.ANY) {
            for (final Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
                if (this.level.matches(entry.getIntValue())) {
                    return true;
                }
            }
            return false;
        }
        return !enchantments.isEmpty();
    }
    
    private boolean matchesEnchantment(final ItemEnchantments itemEnchantments, final Holder<Enchantment> enchantment) {
        final int level = itemEnchantments.getLevel(enchantment);
        return level != 0 && (this.level == MinMaxBounds.Ints.ANY || this.level.matches(level));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT).optionalFieldOf("enchantments").forGetter(EnchantmentPredicate::enchantments), MinMaxBounds.Ints.CODEC.optionalFieldOf("levels", MinMaxBounds.Ints.ANY).forGetter(EnchantmentPredicate::level)).apply(instance, EnchantmentPredicate::new));
    }
}
