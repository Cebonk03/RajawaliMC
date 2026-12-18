// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.stats;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import java.util.Objects;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class Stat<T> extends ObjectiveCriteria
{
    public static final StreamCodec<RegistryFriendlyByteBuf, Stat<?>> STREAM_CODEC;
    private final StatFormatter formatter;
    private final T value;
    private final StatType<T> type;
    
    protected Stat(final StatType<T> type, final T value, final StatFormatter formatter) {
        super(buildName(type, value));
        this.type = type;
        this.formatter = formatter;
        this.value = value;
    }
    
    public static <T> String buildName(final StatType<T> type, final T value) {
        return locationToKey(BuiltInRegistries.STAT_TYPE.getKey(type)) + ":" + locationToKey(type.getRegistry().getKey(value));
    }
    
    private static String locationToKey(final Identifier location) {
        return location.toString().replace(':', '.');
    }
    
    public StatType<T> getType() {
        return this.type;
    }
    
    public T getValue() {
        return this.value;
    }
    
    public String format(final int value) {
        return this.formatter.format(value);
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other || (other instanceof Stat && Objects.equals(this.getName(), ((Stat)other).getName()));
    }
    
    @Override
    public int hashCode() {
        return this.getName().hashCode();
    }
    
    @Override
    public String toString() {
        return "Stat{name=" + this.getName() + ", formatter=" + String.valueOf(this.formatter);
    }
    
    static {
        STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.STAT_TYPE).dispatch((Function<? super Stat<?>, ?>)Stat::getType, (Function<? super Object, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends Stat<?>>>)StatType::streamCodec);
    }
}
