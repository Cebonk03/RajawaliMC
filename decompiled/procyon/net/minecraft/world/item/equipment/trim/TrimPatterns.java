// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.equipment.trim;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public class TrimPatterns
{
    public static final ResourceKey<TrimPattern> SENTRY;
    public static final ResourceKey<TrimPattern> DUNE;
    public static final ResourceKey<TrimPattern> COAST;
    public static final ResourceKey<TrimPattern> WILD;
    public static final ResourceKey<TrimPattern> WARD;
    public static final ResourceKey<TrimPattern> EYE;
    public static final ResourceKey<TrimPattern> VEX;
    public static final ResourceKey<TrimPattern> TIDE;
    public static final ResourceKey<TrimPattern> SNOUT;
    public static final ResourceKey<TrimPattern> RIB;
    public static final ResourceKey<TrimPattern> SPIRE;
    public static final ResourceKey<TrimPattern> WAYFINDER;
    public static final ResourceKey<TrimPattern> SHAPER;
    public static final ResourceKey<TrimPattern> SILENCE;
    public static final ResourceKey<TrimPattern> RAISER;
    public static final ResourceKey<TrimPattern> HOST;
    public static final ResourceKey<TrimPattern> FLOW;
    public static final ResourceKey<TrimPattern> BOLT;
    
    public static void bootstrap(final BootstrapContext<TrimPattern> context) {
        register(context, TrimPatterns.SENTRY);
        register(context, TrimPatterns.DUNE);
        register(context, TrimPatterns.COAST);
        register(context, TrimPatterns.WILD);
        register(context, TrimPatterns.WARD);
        register(context, TrimPatterns.EYE);
        register(context, TrimPatterns.VEX);
        register(context, TrimPatterns.TIDE);
        register(context, TrimPatterns.SNOUT);
        register(context, TrimPatterns.RIB);
        register(context, TrimPatterns.SPIRE);
        register(context, TrimPatterns.WAYFINDER);
        register(context, TrimPatterns.SHAPER);
        register(context, TrimPatterns.SILENCE);
        register(context, TrimPatterns.RAISER);
        register(context, TrimPatterns.HOST);
        register(context, TrimPatterns.FLOW);
        register(context, TrimPatterns.BOLT);
    }
    
    public static void register(final BootstrapContext<TrimPattern> context, final ResourceKey<TrimPattern> key) {
        final TrimPattern trimPattern = new TrimPattern(defaultAssetId(key), Component.translatable(Util.makeDescriptionId("trim_pattern", key.identifier())), false);
        context.register(key, trimPattern);
    }
    
    private static ResourceKey<TrimPattern> registryKey(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<TrimPattern>>)Registries.TRIM_PATTERN, Identifier.withDefaultNamespace(name));
    }
    
    public static Identifier defaultAssetId(final ResourceKey<TrimPattern> key) {
        return key.identifier();
    }
    
    static {
        SENTRY = registryKey("sentry");
        DUNE = registryKey("dune");
        COAST = registryKey("coast");
        WILD = registryKey("wild");
        WARD = registryKey("ward");
        EYE = registryKey("eye");
        VEX = registryKey("vex");
        TIDE = registryKey("tide");
        SNOUT = registryKey("snout");
        RIB = registryKey("rib");
        SPIRE = registryKey("spire");
        WAYFINDER = registryKey("wayfinder");
        SHAPER = registryKey("shaper");
        SILENCE = registryKey("silence");
        RAISER = registryKey("raiser");
        HOST = registryKey("host");
        FLOW = registryKey("flow");
        BOLT = registryKey("bolt");
    }
}
