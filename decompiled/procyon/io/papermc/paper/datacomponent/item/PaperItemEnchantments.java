// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.function.BiConsumer;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Iterator;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import net.minecraft.core.Holder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.HashMap;
import java.util.Collections;
import org.bukkit.enchantments.Enchantment;
import java.util.Map;
import org.bukkit.craftbukkit.util.Handleable;

record PaperItemEnchantments(net.minecraft.world.item.enchantment.ItemEnchantments impl, Map<Enchantment, Integer> enchantments) implements ItemEnchantments, Handleable<net.minecraft.world.item.enchantment.ItemEnchantments> {
    public PaperItemEnchantments(final net.minecraft.world.item.enchantment.ItemEnchantments itemEnchantments) {
        this(itemEnchantments, convert(itemEnchantments));
    }
    
    private static Map<Enchantment, Integer> convert(final net.minecraft.world.item.enchantment.ItemEnchantments itemEnchantments) {
        if (itemEnchantments.isEmpty()) {
            return Collections.emptyMap();
        }
        final Map<Enchantment, Integer> map = new HashMap<Enchantment, Integer>(itemEnchantments.size());
        for (final Object2IntMap.Entry<Holder<net.minecraft.world.item.enchantment.Enchantment>> entry : itemEnchantments.entrySet()) {
            map.put(CraftEnchantment.minecraftHolderToBukkit(entry.getKey()), entry.getIntValue());
        }
        return Collections.unmodifiableMap((Map<? extends Enchantment, ? extends Integer>)map);
    }
    
    @Override
    public net.minecraft.world.item.enchantment.ItemEnchantments getHandle() {
        return this.impl;
    }
    
    static final class BuilderImpl implements Builder
    {
        private final Map<Enchantment, Integer> enchantments;
        
        BuilderImpl() {
            this.enchantments = new Object2ObjectOpenHashMap<Enchantment, Integer>();
        }
        
        @Override
        public Builder add(final Enchantment enchantment, final int level) {
            Preconditions.checkArgument(level >= 1 && level <= 255, "level must be between %s and %s, was %s", (Object)1, 255, level);
            this.enchantments.put(enchantment, level);
            return this;
        }
        
        @Override
        public Builder addAll(final Map<Enchantment, Integer> enchantments) {
            enchantments.forEach(this::add);
            return this;
        }
        
        @Override
        public ItemEnchantments build() {
            final net.minecraft.world.item.enchantment.ItemEnchantments initialEnchantments = net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY;
            if (this.enchantments.isEmpty()) {
                return new PaperItemEnchantments(initialEnchantments);
            }
            final net.minecraft.world.item.enchantment.ItemEnchantments.Mutable mutable = new net.minecraft.world.item.enchantment.ItemEnchantments.Mutable(initialEnchantments);
            this.enchantments.forEach((enchantment, level) -> mutable.set(CraftEnchantment.bukkitToMinecraftHolder(enchantment), level));
            return new PaperItemEnchantments(mutable.toImmutable());
        }
    }
}
