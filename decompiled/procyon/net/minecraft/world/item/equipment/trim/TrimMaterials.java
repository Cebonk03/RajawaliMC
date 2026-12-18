// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.equipment.trim;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ProvidesTrimMaterial;
import net.minecraft.core.Holder;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Style;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public class TrimMaterials
{
    public static final ResourceKey<TrimMaterial> QUARTZ;
    public static final ResourceKey<TrimMaterial> IRON;
    public static final ResourceKey<TrimMaterial> NETHERITE;
    public static final ResourceKey<TrimMaterial> REDSTONE;
    public static final ResourceKey<TrimMaterial> COPPER;
    public static final ResourceKey<TrimMaterial> GOLD;
    public static final ResourceKey<TrimMaterial> EMERALD;
    public static final ResourceKey<TrimMaterial> DIAMOND;
    public static final ResourceKey<TrimMaterial> LAPIS;
    public static final ResourceKey<TrimMaterial> AMETHYST;
    public static final ResourceKey<TrimMaterial> RESIN;
    
    public static void bootstrap(final BootstrapContext<TrimMaterial> context) {
        register(context, TrimMaterials.QUARTZ, Style.EMPTY.withColor(14931140), MaterialAssetGroup.QUARTZ);
        register(context, TrimMaterials.IRON, Style.EMPTY.withColor(15527148), MaterialAssetGroup.IRON);
        register(context, TrimMaterials.NETHERITE, Style.EMPTY.withColor(6445145), MaterialAssetGroup.NETHERITE);
        register(context, TrimMaterials.REDSTONE, Style.EMPTY.withColor(9901575), MaterialAssetGroup.REDSTONE);
        register(context, TrimMaterials.COPPER, Style.EMPTY.withColor(11823181), MaterialAssetGroup.COPPER);
        register(context, TrimMaterials.GOLD, Style.EMPTY.withColor(14594349), MaterialAssetGroup.GOLD);
        register(context, TrimMaterials.EMERALD, Style.EMPTY.withColor(1155126), MaterialAssetGroup.EMERALD);
        register(context, TrimMaterials.DIAMOND, Style.EMPTY.withColor(7269586), MaterialAssetGroup.DIAMOND);
        register(context, TrimMaterials.LAPIS, Style.EMPTY.withColor(4288151), MaterialAssetGroup.LAPIS);
        register(context, TrimMaterials.AMETHYST, Style.EMPTY.withColor(10116294), MaterialAssetGroup.AMETHYST);
        register(context, TrimMaterials.RESIN, Style.EMPTY.withColor(16545810), MaterialAssetGroup.RESIN);
    }
    
    public static Optional<Holder<TrimMaterial>> getFromIngredient(final HolderLookup.Provider registries, final ItemStack ingredient) {
        final ProvidesTrimMaterial providesTrimMaterial = ingredient.get((DataComponentType<? extends ProvidesTrimMaterial>)DataComponents.PROVIDES_TRIM_MATERIAL);
        return (providesTrimMaterial != null) ? providesTrimMaterial.unwrap(registries) : Optional.empty();
    }
    
    private static void register(final BootstrapContext<TrimMaterial> context, final ResourceKey<TrimMaterial> key, final Style style, final MaterialAssetGroup assets) {
        final Component component = Component.translatable(Util.makeDescriptionId("trim_material", key.identifier())).withStyle(style);
        context.register(key, new TrimMaterial(assets, component));
    }
    
    private static ResourceKey<TrimMaterial> registryKey(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<TrimMaterial>>)Registries.TRIM_MATERIAL, Identifier.withDefaultNamespace(name));
    }
    
    static {
        QUARTZ = registryKey("quartz");
        IRON = registryKey("iron");
        NETHERITE = registryKey("netherite");
        REDSTONE = registryKey("redstone");
        COPPER = registryKey("copper");
        GOLD = registryKey("gold");
        EMERALD = registryKey("emerald");
        DIAMOND = registryKey("diamond");
        LAPIS = registryKey("lapis");
        AMETHYST = registryKey("amethyst");
        RESIN = registryKey("resin");
    }
}
