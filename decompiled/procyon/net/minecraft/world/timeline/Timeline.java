// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.timeline;

import net.minecraft.util.KeyframeTrack;
import java.util.function.Consumer;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import com.google.common.collect.ImmutableMap;
import java.util.function.Function;
import net.minecraft.util.Util;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.LongSupplier;
import java.util.Set;
import net.minecraft.world.level.Level;
import java.util.Iterator;
import com.mojang.serialization.DataResult;
import com.google.common.collect.Maps;
import java.util.Optional;
import net.minecraft.world.attribute.EnvironmentAttribute;
import java.util.Map;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public class Timeline
{
    public static final Codec<Holder<Timeline>> CODEC;
    private static final Codec<Map<EnvironmentAttribute<?>, AttributeTrack<?, ?>>> TRACKS_CODEC;
    public static final Codec<Timeline> DIRECT_CODEC;
    public static final Codec<Timeline> NETWORK_CODEC;
    private final Optional<Integer> periodTicks;
    private final Map<EnvironmentAttribute<?>, AttributeTrack<?, ?>> tracks;
    
    private static Timeline filterSyncableTracks(final Timeline timeline) {
        final Map<EnvironmentAttribute<?>, AttributeTrack<?, ?>> map = Map.copyOf((Map<? extends EnvironmentAttribute<?>, ? extends AttributeTrack<?, ?>>)Maps.filterKeys((Map<? extends K, ? extends V>)timeline.tracks, EnvironmentAttribute::isSyncable));
        return new Timeline(timeline.periodTicks, map);
    }
    
    Timeline(final Optional<Integer> periodTicks, final Map<EnvironmentAttribute<?>, AttributeTrack<?, ?>> tracks) {
        this.periodTicks = periodTicks;
        this.tracks = tracks;
    }
    
    private static DataResult<Timeline> validateInternal(final Timeline timeline) {
        if (timeline.periodTicks.isEmpty()) {
            return DataResult.success(timeline);
        }
        final int i = timeline.periodTicks.get();
        DataResult<Timeline> dataResult = DataResult.success(timeline);
        for (final AttributeTrack<?, ?> attributeTrack : timeline.tracks.values()) {
            dataResult = dataResult.apply2stable((timeline1, attributeTrack1) -> timeline1, (DataResult<AttributeTrack>)AttributeTrack.validatePeriod(attributeTrack, i));
        }
        return dataResult;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public long getCurrentTicks(final Level level) {
        final long totalTicks = this.getTotalTicks(level);
        return this.periodTicks.isEmpty() ? totalTicks : (totalTicks % this.periodTicks.get());
    }
    
    public long getTotalTicks(final Level level) {
        return level.getDayTime();
    }
    
    public Optional<Integer> periodTicks() {
        return this.periodTicks;
    }
    
    public Set<EnvironmentAttribute<?>> attributes() {
        return this.tracks.keySet();
    }
    
    public <Value> AttributeTrackSampler<Value, ?> createTrackSampler(final EnvironmentAttribute<Value> attribute, final LongSupplier dayTimeGetter) {
        final AttributeTrack<Value, ?> attributeTrack = (AttributeTrack<Value, ?>)this.tracks.get(attribute);
        if (attributeTrack == null) {
            throw new IllegalStateException("Timeline has no track for " + String.valueOf(attribute));
        }
        return attributeTrack.bakeSampler(attribute, this.periodTicks, dayTimeGetter);
    }
    
    static {
        CODEC = RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.TIMELINE);
        TRACKS_CODEC = Codec.dispatchedMap(EnvironmentAttributes.CODEC, (Function<EnvironmentAttribute<?>, Codec<? extends AttributeTrack<?, ?>>>)Util.memoize((Function<K, Codec>)AttributeTrack::createCodec));
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.POSITIVE_INT.optionalFieldOf("period_ticks").forGetter(timeline -> timeline.periodTicks), Timeline.TRACKS_CODEC.optionalFieldOf("tracks", Map.of()).forGetter(timeline -> timeline.tracks)).apply(instance, Timeline::new)).validate(Timeline::validateInternal);
        NETWORK_CODEC = Timeline.DIRECT_CODEC.xmap((Function<? super Timeline, ? extends Timeline>)Timeline::filterSyncableTracks, (Function<? super Timeline, ? extends Timeline>)Timeline::filterSyncableTracks);
    }
    
    public static class Builder
    {
        private Optional<Integer> periodTicks;
        private final ImmutableMap.Builder<EnvironmentAttribute<?>, AttributeTrack<?, ?>> tracks;
        
        Builder() {
            this.periodTicks = Optional.empty();
            this.tracks = ImmutableMap.builder();
        }
        
        public Builder setPeriodTicks(final int periodTicks) {
            this.periodTicks = Optional.of(periodTicks);
            return this;
        }
        
        public <Value, Argument> Builder addModifierTrack(final EnvironmentAttribute<Value> attribute, final AttributeModifier<Value, Argument> modifier, final Consumer<KeyframeTrack.Builder<Argument>> builder) {
            attribute.type().checkAllowedModifier(modifier);
            final KeyframeTrack.Builder<Argument> builder2 = new KeyframeTrack.Builder<Argument>();
            builder.accept(builder2);
            this.tracks.put(attribute, new AttributeTrack<Object, Object>((AttributeModifier<Object, Object>)modifier, (KeyframeTrack<Object>)builder2.build()));
            return this;
        }
        
        public <Value> Builder addTrack(final EnvironmentAttribute<Value> attribute, final Consumer<KeyframeTrack.Builder<Value>> builder) {
            return this.addModifierTrack((EnvironmentAttribute<Object>)attribute, AttributeModifier.override(), (Consumer<KeyframeTrack.Builder<Object>>)builder);
        }
        
        public Timeline build() {
            return new Timeline(this.periodTicks, this.tracks.build());
        }
    }
}
