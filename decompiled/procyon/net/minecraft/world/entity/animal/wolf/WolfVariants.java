// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.wolf;

import net.minecraft.world.level.biome.Biomes;
import net.minecraft.tags.BiomeTags;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.world.entity.variant.BiomeCheck;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import net.minecraft.tags.TagKey;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public class WolfVariants
{
    public static final ResourceKey<WolfVariant> PALE;
    public static final ResourceKey<WolfVariant> SPOTTED;
    public static final ResourceKey<WolfVariant> SNOWY;
    public static final ResourceKey<WolfVariant> BLACK;
    public static final ResourceKey<WolfVariant> ASHEN;
    public static final ResourceKey<WolfVariant> RUSTY;
    public static final ResourceKey<WolfVariant> WOODS;
    public static final ResourceKey<WolfVariant> CHESTNUT;
    public static final ResourceKey<WolfVariant> STRIPED;
    public static final ResourceKey<WolfVariant> DEFAULT;
    
    private static ResourceKey<WolfVariant> createKey(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<WolfVariant>>)Registries.WOLF_VARIANT, Identifier.withDefaultNamespace(name));
    }
    
    private static void register(final BootstrapContext<WolfVariant> context, final ResourceKey<WolfVariant> key, final String name, final ResourceKey<Biome> biome) {
        register(context, key, name, highPrioBiome((HolderSet<Biome>)HolderSet.direct(context.lookup((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME).getOrThrow(biome))));
    }
    
    private static void register(final BootstrapContext<WolfVariant> context, final ResourceKey<WolfVariant> key, final String name, final TagKey<Biome> biomes) {
        register(context, key, name, highPrioBiome(context.lookup((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME).getOrThrow(biomes)));
    }
    
    private static SpawnPrioritySelectors highPrioBiome(final HolderSet<Biome> biomes) {
        return SpawnPrioritySelectors.single(new BiomeCheck(biomes), 1);
    }
    
    private static void register(final BootstrapContext<WolfVariant> context, final ResourceKey<WolfVariant> key, final String name, final SpawnPrioritySelectors spawnConditions) {
        final Identifier identifier = Identifier.withDefaultNamespace("entity/wolf/" + name);
        final Identifier identifier2 = Identifier.withDefaultNamespace("entity/wolf/" + name + "_tame");
        final Identifier identifier3 = Identifier.withDefaultNamespace("entity/wolf/" + name + "_angry");
        context.register(key, new WolfVariant(new WolfVariant.AssetInfo(new ClientAsset.ResourceTexture(identifier), new ClientAsset.ResourceTexture(identifier2), new ClientAsset.ResourceTexture(identifier3)), spawnConditions));
    }
    
    public static void bootstrap(final BootstrapContext<WolfVariant> context) {
        register(context, WolfVariants.PALE, "wolf", SpawnPrioritySelectors.fallback(0));
        register(context, WolfVariants.SPOTTED, "wolf_spotted", BiomeTags.IS_SAVANNA);
        register(context, WolfVariants.SNOWY, "wolf_snowy", Biomes.GROVE);
        register(context, WolfVariants.BLACK, "wolf_black", Biomes.OLD_GROWTH_PINE_TAIGA);
        register(context, WolfVariants.ASHEN, "wolf_ashen", Biomes.SNOWY_TAIGA);
        register(context, WolfVariants.RUSTY, "wolf_rusty", BiomeTags.IS_JUNGLE);
        register(context, WolfVariants.WOODS, "wolf_woods", Biomes.FOREST);
        register(context, WolfVariants.CHESTNUT, "wolf_chestnut", Biomes.OLD_GROWTH_SPRUCE_TAIGA);
        register(context, WolfVariants.STRIPED, "wolf_striped", BiomeTags.IS_BADLANDS);
    }
    
    static {
        PALE = createKey("pale");
        SPOTTED = createKey("spotted");
        SNOWY = createKey("snowy");
        BLACK = createKey("black");
        ASHEN = createKey("ashen");
        RUSTY = createKey("rusty");
        WOODS = createKey("woods");
        CHESTNUT = createKey("chestnut");
        STRIPED = createKey("striped");
        DEFAULT = WolfVariants.PALE;
    }
}
