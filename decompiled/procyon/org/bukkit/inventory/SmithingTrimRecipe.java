// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.trim.TrimPattern;

public class SmithingTrimRecipe extends SmithingRecipe implements ComplexRecipe
{
    private final RecipeChoice template;
    private final TrimPattern pattern;
    
    public SmithingTrimRecipe(@NotNull final NamespacedKey key, @NotNull final RecipeChoice template, @NotNull final RecipeChoice base, @NotNull final RecipeChoice addition, @NotNull final TrimPattern pattern) {
        super(key, new ItemStack(Material.AIR), base, addition);
        this.template = ((template == null) ? RecipeChoice.empty() : template.validate(true).clone());
        this.pattern = pattern;
    }
    
    public SmithingTrimRecipe(@NotNull final NamespacedKey key, @NotNull final RecipeChoice template, @NotNull final RecipeChoice base, @NotNull final RecipeChoice addition, @NotNull final TrimPattern pattern, final boolean copyDataComponents) {
        super(key, new ItemStack(Material.AIR), base, addition, copyDataComponents);
        this.template = ((template == null) ? RecipeChoice.empty() : template.validate(true).clone());
        this.pattern = pattern;
    }
    
    @Deprecated(since = "1.21.5", forRemoval = true)
    public SmithingTrimRecipe(@NotNull final NamespacedKey key, @NotNull final RecipeChoice template, @NotNull final RecipeChoice base, @NotNull final RecipeChoice addition) {
        this(key, template, base, addition, patternFromTemplate(template));
    }
    
    @Deprecated(since = "1.21.5", forRemoval = true)
    public SmithingTrimRecipe(@NotNull final NamespacedKey key, @NotNull final RecipeChoice template, @NotNull final RecipeChoice base, @NotNull final RecipeChoice addition, final boolean copyDataComponents) {
        this(key, template, base, addition, patternFromTemplate(template), copyDataComponents);
    }
    
    @NotNull
    public RecipeChoice getTemplate() {
        return (this.template != null) ? this.template.clone() : null;
    }
    
    @NotNull
    public TrimPattern getTrimPattern() {
        return this.pattern;
    }
    
    private static TrimPattern patternFromTemplate(@NotNull final RecipeChoice template) {
        if (template instanceof final RecipeChoice.ExactChoice exactChoice) {
            return patternFromMaterial(exactChoice.getItemStack().getType());
        }
        if (template instanceof final RecipeChoice.MaterialChoice materialChoice) {
            return patternFromMaterial(materialChoice.getItemStack().getType());
        }
        return TrimPattern.BOLT;
    }
    
    private static TrimPattern patternFromMaterial(@NotNull final Material material) {
        return switch (material) {
            case BOLT_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.BOLT;
            case COAST_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.COAST;
            case DUNE_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.DUNE;
            case EYE_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.EYE;
            case FLOW_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.FLOW;
            case HOST_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.HOST;
            case RAISER_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.RAISER;
            case RIB_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.RIB;
            case SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.SENTRY;
            case SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.SHAPER;
            case SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.SILENCE;
            case SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.SNOUT;
            case SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.SPIRE;
            case TIDE_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.TIDE;
            case VEX_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.VEX;
            case WARD_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.WARD;
            case WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.WAYFINDER;
            case WILD_ARMOR_TRIM_SMITHING_TEMPLATE -> TrimPattern.WILD;
            default -> TrimPattern.BOLT;
        };
    }
}
