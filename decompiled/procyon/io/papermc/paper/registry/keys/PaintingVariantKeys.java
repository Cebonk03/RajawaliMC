// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Art;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class PaintingVariantKeys
{
    public static final TypedKey<Art> ALBAN;
    public static final TypedKey<Art> AZTEC;
    public static final TypedKey<Art> AZTEC2;
    public static final TypedKey<Art> BACKYARD;
    public static final TypedKey<Art> BAROQUE;
    public static final TypedKey<Art> BOMB;
    public static final TypedKey<Art> BOUQUET;
    public static final TypedKey<Art> BURNING_SKULL;
    public static final TypedKey<Art> BUST;
    public static final TypedKey<Art> CAVEBIRD;
    public static final TypedKey<Art> CHANGING;
    public static final TypedKey<Art> COTAN;
    public static final TypedKey<Art> COURBET;
    public static final TypedKey<Art> CREEBET;
    public static final TypedKey<Art> DENNIS;
    public static final TypedKey<Art> DONKEY_KONG;
    public static final TypedKey<Art> EARTH;
    public static final TypedKey<Art> ENDBOSS;
    public static final TypedKey<Art> FERN;
    public static final TypedKey<Art> FIGHTERS;
    public static final TypedKey<Art> FINDING;
    public static final TypedKey<Art> FIRE;
    public static final TypedKey<Art> GRAHAM;
    public static final TypedKey<Art> HUMBLE;
    public static final TypedKey<Art> KEBAB;
    public static final TypedKey<Art> LOWMIST;
    public static final TypedKey<Art> MATCH;
    public static final TypedKey<Art> MEDITATIVE;
    public static final TypedKey<Art> ORB;
    public static final TypedKey<Art> OWLEMONS;
    public static final TypedKey<Art> PASSAGE;
    public static final TypedKey<Art> PIGSCENE;
    public static final TypedKey<Art> PLANT;
    public static final TypedKey<Art> POINTER;
    public static final TypedKey<Art> POND;
    public static final TypedKey<Art> POOL;
    public static final TypedKey<Art> PRAIRIE_RIDE;
    public static final TypedKey<Art> SEA;
    public static final TypedKey<Art> SKELETON;
    public static final TypedKey<Art> SKULL_AND_ROSES;
    public static final TypedKey<Art> STAGE;
    public static final TypedKey<Art> SUNFLOWERS;
    public static final TypedKey<Art> SUNSET;
    public static final TypedKey<Art> TIDES;
    public static final TypedKey<Art> UNPACKED;
    public static final TypedKey<Art> VOID;
    public static final TypedKey<Art> WANDERER;
    public static final TypedKey<Art> WASTELAND;
    public static final TypedKey<Art> WATER;
    public static final TypedKey<Art> WIND;
    public static final TypedKey<Art> WITHER;
    
    private PaintingVariantKeys() {
    }
    
    public static TypedKey<Art> create(final Key key) {
        return TypedKey.create(RegistryKey.PAINTING_VARIANT, key);
    }
    
    static {
        ALBAN = create(Key.key("alban"));
        AZTEC = create(Key.key("aztec"));
        AZTEC2 = create(Key.key("aztec2"));
        BACKYARD = create(Key.key("backyard"));
        BAROQUE = create(Key.key("baroque"));
        BOMB = create(Key.key("bomb"));
        BOUQUET = create(Key.key("bouquet"));
        BURNING_SKULL = create(Key.key("burning_skull"));
        BUST = create(Key.key("bust"));
        CAVEBIRD = create(Key.key("cavebird"));
        CHANGING = create(Key.key("changing"));
        COTAN = create(Key.key("cotan"));
        COURBET = create(Key.key("courbet"));
        CREEBET = create(Key.key("creebet"));
        DENNIS = create(Key.key("dennis"));
        DONKEY_KONG = create(Key.key("donkey_kong"));
        EARTH = create(Key.key("earth"));
        ENDBOSS = create(Key.key("endboss"));
        FERN = create(Key.key("fern"));
        FIGHTERS = create(Key.key("fighters"));
        FINDING = create(Key.key("finding"));
        FIRE = create(Key.key("fire"));
        GRAHAM = create(Key.key("graham"));
        HUMBLE = create(Key.key("humble"));
        KEBAB = create(Key.key("kebab"));
        LOWMIST = create(Key.key("lowmist"));
        MATCH = create(Key.key("match"));
        MEDITATIVE = create(Key.key("meditative"));
        ORB = create(Key.key("orb"));
        OWLEMONS = create(Key.key("owlemons"));
        PASSAGE = create(Key.key("passage"));
        PIGSCENE = create(Key.key("pigscene"));
        PLANT = create(Key.key("plant"));
        POINTER = create(Key.key("pointer"));
        POND = create(Key.key("pond"));
        POOL = create(Key.key("pool"));
        PRAIRIE_RIDE = create(Key.key("prairie_ride"));
        SEA = create(Key.key("sea"));
        SKELETON = create(Key.key("skeleton"));
        SKULL_AND_ROSES = create(Key.key("skull_and_roses"));
        STAGE = create(Key.key("stage"));
        SUNFLOWERS = create(Key.key("sunflowers"));
        SUNSET = create(Key.key("sunset"));
        TIDES = create(Key.key("tides"));
        UNPACKED = create(Key.key("unpacked"));
        VOID = create(Key.key("void"));
        WANDERER = create(Key.key("wanderer"));
        WASTELAND = create(Key.key("wasteland"));
        WATER = create(Key.key("water"));
        WIND = create(Key.key("wind"));
        WITHER = create(Key.key("wither"));
    }
}
