/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.type.fallback;

import io.papermc.paper.configuration.type.fallback.FallbackValue;
import io.papermc.paper.configuration.type.fallback.Util;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.configurate.serialize.SerializationException;

public class AutosavePeriod
extends FallbackValue.Int {
    private static transient /* synthetic */ String rkdqIihjOm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    AutosavePeriod(Map<FallbackValue.ContextKey<?>, Object> contextMap, Object value) throws SerializationException {
        super(contextMap, AutosavePeriod.fromObject(value));
    }

    private AutosavePeriod(Map<FallbackValue.ContextKey<?>, Object> contextMap) {
        super(contextMap, OptionalInt.empty());
    }

    @Override
    protected OptionalInt process(int value) {
        return Util.negToDef(value);
    }

    @Override
    protected Set<FallbackValue.ContextKey<?>> required() {
        return Set.of(FallbackValue.MINECRAFT_SERVER);
    }

    @Override
    protected int fallback() {
        return this.get(FallbackValue.MINECRAFT_SERVER).get().autosavePeriod;
    }

    public static AutosavePeriod def() {
        return new AutosavePeriod(FallbackValue.MINECRAFT_SERVER.singleton(MinecraftServer::getServer));
    }
}

