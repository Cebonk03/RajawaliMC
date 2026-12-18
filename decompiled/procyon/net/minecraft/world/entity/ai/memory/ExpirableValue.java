// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.memory;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import java.util.Optional;
import com.mojang.serialization.Codec;
import net.minecraft.util.VisibleForDebug;

public class ExpirableValue<T>
{
    private final T value;
    private long timeToLive;
    
    public ExpirableValue(final T value, final long timeToLive) {
        this.value = value;
        this.timeToLive = timeToLive;
    }
    
    public void tick() {
        if (this.canExpire()) {
            --this.timeToLive;
        }
    }
    
    public static <T> ExpirableValue<T> of(final T value) {
        return new ExpirableValue<T>(value, Long.MAX_VALUE);
    }
    
    public static <T> ExpirableValue<T> of(final T value, final long timeToLive) {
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
    
    @Override
    public String toString() {
        return String.valueOf(this.value) + (this.canExpire() ? (" (ttl: " + this.timeToLive) : "");
    }
    
    @VisibleForDebug
    public boolean canExpire() {
        return this.timeToLive != Long.MAX_VALUE;
    }
    
    public static <T> Codec<ExpirableValue<T>> codec(final Codec<T> valueCodec) {
        return RecordCodecBuilder.create(instance -> instance.group(valueCodec.fieldOf("value").forGetter(expirableValue -> expirableValue.value), Codec.LONG.lenientOptionalFieldOf("ttl").forGetter(expirable -> expirable.canExpire() ? Optional.of(expirable.timeToLive) : Optional.empty())).apply(instance, (value, timeToLive) -> new ExpirableValue(value, timeToLive.orElse(Long.MAX_VALUE))));
    }
}
