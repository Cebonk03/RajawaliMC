// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.decoration.painting;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public class PaintingVariants
{
    public static final ResourceKey<PaintingVariant> KEBAB;
    public static final ResourceKey<PaintingVariant> AZTEC;
    public static final ResourceKey<PaintingVariant> ALBAN;
    public static final ResourceKey<PaintingVariant> AZTEC2;
    public static final ResourceKey<PaintingVariant> BOMB;
    public static final ResourceKey<PaintingVariant> PLANT;
    public static final ResourceKey<PaintingVariant> WASTELAND;
    public static final ResourceKey<PaintingVariant> POOL;
    public static final ResourceKey<PaintingVariant> COURBET;
    public static final ResourceKey<PaintingVariant> SEA;
    public static final ResourceKey<PaintingVariant> SUNSET;
    public static final ResourceKey<PaintingVariant> CREEBET;
    public static final ResourceKey<PaintingVariant> WANDERER;
    public static final ResourceKey<PaintingVariant> GRAHAM;
    public static final ResourceKey<PaintingVariant> MATCH;
    public static final ResourceKey<PaintingVariant> BUST;
    public static final ResourceKey<PaintingVariant> STAGE;
    public static final ResourceKey<PaintingVariant> VOID;
    public static final ResourceKey<PaintingVariant> SKULL_AND_ROSES;
    public static final ResourceKey<PaintingVariant> WITHER;
    public static final ResourceKey<PaintingVariant> FIGHTERS;
    public static final ResourceKey<PaintingVariant> POINTER;
    public static final ResourceKey<PaintingVariant> PIGSCENE;
    public static final ResourceKey<PaintingVariant> BURNING_SKULL;
    public static final ResourceKey<PaintingVariant> SKELETON;
    public static final ResourceKey<PaintingVariant> DONKEY_KONG;
    public static final ResourceKey<PaintingVariant> EARTH;
    public static final ResourceKey<PaintingVariant> WIND;
    public static final ResourceKey<PaintingVariant> WATER;
    public static final ResourceKey<PaintingVariant> FIRE;
    public static final ResourceKey<PaintingVariant> BAROQUE;
    public static final ResourceKey<PaintingVariant> HUMBLE;
    public static final ResourceKey<PaintingVariant> MEDITATIVE;
    public static final ResourceKey<PaintingVariant> PRAIRIE_RIDE;
    public static final ResourceKey<PaintingVariant> UNPACKED;
    public static final ResourceKey<PaintingVariant> BACKYARD;
    public static final ResourceKey<PaintingVariant> BOUQUET;
    public static final ResourceKey<PaintingVariant> CAVEBIRD;
    public static final ResourceKey<PaintingVariant> CHANGING;
    public static final ResourceKey<PaintingVariant> COTAN;
    public static final ResourceKey<PaintingVariant> ENDBOSS;
    public static final ResourceKey<PaintingVariant> FERN;
    public static final ResourceKey<PaintingVariant> FINDING;
    public static final ResourceKey<PaintingVariant> LOWMIST;
    public static final ResourceKey<PaintingVariant> ORB;
    public static final ResourceKey<PaintingVariant> OWLEMONS;
    public static final ResourceKey<PaintingVariant> PASSAGE;
    public static final ResourceKey<PaintingVariant> POND;
    public static final ResourceKey<PaintingVariant> SUNFLOWERS;
    public static final ResourceKey<PaintingVariant> TIDES;
    public static final ResourceKey<PaintingVariant> DENNIS;
    
    public static void bootstrap(final BootstrapContext<PaintingVariant> context) {
        register(context, PaintingVariants.KEBAB, 1, 1);
        register(context, PaintingVariants.AZTEC, 1, 1);
        register(context, PaintingVariants.ALBAN, 1, 1);
        register(context, PaintingVariants.AZTEC2, 1, 1);
        register(context, PaintingVariants.BOMB, 1, 1);
        register(context, PaintingVariants.PLANT, 1, 1);
        register(context, PaintingVariants.WASTELAND, 1, 1);
        register(context, PaintingVariants.POOL, 2, 1);
        register(context, PaintingVariants.COURBET, 2, 1);
        register(context, PaintingVariants.SEA, 2, 1);
        register(context, PaintingVariants.SUNSET, 2, 1);
        register(context, PaintingVariants.CREEBET, 2, 1);
        register(context, PaintingVariants.WANDERER, 1, 2);
        register(context, PaintingVariants.GRAHAM, 1, 2);
        register(context, PaintingVariants.MATCH, 2, 2);
        register(context, PaintingVariants.BUST, 2, 2);
        register(context, PaintingVariants.STAGE, 2, 2);
        register(context, PaintingVariants.VOID, 2, 2);
        register(context, PaintingVariants.SKULL_AND_ROSES, 2, 2);
        register(context, PaintingVariants.WITHER, 2, 2, false);
        register(context, PaintingVariants.FIGHTERS, 4, 2);
        register(context, PaintingVariants.POINTER, 4, 4);
        register(context, PaintingVariants.PIGSCENE, 4, 4);
        register(context, PaintingVariants.BURNING_SKULL, 4, 4);
        register(context, PaintingVariants.SKELETON, 4, 3);
        register(context, PaintingVariants.EARTH, 2, 2, false);
        register(context, PaintingVariants.WIND, 2, 2, false);
        register(context, PaintingVariants.WATER, 2, 2, false);
        register(context, PaintingVariants.FIRE, 2, 2, false);
        register(context, PaintingVariants.DONKEY_KONG, 4, 3);
        register(context, PaintingVariants.BAROQUE, 2, 2);
        register(context, PaintingVariants.HUMBLE, 2, 2);
        register(context, PaintingVariants.MEDITATIVE, 1, 1);
        register(context, PaintingVariants.PRAIRIE_RIDE, 1, 2);
        register(context, PaintingVariants.UNPACKED, 4, 4);
        register(context, PaintingVariants.BACKYARD, 3, 4);
        register(context, PaintingVariants.BOUQUET, 3, 3);
        register(context, PaintingVariants.CAVEBIRD, 3, 3);
        register(context, PaintingVariants.CHANGING, 4, 2);
        register(context, PaintingVariants.COTAN, 3, 3);
        register(context, PaintingVariants.ENDBOSS, 3, 3);
        register(context, PaintingVariants.FERN, 3, 3);
        register(context, PaintingVariants.FINDING, 4, 2);
        register(context, PaintingVariants.LOWMIST, 4, 2);
        register(context, PaintingVariants.ORB, 4, 4);
        register(context, PaintingVariants.OWLEMONS, 3, 3);
        register(context, PaintingVariants.PASSAGE, 4, 2);
        register(context, PaintingVariants.POND, 3, 4);
        register(context, PaintingVariants.SUNFLOWERS, 3, 3);
        register(context, PaintingVariants.TIDES, 3, 3);
        register(context, PaintingVariants.DENNIS, 3, 3);
    }
    
    private static void register(final BootstrapContext<PaintingVariant> context, final ResourceKey<PaintingVariant> key, final int width, final int height) {
        register(context, key, width, height, true);
    }
    
    private static void register(final BootstrapContext<PaintingVariant> context, final ResourceKey<PaintingVariant> key, final int width, final int height, final boolean hasAuthor) {
        context.register(key, new PaintingVariant(width, height, key.identifier(), (Optional<Component>)Optional.of(Component.translatable(key.identifier().toLanguageKey("painting", "title")).withStyle(ChatFormatting.YELLOW)), (Optional<Component>)(hasAuthor ? Optional.of(Component.translatable(key.identifier().toLanguageKey("painting", "author")).withStyle(ChatFormatting.GRAY)) : Optional.empty())));
    }
    
    private static ResourceKey<PaintingVariant> create(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<PaintingVariant>>)Registries.PAINTING_VARIANT, Identifier.withDefaultNamespace(name));
    }
    
    static {
        KEBAB = create("kebab");
        AZTEC = create("aztec");
        ALBAN = create("alban");
        AZTEC2 = create("aztec2");
        BOMB = create("bomb");
        PLANT = create("plant");
        WASTELAND = create("wasteland");
        POOL = create("pool");
        COURBET = create("courbet");
        SEA = create("sea");
        SUNSET = create("sunset");
        CREEBET = create("creebet");
        WANDERER = create("wanderer");
        GRAHAM = create("graham");
        MATCH = create("match");
        BUST = create("bust");
        STAGE = create("stage");
        VOID = create("void");
        SKULL_AND_ROSES = create("skull_and_roses");
        WITHER = create("wither");
        FIGHTERS = create("fighters");
        POINTER = create("pointer");
        PIGSCENE = create("pigscene");
        BURNING_SKULL = create("burning_skull");
        SKELETON = create("skeleton");
        DONKEY_KONG = create("donkey_kong");
        EARTH = create("earth");
        WIND = create("wind");
        WATER = create("water");
        FIRE = create("fire");
        BAROQUE = create("baroque");
        HUMBLE = create("humble");
        MEDITATIVE = create("meditative");
        PRAIRIE_RIDE = create("prairie_ride");
        UNPACKED = create("unpacked");
        BACKYARD = create("backyard");
        BOUQUET = create("bouquet");
        CAVEBIRD = create("cavebird");
        CHANGING = create("changing");
        COTAN = create("cotan");
        ENDBOSS = create("endboss");
        FERN = create("fern");
        FINDING = create("finding");
        LOWMIST = create("lowmist");
        ORB = create("orb");
        OWLEMONS = create("owlemons");
        PASSAGE = create("passage");
        POND = create("pond");
        SUNFLOWERS = create("sunflowers");
        TIDES = create("tides");
        DENNIS = create("dennis");
    }
}
