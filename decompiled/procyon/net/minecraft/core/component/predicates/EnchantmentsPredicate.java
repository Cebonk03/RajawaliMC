// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import java.util.Iterator;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.advancements.criterion.EnchantmentPredicate;
import java.util.List;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.advancements.criterion.SingleComponentItemPredicate;

public abstract class EnchantmentsPredicate implements SingleComponentItemPredicate<ItemEnchantments>
{
    private final List<EnchantmentPredicate> enchantments;
    
    protected EnchantmentsPredicate(final List<EnchantmentPredicate> enchantments) {
        this.enchantments = enchantments;
    }
    
    public static <T extends EnchantmentsPredicate> Codec<T> codec(final Function<List<EnchantmentPredicate>, T> factory) {
        return EnchantmentPredicate.CODEC.listOf().xmap((Function<? super List<EnchantmentPredicate>, ? extends T>)factory, (Function<? super T, ? extends List<EnchantmentPredicate>>)EnchantmentsPredicate::enchantments);
    }
    
    protected List<EnchantmentPredicate> enchantments() {
        return this.enchantments;
    }
    
    @Override
    public boolean matches(final ItemEnchantments value) {
        for (final EnchantmentPredicate enchantmentPredicate : this.enchantments) {
            if (!enchantmentPredicate.containedIn(value)) {
                return false;
            }
        }
        return true;
    }
    
    public static Enchantments enchantments(final List<EnchantmentPredicate> enchantments) {
        return new Enchantments(enchantments);
    }
    
    public static StoredEnchantments storedEnchantments(final List<EnchantmentPredicate> storeEnchantments) {
        return new StoredEnchantments(storeEnchantments);
    }
    
    public static class Enchantments extends EnchantmentsPredicate
    {
        public static final Codec<Enchantments> CODEC;
        
        protected Enchantments(final List<EnchantmentPredicate> enchantments) {
            super(enchantments);
        }
        
        @Override
        public DataComponentType<ItemEnchantments> componentType() {
            return DataComponents.ENCHANTMENTS;
        }
        
        static {
            CODEC = EnchantmentsPredicate.codec(Enchantments::new);
        }
    }
    
    public static class StoredEnchantments extends EnchantmentsPredicate
    {
        public static final Codec<StoredEnchantments> CODEC;
        
        protected StoredEnchantments(final List<EnchantmentPredicate> enchantments) {
            super(enchantments);
        }
        
        @Override
        public DataComponentType<ItemEnchantments> componentType() {
            return DataComponents.STORED_ENCHANTMENTS;
        }
        
        static {
            CODEC = EnchantmentsPredicate.codec(StoredEnchantments::new);
        }
    }
}
