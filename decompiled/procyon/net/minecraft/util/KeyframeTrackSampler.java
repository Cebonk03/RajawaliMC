// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.attribute.LerpFunction;
import java.util.Optional;

public class KeyframeTrackSampler<T>
{
    private final Optional<Integer> periodTicks;
    private final LerpFunction<T> lerp;
    private final List<Segment<T>> segments;
    
    KeyframeTrackSampler(final KeyframeTrack<T> track, final Optional<Integer> periodTicks, final LerpFunction<T> lerp) {
        this.periodTicks = periodTicks;
        this.lerp = lerp;
        this.segments = bakeSegments(track, periodTicks);
    }
    
    private static <T> List<Segment<T>> bakeSegments(final KeyframeTrack<T> track, final Optional<Integer> periodTicks) {
        final List<Keyframe<T>> list = track.keyframes();
        if (list.size() == 1) {
            final T object = list.getFirst().value();
            return List.of(new Segment<T>(EasingType.CONSTANT, object, 0, object, 0));
        }
        final List<Segment<T>> list2 = new ArrayList<Segment<T>>();
        if (periodTicks.isPresent()) {
            final Keyframe<T> keyframe = list.getFirst();
            final Keyframe<T> keyframe2 = list.getLast();
            list2.add(new Segment<T>(track, keyframe2, keyframe2.ticks() - periodTicks.get(), keyframe, keyframe.ticks()));
            addSegmentsFromKeyframes(track, list, list2);
            list2.add(new Segment<T>(track, keyframe2, keyframe2.ticks(), keyframe, keyframe.ticks() + periodTicks.get()));
        }
        else {
            addSegmentsFromKeyframes(track, list, list2);
        }
        return List.copyOf((Collection<? extends Segment<T>>)list2);
    }
    
    private static <T> void addSegmentsFromKeyframes(final KeyframeTrack<T> track, final List<Keyframe<T>> keyframes, final List<Segment<T>> output) {
        for (int i = 0; i < keyframes.size() - 1; ++i) {
            final Keyframe<T> keyframe = keyframes.get(i);
            final Keyframe<T> keyframe2 = keyframes.get(i + 1);
            output.add(new Segment<T>(track, keyframe, keyframe.ticks(), keyframe2, keyframe2.ticks()));
        }
    }
    
    public T sample(final long ticks) {
        final long l = this.loopTicks(ticks);
        final Segment<T> segmentAt = this.getSegmentAt(l);
        if (l <= segmentAt.fromTicks) {
            return segmentAt.fromValue;
        }
        if (l >= segmentAt.toTicks) {
            return segmentAt.toValue;
        }
        final float f = (l - segmentAt.fromTicks) / (float)(segmentAt.toTicks - segmentAt.fromTicks);
        final float f2 = segmentAt.easing.apply(f);
        return this.lerp.apply(f2, segmentAt.fromValue, segmentAt.toValue);
    }
    
    private Segment<T> getSegmentAt(final long currentTicks) {
        for (final Segment<T> segment : this.segments) {
            if (currentTicks < segment.toTicks) {
                return segment;
            }
        }
        return this.segments.getLast();
    }
    
    private long loopTicks(final long ticks) {
        return this.periodTicks.isPresent() ? Math.floorMod(ticks, this.periodTicks.get()) : ticks;
    }
    
    record Segment<T>(EasingType easing, T fromValue, int fromTicks, T toValue, int toTicks) {
        public Segment(final KeyframeTrack<T> track, final Keyframe<T> from, final int fromTicks, final Keyframe<T> to, final int toTicks) {
            this(track.easingType(), from.value(), fromTicks, to.value(), toTicks);
        }
    }
}
