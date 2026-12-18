// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.feline;

import net.minecraft.core.ClientAsset;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import java.util.List;
import net.minecraft.world.entity.variant.MoonBrightnessCheck;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.PriorityProvider;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.variant.StructureCheck;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public interface CatVariants
{
    public static final ResourceKey<CatVariant> TABBY = createKey("tabby");
    public static final ResourceKey<CatVariant> BLACK = createKey("black");
    public static final ResourceKey<CatVariant> RED = createKey("red");
    public static final ResourceKey<CatVariant> SIAMESE = createKey("siamese");
    public static final ResourceKey<CatVariant> BRITISH_SHORTHAIR = createKey("british_shorthair");
    public static final ResourceKey<CatVariant> CALICO = createKey("calico");
    public static final ResourceKey<CatVariant> PERSIAN = createKey("persian");
    public static final ResourceKey<CatVariant> RAGDOLL = createKey("ragdoll");
    public static final ResourceKey<CatVariant> WHITE = createKey("white");
    public static final ResourceKey<CatVariant> JELLIE = createKey("jellie");
    public static final ResourceKey<CatVariant> ALL_BLACK = createKey("all_black");
    
    default ResourceKey<CatVariant> createKey(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<CatVariant>>)Registries.CAT_VARIANT, Identifier.withDefaultNamespace(name));
    }
    
    default void bootstrap(final BootstrapContext<CatVariant> context) {
        final HolderGetter<Structure> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends Structure>>)Registries.STRUCTURE);
        registerForAnyConditions(context, CatVariants.TABBY, "entity/cat/tabby");
        registerForAnyConditions(context, CatVariants.BLACK, "entity/cat/black");
        registerForAnyConditions(context, CatVariants.RED, "entity/cat/red");
        registerForAnyConditions(context, CatVariants.SIAMESE, "entity/cat/siamese");
        registerForAnyConditions(context, CatVariants.BRITISH_SHORTHAIR, "entity/cat/british_shorthair");
        registerForAnyConditions(context, CatVariants.CALICO, "entity/cat/calico");
        registerForAnyConditions(context, CatVariants.PERSIAN, "entity/cat/persian");
        registerForAnyConditions(context, CatVariants.RAGDOLL, "entity/cat/ragdoll");
        registerForAnyConditions(context, CatVariants.WHITE, "entity/cat/white");
        registerForAnyConditions(context, CatVariants.JELLIE, "entity/cat/jellie");
        register(context, CatVariants.ALL_BLACK, "entity/cat/all_black", new SpawnPrioritySelectors(List.of(new PriorityProvider.Selector<SpawnContext, SpawnCondition>(new StructureCheck(holderGetter.getOrThrow(StructureTags.CATS_SPAWN_AS_BLACK)), 1), new PriorityProvider.Selector<SpawnContext, SpawnCondition>(new MoonBrightnessCheck(MinMaxBounds.Doubles.atLeast(0.9)), 0))));
    }
    
    default void registerForAnyConditions(final BootstrapContext<CatVariant> context, final ResourceKey<CatVariant> key, final String name) {
        register(context, key, name, SpawnPrioritySelectors.fallback(0));
    }
    
    default void register(final BootstrapContext<CatVariant> context, final ResourceKey<CatVariant> key, final String name, final SpawnPrioritySelectors spawnConditions) {
        context.register(key, new CatVariant(new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace(name)), spawnConditions));
    }
}
