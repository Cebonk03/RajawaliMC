// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.meta.trim.TrimPattern;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class TrimPatternKeys
{
    public static final TypedKey<TrimPattern> BOLT;
    public static final TypedKey<TrimPattern> COAST;
    public static final TypedKey<TrimPattern> DUNE;
    public static final TypedKey<TrimPattern> EYE;
    public static final TypedKey<TrimPattern> FLOW;
    public static final TypedKey<TrimPattern> HOST;
    public static final TypedKey<TrimPattern> RAISER;
    public static final TypedKey<TrimPattern> RIB;
    public static final TypedKey<TrimPattern> SENTRY;
    public static final TypedKey<TrimPattern> SHAPER;
    public static final TypedKey<TrimPattern> SILENCE;
    public static final TypedKey<TrimPattern> SNOUT;
    public static final TypedKey<TrimPattern> SPIRE;
    public static final TypedKey<TrimPattern> TIDE;
    public static final TypedKey<TrimPattern> VEX;
    public static final TypedKey<TrimPattern> WARD;
    public static final TypedKey<TrimPattern> WAYFINDER;
    public static final TypedKey<TrimPattern> WILD;
    
    private TrimPatternKeys() {
    }
    
    public static TypedKey<TrimPattern> create(final Key key) {
        return TypedKey.create(RegistryKey.TRIM_PATTERN, key);
    }
    
    static {
        BOLT = create(Key.key("bolt"));
        COAST = create(Key.key("coast"));
        DUNE = create(Key.key("dune"));
        EYE = create(Key.key("eye"));
        FLOW = create(Key.key("flow"));
        HOST = create(Key.key("host"));
        RAISER = create(Key.key("raiser"));
        RIB = create(Key.key("rib"));
        SENTRY = create(Key.key("sentry"));
        SHAPER = create(Key.key("shaper"));
        SILENCE = create(Key.key("silence"));
        SNOUT = create(Key.key("snout"));
        SPIRE = create(Key.key("spire"));
        TIDE = create(Key.key("tide"));
        VEX = create(Key.key("vex"));
        WARD = create(Key.key("ward"));
        WAYFINDER = create(Key.key("wayfinder"));
        WILD = create(Key.key("wild"));
    }
}
