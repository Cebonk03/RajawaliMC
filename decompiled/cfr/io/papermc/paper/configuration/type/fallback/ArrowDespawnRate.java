/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.type.fallback;

import io.papermc.paper.configuration.type.fallback.FallbackValue;
import io.papermc.paper.configuration.type.fallback.Util;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import org.spigotmc.SpigotWorldConfig;
import org.spongepowered.configurate.serialize.SerializationException;

public class ArrowDespawnRate
extends FallbackValue.Int {
    private static transient /* synthetic */ String XgFNeooURj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    ArrowDespawnRate(Map<FallbackValue.ContextKey<?>, Object> context, Object value) throws SerializationException {
        super(context, ArrowDespawnRate.fromObject(value));
    }

    private ArrowDespawnRate(Map<FallbackValue.ContextKey<?>, Object> context) {
        super(context, OptionalInt.empty());
    }

    @Override
    protected OptionalInt process(int value) {
        return Util.negToDef(value);
    }

    @Override
    public Set<FallbackValue.ContextKey<?>> required() {
        return Set.of(FallbackValue.SPIGOT_WORLD_CONFIG);
    }

    @Override
    protected int fallback() {
        return this.get(FallbackValue.SPIGOT_WORLD_CONFIG).arrowDespawnRate;
    }

    public static ArrowDespawnRate def(SpigotWorldConfig spigotConfig) {
        return new ArrowDespawnRate(FallbackValue.SPIGOT_WORLD_CONFIG.singleton(spigotConfig));
    }
}

