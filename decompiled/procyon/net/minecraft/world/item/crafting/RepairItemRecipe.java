// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import com.mojang.datafixers.util.Pair;

public class RepairItemRecipe extends CustomRecipe
{
    public RepairItemRecipe(final CraftingBookCategory category) {
        super(category);
    }
    
    private static Pair<ItemStack, ItemStack> getItemsToCombine(final CraftingInput input) {
        if (input.ingredientCount() != 2) {
            return null;
        }
        ItemStack itemStack = null;
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty()) {
                if (itemStack != null) {
                    return canCombine(itemStack, item) ? Pair.of(itemStack, item) : null;
                }
                itemStack = item;
            }
        }
        return null;
    }
    
    private static boolean canCombine(final ItemStack stack1, final ItemStack stack2) {
        return stack2.is(stack1.getItem()) && stack1.getCount() == 1 && stack2.getCount() == 1 && stack1.has(DataComponents.MAX_DAMAGE) && stack2.has(DataComponents.MAX_DAMAGE) && stack1.has(DataComponents.DAMAGE) && stack2.has(DataComponents.DAMAGE);
    }
    
    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        return getItemsToCombine(input) != null;
    }
    
    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        final Pair<ItemStack, ItemStack> itemsToCombine = getItemsToCombine(input);
        if (itemsToCombine == null) {
            return ItemStack.EMPTY;
        }
        final ItemStack itemStack = itemsToCombine.getFirst();
        final ItemStack itemStack2 = itemsToCombine.getSecond();
        final int max = Math.max(itemStack.getMaxDamage(), itemStack2.getMaxDamage());
        final int i = itemStack.getMaxDamage() - itemStack.getDamageValue();
        final int i2 = itemStack2.getMaxDamage() - itemStack2.getDamageValue();
        final int i3 = i + i2 + max * 5 / 100;
        final ItemStack itemStack3 = new ItemStack(itemStack.getItem());
        itemStack3.set(DataComponents.MAX_DAMAGE, max);
        itemStack3.setDamageValue(Math.max(max - i3, 0));
        final ItemEnchantments enchantmentsForCrafting = EnchantmentHelper.getEnchantmentsForCrafting(itemStack);
        final ItemEnchantments enchantmentsForCrafting2 = EnchantmentHelper.getEnchantmentsForCrafting(itemStack2);
        EnchantmentHelper.updateEnchantments(itemStack3, enchantments -> registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).listElements().filter(enchantment -> enchantment.is(EnchantmentTags.CURSE)).forEach(enchantment -> {
            final int max2 = Math.max(enchantmentsForCrafting.getLevel(enchantment), enchantmentsForCrafting1.getLevel(enchantment));
            if (max2 > 0) {
                enchantments.upgrade(enchantment, max2);
            }
        }));
        return itemStack3;
    }
    
    @Override
    public RecipeSerializer<RepairItemRecipe> getSerializer() {
        return RecipeSerializer.REPAIR_ITEM;
    }
}
