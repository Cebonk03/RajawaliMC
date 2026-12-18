// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import java.util.function.Predicate;
import java.util.function.BiFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.util.Util;
import java.util.Map;
import java.util.Set;
import java.util.Optional;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.Iterator;
import net.minecraft.core.HolderSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import com.universeprojects.config.UniverseConfig;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import java.util.Comparator;
import net.minecraft.world.item.component.TooltipProvider;

public class ItemEnchantments implements TooltipProvider
{
    private static final Comparator<Holder<Enchantment>> ENCHANTMENT_ORDER;
    public static final ItemEnchantments EMPTY;
    private static final Codec<Integer> LEVEL_CODEC;
    public static final Codec<ItemEnchantments> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemEnchantments> STREAM_CODEC;
    final Object2IntAVLTreeMap<Holder<Enchantment>> enchantments;
    
    ItemEnchantments(final Object2IntAVLTreeMap<Holder<Enchantment>> enchantments) {
        this.enchantments = enchantments;
        for (final Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.object2IntEntrySet()) {
            final int intValue = entry.getIntValue();
            if (intValue < 0 || intValue > (UniverseConfig.allowInvalidEnchantLevels ? 32767 : 255)) {
                throw new IllegalArgumentException("Enchantment " + String.valueOf(entry.getKey()) + " has invalid level " + intValue);
            }
        }
    }
    
    public int getLevel(final Holder<Enchantment> enchantment) {
        return this.enchantments.getInt(enchantment);
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        final HolderLookup.Provider provider = context.registries();
        final HolderSet<Enchantment> tagOrEmpty = getTagOrEmpty(provider, Registries.ENCHANTMENT, EnchantmentTags.TOOLTIP_ORDER);
        for (final Holder<Enchantment> holder : tagOrEmpty) {
            final int _int = this.enchantments.getInt(holder);
            if (_int > 0) {
                tooltipAdder.accept(Enchantment.getFullname(holder, _int));
            }
        }
        for (final Object2IntMap.Entry<Holder<Enchantment>> entry : this.enchantments.object2IntEntrySet()) {
            final Holder<Enchantment> holder2 = entry.getKey();
            if (!tagOrEmpty.contains(holder2)) {
                tooltipAdder.accept(Enchantment.getFullname(entry.getKey(), entry.getIntValue()));
            }
        }
    }
    
    private static <T> HolderSet<T> getTagOrEmpty(final HolderLookup.Provider registries, final ResourceKey<Registry<T>> registryKey, final TagKey<T> key) {
        if (registries != null) {
            final Optional<HolderSet.Named<T>> optional = (Optional<HolderSet.Named<T>>)registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)registryKey).get((TagKey<Object>)key);
            if (optional.isPresent()) {
                return optional.get();
            }
        }
        return (HolderSet<T>)HolderSet.direct((Holder<Object>[])new Holder[0]);
    }
    
    public Set<Holder<Enchantment>> keySet() {
        return this.enchantments.keySet();
    }
    
    public Set<Object2IntMap.Entry<Holder<Enchantment>>> entrySet() {
        return this.enchantments.object2IntEntrySet();
    }
    
    public int size() {
        return this.enchantments.size();
    }
    
    public boolean isEmpty() {
        return this.enchantments.isEmpty();
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final ItemEnchantments itemEnchantments) {
                if (this.enchantments.equals(itemEnchantments.enchantments)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.enchantments.hashCode();
    }
    
    @Override
    public String toString() {
        return "ItemEnchantments{enchantments=" + String.valueOf(this.enchantments);
    }
    
    static {
        ENCHANTMENT_ORDER = Comparator.comparing((Function<? super Holder<Enchantment>, ? extends Comparable>)Holder::getRegisteredName);
        EMPTY = new ItemEnchantments(new Object2IntAVLTreeMap<Holder<Enchantment>>(ItemEnchantments.ENCHANTMENT_ORDER));
        LEVEL_CODEC = Codec.intRange(1, UniverseConfig.allowInvalidEnchantLevels ? 32767 : 255);
        CODEC = Codec.unboundedMap(Enchantment.CODEC, ItemEnchantments.LEVEL_CODEC).xmap(map -> {
            new ItemEnchantments(Util.make(new Object2IntAVLTreeMap<Holder<Enchantment>>(ItemEnchantments.ENCHANTMENT_ORDER), m -> m.putAll(map)));
            return;
        }, itemEnchantments -> itemEnchantments.enchantments);
        STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.map(v -> new Object2IntAVLTreeMap((Comparator<? super Object>)ItemEnchantments.ENCHANTMENT_ORDER), (StreamCodec<? super RegistryFriendlyByteBuf, Holder<Enchantment>>)Enchantment.STREAM_CODEC, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT), itemEnchantments -> itemEnchantments.enchantments, ItemEnchantments::new);
    }
    
    public static class Mutable
    {
        private final Object2IntAVLTreeMap<Holder<Enchantment>> enchantments;
        
        public Mutable(final ItemEnchantments enchantments) {
            (this.enchantments = new Object2IntAVLTreeMap<Holder<Enchantment>>(ItemEnchantments.ENCHANTMENT_ORDER)).putAll((Map<?, ? extends Integer>)enchantments.enchantments);
        }
        
        public void set(final Holder<Enchantment> enchantment, final int level) {
            if (level <= 0) {
                this.enchantments.removeInt(enchantment);
            }
            else {
                this.enchantments.put(enchantment, Math.min(level, UniverseConfig.allowInvalidEnchantLevels ? 32767 : 255));
            }
        }
        
        public void upgrade(final Holder<Enchantment> enchantment, final int level) {
            if (level > 0) {
                this.enchantments.merge(enchantment, Math.min(level, UniverseConfig.allowInvalidEnchantLevels ? 32767 : 255), Integer::max);
            }
        }
        
        public void removeIf(final Predicate<Holder<Enchantment>> predicate) {
            this.enchantments.keySet().removeIf(predicate);
        }
        
        public int getLevel(final Holder<Enchantment> enchantment) {
            return this.enchantments.getOrDefault(enchantment, 0);
        }
        
        public Set<Holder<Enchantment>> keySet() {
            return this.enchantments.keySet();
        }
        
        public ItemEnchantments toImmutable() {
            return new ItemEnchantments(this.enchantments);
        }
    }
}
