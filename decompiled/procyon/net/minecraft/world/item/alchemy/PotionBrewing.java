// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.alchemy;

import java.util.Collection;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.PotionItem;
import java.util.ArrayList;
import io.papermc.paper.potion.PotionMix;
import net.minecraft.world.item.Items;
import net.minecraft.world.flag.FeatureFlagSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Optional;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import java.util.Iterator;
import net.minecraft.world.item.ItemStack;
import io.papermc.paper.potion.PaperPotionMix;
import org.bukkit.NamespacedKey;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.List;

public class PotionBrewing
{
    public static final int BREWING_TIME_SECONDS = 20;
    public static final PotionBrewing EMPTY;
    private final List<Ingredient> containers;
    private final List<Mix<Potion>> potionMixes;
    private final List<Mix<Item>> containerMixes;
    private final Object2ObjectLinkedOpenHashMap<NamespacedKey, PaperPotionMix> customMixes;
    
    PotionBrewing(final List<Ingredient> containers, final List<Mix<Potion>> potionMixes, final List<Mix<Item>> containerMixes) {
        this.customMixes = new Object2ObjectLinkedOpenHashMap<NamespacedKey, PaperPotionMix>();
        this.containers = containers;
        this.potionMixes = potionMixes;
        this.containerMixes = containerMixes;
    }
    
    public boolean isIngredient(final ItemStack stack) {
        return this.isContainerIngredient(stack) || this.isPotionIngredient(stack) || this.isCustomIngredient(stack);
    }
    
    private boolean isContainer(final ItemStack stack) {
        for (final Ingredient ingredient : this.containers) {
            if (ingredient.test(stack)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isContainerIngredient(final ItemStack stack) {
        for (final Mix<Item> mix : this.containerMixes) {
            if (mix.ingredient.test(stack)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isPotionIngredient(final ItemStack stack) {
        for (final Mix<Potion> mix : this.potionMixes) {
            if (mix.ingredient.test(stack)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isBrewablePotion(final Holder<Potion> potion) {
        for (final Mix<Potion> mix : this.potionMixes) {
            if (mix.to.is(potion)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean hasMix(final ItemStack potion, final ItemStack ingredient) {
        return this.hasCustomMix(potion, ingredient) || (this.isContainer(potion) && (this.hasContainerMix(potion, ingredient) || this.hasPotionMix(potion, ingredient)));
    }
    
    public boolean hasContainerMix(final ItemStack potion, final ItemStack ingredient) {
        for (final Mix<Item> mix : this.containerMixes) {
            if (potion.is(mix.from) && mix.ingredient.test(ingredient)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean hasPotionMix(final ItemStack potion, final ItemStack ingredient) {
        final Optional<Holder<Potion>> optional = potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion();
        if (optional.isEmpty()) {
            return false;
        }
        for (final Mix<Potion> mix : this.potionMixes) {
            if (mix.from.is(optional.get()) && mix.ingredient.test(ingredient)) {
                return true;
            }
        }
        return false;
    }
    
    public ItemStack mix(final ItemStack ingredient, final ItemStack potion) {
        if (potion.isEmpty()) {
            return potion;
        }
        for (final PaperPotionMix mix : this.customMixes.values()) {
            if (mix.input().test(potion) && mix.ingredient().test(ingredient)) {
                return mix.result().copy();
            }
        }
        final Optional<Holder<Potion>> optional = potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion();
        if (optional.isEmpty()) {
            return potion;
        }
        for (final Mix<Item> mix2 : this.containerMixes) {
            if (potion.is(mix2.from) && mix2.ingredient.test(ingredient)) {
                return PotionContents.createItemStack(mix2.to.value(), optional.get());
            }
        }
        for (final Mix<Potion> mixx : this.potionMixes) {
            if (mixx.from.is(optional.get()) && mixx.ingredient.test(ingredient)) {
                return PotionContents.createItemStack(potion.getItem(), mixx.to);
            }
        }
        return potion;
    }
    
    public static PotionBrewing bootstrap(final FeatureFlagSet enabledFeatures) {
        final Builder builder = new Builder(enabledFeatures);
        addVanillaMixes(builder);
        return builder.build();
    }
    
    public static void addVanillaMixes(final Builder builder) {
        builder.addContainer(Items.POTION);
        builder.addContainer(Items.SPLASH_POTION);
        builder.addContainer(Items.LINGERING_POTION);
        builder.addContainerRecipe(Items.POTION, Items.GUNPOWDER, Items.SPLASH_POTION);
        builder.addContainerRecipe(Items.SPLASH_POTION, Items.DRAGON_BREATH, Items.LINGERING_POTION);
        builder.addMix(Potions.WATER, Items.GLOWSTONE_DUST, Potions.THICK);
        builder.addMix(Potions.WATER, Items.REDSTONE, Potions.MUNDANE);
        builder.addMix(Potions.WATER, Items.NETHER_WART, Potions.AWKWARD);
        builder.addStartMix(Items.BREEZE_ROD, Potions.WIND_CHARGED);
        builder.addStartMix(Items.SLIME_BLOCK, Potions.OOZING);
        builder.addStartMix(Items.STONE, Potions.INFESTED);
        builder.addStartMix(Items.COBWEB, Potions.WEAVING);
        builder.addMix(Potions.AWKWARD, Items.GOLDEN_CARROT, Potions.NIGHT_VISION);
        builder.addMix(Potions.NIGHT_VISION, Items.REDSTONE, Potions.LONG_NIGHT_VISION);
        builder.addMix(Potions.NIGHT_VISION, Items.FERMENTED_SPIDER_EYE, Potions.INVISIBILITY);
        builder.addMix(Potions.LONG_NIGHT_VISION, Items.FERMENTED_SPIDER_EYE, Potions.LONG_INVISIBILITY);
        builder.addMix(Potions.INVISIBILITY, Items.REDSTONE, Potions.LONG_INVISIBILITY);
        builder.addStartMix(Items.MAGMA_CREAM, Potions.FIRE_RESISTANCE);
        builder.addMix(Potions.FIRE_RESISTANCE, Items.REDSTONE, Potions.LONG_FIRE_RESISTANCE);
        builder.addStartMix(Items.RABBIT_FOOT, Potions.LEAPING);
        builder.addMix(Potions.LEAPING, Items.REDSTONE, Potions.LONG_LEAPING);
        builder.addMix(Potions.LEAPING, Items.GLOWSTONE_DUST, Potions.STRONG_LEAPING);
        builder.addMix(Potions.LEAPING, Items.FERMENTED_SPIDER_EYE, Potions.SLOWNESS);
        builder.addMix(Potions.LONG_LEAPING, Items.FERMENTED_SPIDER_EYE, Potions.LONG_SLOWNESS);
        builder.addMix(Potions.SLOWNESS, Items.REDSTONE, Potions.LONG_SLOWNESS);
        builder.addMix(Potions.SLOWNESS, Items.GLOWSTONE_DUST, Potions.STRONG_SLOWNESS);
        builder.addMix(Potions.AWKWARD, Items.TURTLE_HELMET, Potions.TURTLE_MASTER);
        builder.addMix(Potions.TURTLE_MASTER, Items.REDSTONE, Potions.LONG_TURTLE_MASTER);
        builder.addMix(Potions.TURTLE_MASTER, Items.GLOWSTONE_DUST, Potions.STRONG_TURTLE_MASTER);
        builder.addMix(Potions.SWIFTNESS, Items.FERMENTED_SPIDER_EYE, Potions.SLOWNESS);
        builder.addMix(Potions.LONG_SWIFTNESS, Items.FERMENTED_SPIDER_EYE, Potions.LONG_SLOWNESS);
        builder.addStartMix(Items.SUGAR, Potions.SWIFTNESS);
        builder.addMix(Potions.SWIFTNESS, Items.REDSTONE, Potions.LONG_SWIFTNESS);
        builder.addMix(Potions.SWIFTNESS, Items.GLOWSTONE_DUST, Potions.STRONG_SWIFTNESS);
        builder.addMix(Potions.AWKWARD, Items.PUFFERFISH, Potions.WATER_BREATHING);
        builder.addMix(Potions.WATER_BREATHING, Items.REDSTONE, Potions.LONG_WATER_BREATHING);
        builder.addStartMix(Items.GLISTERING_MELON_SLICE, Potions.HEALING);
        builder.addMix(Potions.HEALING, Items.GLOWSTONE_DUST, Potions.STRONG_HEALING);
        builder.addMix(Potions.HEALING, Items.FERMENTED_SPIDER_EYE, Potions.HARMING);
        builder.addMix(Potions.STRONG_HEALING, Items.FERMENTED_SPIDER_EYE, Potions.STRONG_HARMING);
        builder.addMix(Potions.HARMING, Items.GLOWSTONE_DUST, Potions.STRONG_HARMING);
        builder.addMix(Potions.POISON, Items.FERMENTED_SPIDER_EYE, Potions.HARMING);
        builder.addMix(Potions.LONG_POISON, Items.FERMENTED_SPIDER_EYE, Potions.HARMING);
        builder.addMix(Potions.STRONG_POISON, Items.FERMENTED_SPIDER_EYE, Potions.STRONG_HARMING);
        builder.addStartMix(Items.SPIDER_EYE, Potions.POISON);
        builder.addMix(Potions.POISON, Items.REDSTONE, Potions.LONG_POISON);
        builder.addMix(Potions.POISON, Items.GLOWSTONE_DUST, Potions.STRONG_POISON);
        builder.addStartMix(Items.GHAST_TEAR, Potions.REGENERATION);
        builder.addMix(Potions.REGENERATION, Items.REDSTONE, Potions.LONG_REGENERATION);
        builder.addMix(Potions.REGENERATION, Items.GLOWSTONE_DUST, Potions.STRONG_REGENERATION);
        builder.addStartMix(Items.BLAZE_POWDER, Potions.STRENGTH);
        builder.addMix(Potions.STRENGTH, Items.REDSTONE, Potions.LONG_STRENGTH);
        builder.addMix(Potions.STRENGTH, Items.GLOWSTONE_DUST, Potions.STRONG_STRENGTH);
        builder.addMix(Potions.WATER, Items.FERMENTED_SPIDER_EYE, Potions.WEAKNESS);
        builder.addMix(Potions.WEAKNESS, Items.REDSTONE, Potions.LONG_WEAKNESS);
        builder.addMix(Potions.AWKWARD, Items.PHANTOM_MEMBRANE, Potions.SLOW_FALLING);
        builder.addMix(Potions.SLOW_FALLING, Items.REDSTONE, Potions.LONG_SLOW_FALLING);
    }
    
    public boolean isCustomIngredient(final ItemStack stack) {
        for (final PaperPotionMix mix : this.customMixes.values()) {
            if (mix.ingredient().test(stack)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isCustomInput(final ItemStack stack) {
        for (final PaperPotionMix mix : this.customMixes.values()) {
            if (mix.input().test(stack)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean hasCustomMix(final ItemStack input, final ItemStack ingredient) {
        for (final PaperPotionMix mix : this.customMixes.values()) {
            if (mix.input().test(input) && mix.ingredient().test(ingredient)) {
                return true;
            }
        }
        return false;
    }
    
    public void addPotionMix(final PotionMix mix) {
        if (this.customMixes.containsKey(mix.getKey())) {
            throw new IllegalArgumentException("Duplicate recipe ignored with ID " + String.valueOf(mix.getKey()));
        }
        this.customMixes.putAndMoveToFirst(mix.getKey(), new PaperPotionMix(mix));
    }
    
    public boolean removePotionMix(final NamespacedKey key) {
        return this.customMixes.remove(key) != null;
    }
    
    public PotionBrewing reload(final FeatureFlagSet flags) {
        return bootstrap(flags);
    }
    
    static {
        EMPTY = new PotionBrewing(List.of(), List.of(), List.of());
    }
    
    public static class Builder
    {
        private final List<Ingredient> containers;
        private final List<Mix<Potion>> potionMixes;
        private final List<Mix<Item>> containerMixes;
        private final FeatureFlagSet enabledFeatures;
        
        public Builder(final FeatureFlagSet enabledFeatures) {
            this.containers = new ArrayList<Ingredient>();
            this.potionMixes = new ArrayList<Mix<Potion>>();
            this.containerMixes = new ArrayList<Mix<Item>>();
            this.enabledFeatures = enabledFeatures;
        }
        
        private static void expectPotion(final Item item) {
            if (!(item instanceof PotionItem)) {
                throw new IllegalArgumentException("Expected a potion, got: " + String.valueOf(BuiltInRegistries.ITEM.getKey(item)));
            }
        }
        
        public void addContainerRecipe(final Item input, final Item ingredient, final Item result) {
            if (input.isEnabled(this.enabledFeatures) && ingredient.isEnabled(this.enabledFeatures) && result.isEnabled(this.enabledFeatures)) {
                expectPotion(input);
                expectPotion(result);
                this.containerMixes.add(new Mix<Item>(input.builtInRegistryHolder(), Ingredient.of(ingredient), result.builtInRegistryHolder()));
            }
        }
        
        public void addContainer(final Item container) {
            if (container.isEnabled(this.enabledFeatures)) {
                expectPotion(container);
                this.containers.add(Ingredient.of(container));
            }
        }
        
        public void addMix(final Holder<Potion> input, final Item ingredient, final Holder<Potion> result) {
            if (input.value().isEnabled(this.enabledFeatures) && ingredient.isEnabled(this.enabledFeatures) && result.value().isEnabled(this.enabledFeatures)) {
                this.potionMixes.add(new Mix<Potion>(input, Ingredient.of(ingredient), result));
            }
        }
        
        public void addStartMix(final Item ingredient, final Holder<Potion> result) {
            if (result.value().isEnabled(this.enabledFeatures)) {
                this.addMix(Potions.WATER, ingredient, Potions.MUNDANE);
                this.addMix(Potions.AWKWARD, ingredient, result);
            }
        }
        
        public PotionBrewing build() {
            return new PotionBrewing(List.copyOf((Collection<? extends Ingredient>)this.containers), List.copyOf((Collection<? extends Mix<Potion>>)this.potionMixes), List.copyOf((Collection<? extends Mix<Item>>)this.containerMixes));
        }
    }
    
    record Mix<T>(Holder<T> from, Ingredient ingredient, Holder<T> to) {}
}
