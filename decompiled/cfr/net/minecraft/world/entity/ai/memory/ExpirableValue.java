/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.memory;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.VisibleForDebug;

public class ExpirableValue<T> {
    private final T value;
    private long timeToLive;
    private static transient /* synthetic */ String zfsZPCGKHJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ExpirableValue(T value, long timeToLive) {
        this.value = value;
        this.timeToLive = timeToLive;
    }

    public void tick() {
        if (this.canExpire()) {
            --this.timeToLive;
        }
    }

    public static <T> ExpirableValue<T> of(T value) {
        return new ExpirableValue<T>(value, Long.MAX_VALUE);
    }

    public static <T> ExpirableValue<T> of(T value, long timeToLive) {
        return new ExpirableValue<T>(value, timeToLive);
    }

    public long getTimeToLive() {
        return this.timeToLive;
    }

    public T getValue() {
        return this.value;
    }

    public boolean hasExpired() {
        return this.timeToLive <= 0L;
    }

    public String toString() {
        return String.valueOf(this.value) + (String)(this.canExpire() ? " (ttl: " + this.timeToLive + ")" : "");
    }

    @VisibleForDebug
    public boolean canExpire() {
        return this.timeToLive != Long.MAX_VALUE;
    }

    public static <T> Codec<ExpirableValue<T>> codec(Codec<T> valueCodec) {
        return RecordCodecBuilder.create(instance -> instance.group(((MapCodec)valueCodec.fieldOf("value")).forGetter(expirableValue -> expirableValue.value), Codec.LONG.lenientOptionalFieldOf("ttl").forGetter(expirable -> expirable.canExpire() ? Optional.of(expirable.timeToLive) : Optional.empty())).apply((Applicative<ExpirableValue, ?>)instance, (value, timeToLive) -> new ExpirableValue<Object>(value, timeToLive.orElse(Long.MAX_VALUE))));
    }
}

