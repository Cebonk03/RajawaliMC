// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.google.common.annotations.VisibleForTesting;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Iterator;
import java.util.Locale;
import java.util.Collection;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import com.mojang.datafixers.util.Either;
import java.util.function.Function;
import java.util.List;
import com.google.common.collect.ImmutableList;
import java.util.stream.IntStream;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import java.util.function.Supplier;
import org.apache.commons.lang3.mutable.MutableObject;
import com.mojang.serialization.Codec;

public interface CubicSpline<C, I extends BoundedFloatFunction<C>> extends BoundedFloatFunction<C>
{
    @VisibleForDebug
    String parityString();
    
    CubicSpline<C, I> mapAll(final CoordinateVisitor<I> p0);
    
    default <C, I extends BoundedFloatFunction<C>> Codec<CubicSpline<C, I>> codec(final Codec<I> valueCodec) {
        record Point<C, I extends BoundedFloatFunction<C>>(float location, CubicSpline<C, I> value, float derivative) {}
        
        final MutableObject<Codec<CubicSpline<C, I>>> mutableObject = new MutableObject<Codec<CubicSpline<C, I>>>();
        final Codec<Point<C, I>> codec = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.fieldOf("location").forGetter(Point::location), Codec.lazyInitialized((Supplier<Codec<CubicSpline>>)mutableObject).fieldOf("value").forGetter(Point::value), Codec.FLOAT.fieldOf("derivative").forGetter(Point::derivative)).apply(instance, (location, value, derivative) -> new Point(location, value, derivative)));
        final Codec<Multipoint<C, I>> codec2 = RecordCodecBuilder.create(locations -> locations.group(valueCodec.fieldOf("coordinate").forGetter(Multipoint::coordinate), ExtraCodecs.nonEmptyList(codec.listOf()).fieldOf("points").forGetter(multipoint -> IntStream.range(0, multipoint.locations.length).mapToObj(i -> new Point(multipoint.locations()[i], multipoint.values().get(i), multipoint.derivatives()[i])).toList())).apply(locations, (coordinate, list) -> {
            final float[] floats = new float[list.size()];
            final ImmutableList.Builder<CubicSpline<C, I>> builder = ImmutableList.builder();
            final float[] floats2 = new float[list.size()];
            for (int j = 0; j < list.size(); ++j) {
                final Point<C, I> point = list.get(j);
                floats[j] = point.location();
                builder.add(point.value());
                floats2[j] = point.derivative();
            }
            return Multipoint.create((I)coordinate, floats, builder.build(), floats2);
        }));
        mutableObject.setValue(Codec.either(Codec.FLOAT, codec2).xmap(either -> either.map(Constant::new, multipoint -> multipoint), cubicSpline -> {
            App<Either.Mu<R>, L> app;
            if (cubicSpline instanceof Constant) {
                final Constant<C, I> constant = (Constant<C, I>)cubicSpline;
                app = (App<Either.Mu<R>, L>)Either.left(constant.value());
            }
            else {
                app = (App<Either.Mu<R>, L>)Either.right(cubicSpline);
            }
            return app;
        }));
        return mutableObject.get();
    }
    
    default <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> constant(final float value) {
        return new Constant<C, I>(value);
    }
    
    default <C, I extends BoundedFloatFunction<C>> Builder<C, I> builder(final I coordinate) {
        return new Builder<C, I>(coordinate);
    }
    
    default <C, I extends BoundedFloatFunction<C>> Builder<C, I> builder(final I coordinate, final BoundedFloatFunction<Float> valueTransformer) {
        return new Builder<C, I>(coordinate, valueTransformer);
    }
    
    public static final class Builder<C, I extends BoundedFloatFunction<C>>
    {
        private final I coordinate;
        private final BoundedFloatFunction<Float> valueTransformer;
        private final FloatList locations;
        private final List<CubicSpline<C, I>> values;
        private final FloatList derivatives;
        
        protected Builder(final I coordinate) {
            this(coordinate, BoundedFloatFunction.IDENTITY);
        }
        
        protected Builder(final I coordinate, final BoundedFloatFunction<Float> valueTransformer) {
            this.locations = (FloatList)new FloatArrayList();
            this.values = (List<CubicSpline<C, I>>)Lists.newArrayList();
            this.derivatives = (FloatList)new FloatArrayList();
            this.coordinate = coordinate;
            this.valueTransformer = valueTransformer;
        }
        
        public Builder<C, I> addPoint(final float location, final float value) {
            return this.addPoint(location, new Constant<C, I>(this.valueTransformer.apply(value)), 0.0f);
        }
        
        public Builder<C, I> addPoint(final float location, final float value, final float derivative) {
            return this.addPoint(location, new Constant<C, I>(this.valueTransformer.apply(value)), derivative);
        }
        
        public Builder<C, I> addPoint(final float location, final CubicSpline<C, I> value) {
            return this.addPoint(location, value, 0.0f);
        }
        
        private Builder<C, I> addPoint(final float location, final CubicSpline<C, I> value, final float derivative) {
            if (!this.locations.isEmpty() && location <= this.locations.getFloat(this.locations.size() - 1)) {
                throw new IllegalArgumentException("Please register points in ascending order");
            }
            this.locations.add(location);
            this.values.add(value);
            this.derivatives.add(derivative);
            return this;
        }
        
        public CubicSpline<C, I> build() {
            if (this.locations.isEmpty()) {
                throw new IllegalStateException("No elements added");
            }
            return (CubicSpline<C, I>)Multipoint.create(this.coordinate, this.locations.toFloatArray(), (List<CubicSpline<Object, I>>)ImmutableList.copyOf((Collection<?>)this.values), this.derivatives.toFloatArray());
        }
    }
    
    @VisibleForDebug
    record Constant<C, I extends BoundedFloatFunction<C>>(float value) implements CubicSpline<C, I> {
        @Override
        public float apply(final C value) {
            return this.value;
        }
        
        @Override
        public String parityString() {
            return String.format(Locale.ROOT, "k=%.3f", this.value);
        }
        
        @Override
        public float minValue() {
            return this.value;
        }
        
        @Override
        public float maxValue() {
            return this.value;
        }
        
        @Override
        public CubicSpline<C, I> mapAll(final CoordinateVisitor<I> visitor) {
            return this;
        }
    }
    
    @VisibleForDebug
    record Multipoint<C, I extends BoundedFloatFunction<C>>(I coordinate, float[] locations, List<CubicSpline<C, I>> values, float[] derivatives, float minValue, float maxValue) implements CubicSpline<C, I> {
        public Multipoint {
            validateSizes(locations, values, derivatives);
        }
        
        static <C, I extends BoundedFloatFunction<C>> Multipoint<C, I> create(final I coordinate, final float[] locations, final List<CubicSpline<C, I>> values, final float[] derivatives) {
            validateSizes(locations, values, derivatives);
            final int i = locations.length - 1;
            float f = Float.POSITIVE_INFINITY;
            float f2 = Float.NEGATIVE_INFINITY;
            final float f3 = coordinate.minValue();
            final float f4 = coordinate.maxValue();
            if (f3 < locations[0]) {
                final float f5 = linearExtend(f3, locations, values.get(0).minValue(), derivatives, 0);
                final float f6 = linearExtend(f3, locations, values.get(0).maxValue(), derivatives, 0);
                f = Math.min(f, Math.min(f5, f6));
                f2 = Math.max(f2, Math.max(f5, f6));
            }
            if (f4 > locations[i]) {
                final float f5 = linearExtend(f4, locations, values.get(i).minValue(), derivatives, i);
                final float f6 = linearExtend(f4, locations, values.get(i).maxValue(), derivatives, i);
                f = Math.min(f, Math.min(f5, f6));
                f2 = Math.max(f2, Math.max(f5, f6));
            }
            for (final CubicSpline<C, I> cubicSpline : values) {
                f = Math.min(f, cubicSpline.minValue());
                f2 = Math.max(f2, cubicSpline.maxValue());
            }
            for (int i2 = 0; i2 < i; ++i2) {
                final float f6 = locations[i2];
                final float f7 = locations[i2 + 1];
                final float f8 = f7 - f6;
                final CubicSpline<C, I> cubicSpline2 = values.get(i2);
                final CubicSpline<C, I> cubicSpline3 = values.get(i2 + 1);
                final float f9 = cubicSpline2.minValue();
                final float f10 = cubicSpline2.maxValue();
                final float f11 = cubicSpline3.minValue();
                final float f12 = cubicSpline3.maxValue();
                final float f13 = derivatives[i2];
                final float f14 = derivatives[i2 + 1];
                if (f13 != 0.0f || f14 != 0.0f) {
                    final float f15 = f13 * f8;
                    final float f16 = f14 * f8;
                    final float min = Math.min(f9, f11);
                    final float max = Math.max(f10, f12);
                    final float f17 = f15 - f12 + f9;
                    final float f18 = f15 - f11 + f10;
                    final float f19 = -f16 + f11 - f10;
                    final float f20 = -f16 + f12 - f9;
                    final float min2 = Math.min(f17, f19);
                    final float max2 = Math.max(f18, f20);
                    f = Math.min(f, min + 0.25f * min2);
                    f2 = Math.max(f2, max + 0.25f * max2);
                }
            }
            return new Multipoint<C, I>(coordinate, locations, values, derivatives, f, f2);
        }
        
        private static float linearExtend(final float coordinate, final float[] locations, final float value, final float[] derivatives, final int index) {
            final float f = derivatives[index];
            return (f == 0.0f) ? value : (value + f * (coordinate - locations[index]));
        }
        
        private static <C, I extends BoundedFloatFunction<C>> void validateSizes(final float[] locations, final List<CubicSpline<C, I>> values, final float[] derivatives) {
            if (locations.length != values.size() || locations.length != derivatives.length) {
                throw new IllegalArgumentException("All lengths must be equal, got: " + locations.length + " " + values.size() + " " + derivatives.length);
            }
            if (locations.length == 0) {
                throw new IllegalArgumentException("Cannot create a multipoint spline with no points");
            }
        }
        
        @Override
        public float apply(final C value) {
            final float f = this.coordinate.apply(value);
            final int i = findIntervalStart(this.locations, f);
            final int i2 = this.locations.length - 1;
            if (i < 0) {
                return linearExtend(f, this.locations, this.values.get(0).apply(value), this.derivatives, 0);
            }
            if (i == i2) {
                return linearExtend(f, this.locations, this.values.get(i2).apply(value), this.derivatives, i2);
            }
            final float f2 = this.locations[i];
            final float f3 = this.locations[i + 1];
            final float f4 = (f - f2) / (f3 - f2);
            final BoundedFloatFunction<C> boundedFloatFunction = this.values.get(i);
            final BoundedFloatFunction<C> boundedFloatFunction2 = this.values.get(i + 1);
            final float f5 = this.derivatives[i];
            final float f6 = this.derivatives[i + 1];
            final float f7 = boundedFloatFunction.apply(value);
            final float f8 = boundedFloatFunction2.apply(value);
            final float f9 = f5 * (f3 - f2) - (f8 - f7);
            final float f10 = -f6 * (f3 - f2) + (f8 - f7);
            return Mth.lerp(f4, f7, f8) + f4 * (1.0f - f4) * Mth.lerp(f4, f9, f10);
        }
        
        private static int findIntervalStart(final float[] locations, final float start) {
            return Mth.binarySearch(0, locations.length, i -> start < locations[i]) - 1;
        }
        
        @VisibleForTesting
        @Override
        public String parityString() {
            return "Spline{coordinate=" + String.valueOf(this.coordinate) + ", locations=" + this.toString(this.locations) + ", derivatives=" + this.toString(this.derivatives) + ", values=" + (String)this.values.stream().map((Function<? super Object, ?>)CubicSpline::parityString).collect((Collector<? super Object, ?, String>)Collectors.joining(", ", "[", "]"));
        }
        
        private String toString(final float[] locations) {
            return "[" + (String)IntStream.range(0, locations.length).mapToDouble(i -> locations[i]).mapToObj(d -> String.format(Locale.ROOT, "%.3f", d)).collect((Collector<? super Object, ?, String>)Collectors.joining(", "));
        }
        
        @Override
        public CubicSpline<C, I> mapAll(final CoordinateVisitor<I> visitor) {
            return (CubicSpline<C, I>)create(visitor.visit(this.coordinate), this.locations, (List<CubicSpline<Object, I>>)this.values().stream().map(cubicSpline -> cubicSpline.mapAll(visitor)).toList(), this.derivatives);
        }
    }
    
    public interface CoordinateVisitor<I>
    {
        I visit(final I p0);
    }
}
