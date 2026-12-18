/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class TrimPatternKeys {
    public static final TypedKey<TrimPattern> BOLT = TrimPatternKeys.create(Key.key("bolt"));
    public static final TypedKey<TrimPattern> COAST = TrimPatternKeys.create(Key.key("coast"));
    public static final TypedKey<TrimPattern> DUNE = TrimPatternKeys.create(Key.key("dune"));
    public static final TypedKey<TrimPattern> EYE = TrimPatternKeys.create(Key.key("eye"));
    public static final TypedKey<TrimPattern> FLOW = TrimPatternKeys.create(Key.key("flow"));
    public static final TypedKey<TrimPattern> HOST = TrimPatternKeys.create(Key.key("host"));
    public static final TypedKey<TrimPattern> RAISER = TrimPatternKeys.create(Key.key("raiser"));
    public static final TypedKey<TrimPattern> RIB = TrimPatternKeys.create(Key.key("rib"));
    public static final TypedKey<TrimPattern> SENTRY = TrimPatternKeys.create(Key.key("sentry"));
    public static final TypedKey<TrimPattern> SHAPER = TrimPatternKeys.create(Key.key("shaper"));
    public static final TypedKey<TrimPattern> SILENCE = TrimPatternKeys.create(Key.key("silence"));
    public static final TypedKey<TrimPattern> SNOUT = TrimPatternKeys.create(Key.key("snout"));
    public static final TypedKey<TrimPattern> SPIRE = TrimPatternKeys.create(Key.key("spire"));
    public static final TypedKey<TrimPattern> TIDE = TrimPatternKeys.create(Key.key("tide"));
    public static final TypedKey<TrimPattern> VEX = TrimPatternKeys.create(Key.key("vex"));
    public static final TypedKey<TrimPattern> WARD = TrimPatternKeys.create(Key.key("ward"));
    public static final TypedKey<TrimPattern> WAYFINDER = TrimPatternKeys.create(Key.key("wayfinder"));
    public static final TypedKey<TrimPattern> WILD = TrimPatternKeys.create(Key.key("wild"));
    private static transient /* synthetic */ String MbjnfDpjJk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TrimPatternKeys() {
    }

    public static TypedKey<TrimPattern> create(Key key) {
        return TypedKey.create(RegistryKey.TRIM_PATTERN, key);
    }
}

