/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment;

import com.mojang.serialization.Codec;
import com.universeprojects.config.UniverseConfig;
import it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jspecify.annotations.Nullable;

public class ItemEnchantments
implements TooltipProvider {
    private static final Comparator<Holder<Enchantment>> ENCHANTMENT_ORDER = Comparator.comparing(Holder::getRegisteredName);
    public static final ItemEnchantments EMPTY = new ItemEnchantments(new Object2IntAVLTreeMap<Holder<Enchantment>>(ENCHANTMENT_ORDER));
    private static final Codec<Integer> LEVEL_CODEC = Codec.intRange(1, UniverseConfig.allowInvalidEnchantLevels ? Short.MAX_VALUE : 255);
    public static final Codec<ItemEnchantments> CODEC = Codec.unboundedMap(Enchantment.CODEC, LEVEL_CODEC).xmap(map -> new ItemEnchantments(Util.make(new Object2IntAVLTreeMap<Holder<Enchantment>>(ENCHANTMENT_ORDER), m -> m.putAll(map))), itemEnchantments -> itemEnchantments.enchantments);
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemEnchantments> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.map(v -> new Object2IntAVLTreeMap<Holder<Enchantment>>(ENCHANTMENT_ORDER), Enchantment.STREAM_CODEC, ByteBufCodecs.VAR_INT), itemEnchantments -> itemEnchantments.enchantments, ItemEnchantments::new);
    final Object2IntAVLTreeMap<Holder<Enchantment>> enchantments;
    private static transient /* synthetic */ String wwEHqfczAY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    ItemEnchantments(Object2IntAVLTreeMap<Holder<Enchantment>> enchantments) {
        this.enchantments = enchantments;
        for (Object2IntMap.Entry entry : enchantments.object2IntEntrySet()) {
            int intValue = entry.getIntValue();
            if (intValue >= 0 && intValue <= (UniverseConfig.allowInvalidEnchantLevels ? Short.MAX_VALUE : 255)) continue;
            throw new IllegalArgumentException("Enchantment " + String.valueOf(entry.getKey()) + " has invalid level " + intValue);
        }
    }

    public int getLevel(Holder<Enchantment> enchantment) {
        return this.enchantments.getInt(enchantment);
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag flag, DataComponentGetter componentGetter) {
        HolderLookup.Provider provider = context.registries();
        HolderSet<Enchantment> tagOrEmpty = ItemEnchantments.getTagOrEmpty(provider, Registries.ENCHANTMENT, EnchantmentTags.TOOLTIP_ORDER);
        for (Holder holder : tagOrEmpty) {
            int _int = this.enchantments.getInt(holder);
            if (_int <= 0) continue;
            tooltipAdder.accept(Enchantment.getFullname(holder, _int));
        }
        for (Object2IntMap.Entry entry : this.enchantments.object2IntEntrySet()) {
            Holder holder1 = (Holder)entry.getKey();
            if (tagOrEmpty.contains(holder1)) continue;
            tooltipAdder.accept(Enchantment.getFullname((Holder)entry.getKey(), entry.getIntValue()));
        }
    }

    private static <T> HolderSet<T> getTagOrEmpty( @Nullable HolderLookup.Provider registries, ResourceKey<Registry<T>> registryKey, TagKey<T> key) {
        Optional<HolderSet.Named<T>> optional;
        if (registries != null && (optional = registries.lookupOrThrow(registryKey).get(key)).isPresent()) {
            return optional.get();
        }
        return HolderSet.direct(new Holder[0]);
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

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ItemEnchantments)) return false;
        ItemEnchantments itemEnchantments = (ItemEnchantments)other;
        if (!this.enchantments.equals(itemEnchantments.enchantments)) return false;
        return true;
    }

    public int hashCode() {
        return this.enchantments.hashCode();
    }

    public String toString() {
        return "ItemEnchantments{enchantments=" + String.valueOf(this.enchantments) + "}";
    }

    public static class Mutable {
        private final Object2IntAVLTreeMap<Holder<Enchantment>> enchantments = new Object2IntAVLTreeMap<Holder<Enchantment>>(ENCHANTMENT_ORDER);
        private static transient /* synthetic */ String qNOirPqpMq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Mutable(ItemEnchantments enchantments) {
            this.enchantments.putAll((Map<Holder<Enchantment>, Integer>)enchantments.enchantments);
        }

        public void set(Holder<Enchantment> enchantment, int level) {
            if (level <= 0) {
                this.enchantments.removeInt(enchantment);
            } else {
                this.enchantments.put(enchantment, Math.min(level, UniverseConfig.allowInvalidEnchantLevels ? Short.MAX_VALUE : 255));
            }
        }

        public void upgrade(Holder<Enchantment> enchantment, int level) {
            if (level > 0) {
                this.enchantments.merge(enchantment, Math.min(level, UniverseConfig.allowInvalidEnchantLevels ? Short.MAX_VALUE : 255), Integer::max);
            }
        }

        public void removeIf(Predicate<Holder<Enchantment>> predicate) {
            this.enchantments.keySet().removeIf(predicate);
        }

        public int getLevel(Holder<Enchantment> enchantment) {
            return this.enchantments.getOrDefault((Object)enchantment, 0);
        }

        public Set<Holder<Enchantment>> keySet() {
            return this.enchantments.keySet();
        }

        public ItemEnchantments toImmutable() {
            return new ItemEnchantments(this.enchantments);
        }
    }
}

