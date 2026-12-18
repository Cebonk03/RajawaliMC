// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import net.minecraft.core.QuartPos;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Collector;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.ArrayList;
import com.mojang.datafixers.util.Function7;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.Mth;
import java.util.Iterator;
import java.util.function.Function;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.MapCodec;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.DataResult;
import java.util.Locale;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.DensityFunction;
import java.util.List;
import net.minecraft.world.level.levelgen.DensityFunctions;
import com.google.common.annotations.VisibleForTesting;

public class Climate
{
    private static final boolean DEBUG_SLOW_BIOME_SEARCH = false;
    private static final float QUANTIZATION_FACTOR = 10000.0f;
    @VisibleForTesting
    protected static final int PARAMETER_COUNT = 7;
    
    public static TargetPoint target(final float temperature, final float humidity, final float continentalness, final float erosion, final float depth, final float weirdness) {
        return new TargetPoint(quantizeCoord(temperature), quantizeCoord(humidity), quantizeCoord(continentalness), quantizeCoord(erosion), quantizeCoord(depth), quantizeCoord(weirdness));
    }
    
    public static ParameterPoint parameters(final float temperature, final float humidity, final float continentalness, final float erosion, final float depth, final float weirdness, final float offset) {
        return new ParameterPoint(Parameter.point(temperature), Parameter.point(humidity), Parameter.point(continentalness), Parameter.point(erosion), Parameter.point(depth), Parameter.point(weirdness), quantizeCoord(offset));
    }
    
    public static ParameterPoint parameters(final Parameter temperature, final Parameter humidity, final Parameter continentalness, final Parameter erosion, final Parameter depth, final Parameter weirdness, final float offset) {
        return new ParameterPoint(temperature, humidity, continentalness, erosion, depth, weirdness, quantizeCoord(offset));
    }
    
    public static long quantizeCoord(final float coord) {
        return (long)(coord * 10000.0f);
    }
    
    public static float unquantizeCoord(final long coord) {
        return coord / 10000.0f;
    }
    
    public static Sampler empty() {
        final DensityFunction densityFunction = DensityFunctions.zero();
        return new Sampler(densityFunction, densityFunction, densityFunction, densityFunction, densityFunction, densityFunction, List.of());
    }
    
    public static BlockPos findSpawnPosition(final List<ParameterPoint> points, final Sampler sampler) {
        return new SpawnFinder(points, sampler).result.location();
    }
    
    record Parameter(long min, long max) {
        public static final Codec<Parameter> CODEC;
        
        public static Parameter point(final float value) {
            return span(value, value);
        }
        
        public static Parameter span(final float min, final float max) {
            if (min > max) {
                throw new IllegalArgumentException("min > max: " + min + " " + max);
            }
            return new Parameter(Climate.quantizeCoord(min), Climate.quantizeCoord(max));
        }
        
        public static Parameter span(final Parameter min, final Parameter max) {
            if (min.min() > max.max()) {
                throw new IllegalArgumentException("min > max: " + String.valueOf(min) + " " + String.valueOf(max));
            }
            return new Parameter(min.min(), max.max());
        }
        
        @Override
        public String toString() {
            return (this.min == this.max) ? String.format(Locale.ROOT, "%d", this.min) : String.format(Locale.ROOT, "[%d-%d]", this.min, this.max);
        }
        
        public long distance(final long pointValue) {
            final long l = pointValue - this.max;
            final long l2 = this.min - pointValue;
            return (l > 0L) ? l : Math.max(l2, 0L);
        }
        
        public long distance(final Parameter parameter) {
            final long l = parameter.min() - this.max;
            final long l2 = this.min - parameter.max();
            return (l > 0L) ? l : Math.max(l2, 0L);
        }
        
        public Parameter span(final Parameter param) {
            return (param == null) ? this : new Parameter(Math.min(this.min, param.min()), Math.max(this.max, param.max()));
        }
        
        static {
            CODEC = ExtraCodecs.intervalCodec(Codec.floatRange(-2.0f, 2.0f), "min", "max", (min, max) -> {
                Object o3;
                if (min.compareTo(max) > 0) {
                    o3 = DataResult.error(() -> "Cannon construct interval, min > max (" + min + " > " + max);
                }
                else {
                    o3 = DataResult.success(new Parameter(Climate.quantizeCoord(min), Climate.quantizeCoord(max)));
                }
                return o3;
            }, climateParameter -> Climate.unquantizeCoord(climateParameter.min()), climateParameter -> Climate.unquantizeCoord(climateParameter.max()));
        }
    }
    
    public static class ParameterList<T>
    {
        private final List<Pair<ParameterPoint, T>> values;
        private final RTree<T> index;
        
        public static <T> Codec<ParameterList<T>> codec(final MapCodec<T> codec) {
            return ExtraCodecs.nonEmptyList((Codec<List<Object>>)RecordCodecBuilder.create(instance -> instance.group(ParameterPoint.CODEC.fieldOf("parameters").forGetter(Pair::getFirst), codec.forGetter(Pair::getSecond)).apply(instance, Pair::of)).listOf()).xmap((Function<? super List<Object>, ? extends ParameterList<T>>)ParameterList::new, (Function<? super ParameterList<T>, ? extends List<Object>>)ParameterList::values);
        }
        
        public ParameterList(final List<Pair<ParameterPoint, T>> values) {
            this.values = values;
            this.index = RTree.create(values);
        }
        
        public List<Pair<ParameterPoint, T>> values() {
            return this.values;
        }
        
        public T findValue(final TargetPoint targetPoint) {
            return this.findValueIndex(targetPoint);
        }
        
        @VisibleForTesting
        public T findValueBruteForce(final TargetPoint targetPoint) {
            final Iterator<Pair<ParameterPoint, T>> iterator = this.values().iterator();
            final Pair<ParameterPoint, T> pair = iterator.next();
            long l = pair.getFirst().fitness(targetPoint);
            T second = pair.getSecond();
            while (iterator.hasNext()) {
                final Pair<ParameterPoint, T> pair2 = iterator.next();
                final long l2 = pair2.getFirst().fitness(targetPoint);
                if (l2 < l) {
                    l = l2;
                    second = pair2.getSecond();
                }
            }
            return second;
        }
        
        public T findValueIndex(final TargetPoint targetPoint) {
            return this.findValueIndex(targetPoint, RTree.Node::distance);
        }
        
        protected T findValueIndex(final TargetPoint targetPoint, final DistanceMetric<T> distanceMetric) {
            return this.index.search(targetPoint, distanceMetric);
        }
    }
    
    record ParameterPoint(Parameter temperature, Parameter humidity, Parameter continentalness, Parameter erosion, Parameter depth, Parameter weirdness, long offset) {
        public static final Codec<ParameterPoint> CODEC;
        
        long fitness(final TargetPoint point) {
            return Mth.square(this.temperature.distance(point.temperature)) + Mth.square(this.humidity.distance(point.humidity)) + Mth.square(this.continentalness.distance(point.continentalness)) + Mth.square(this.erosion.distance(point.erosion)) + Mth.square(this.depth.distance(point.depth)) + Mth.square(this.weirdness.distance(point.weirdness)) + Mth.square(this.offset);
        }
        
        protected List<Parameter> parameterSpace() {
            return ImmutableList.of(this.temperature, this.humidity, this.continentalness, this.erosion, this.depth, this.weirdness, new Parameter(this.offset, this.offset));
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Parameter.CODEC.fieldOf("temperature").forGetter(point -> point.temperature), Parameter.CODEC.fieldOf("humidity").forGetter(point -> point.humidity), Parameter.CODEC.fieldOf("continentalness").forGetter(point -> point.continentalness), Parameter.CODEC.fieldOf("erosion").forGetter(point -> point.erosion), Parameter.CODEC.fieldOf("depth").forGetter(point -> point.depth), Parameter.CODEC.fieldOf("weirdness").forGetter(point -> point.weirdness), Codec.floatRange(0.0f, 1.0f).fieldOf("offset").xmap((Function<? super Float, ? extends Long>)Climate::quantizeCoord, (Function<? super Long, ? extends Float>)Climate::unquantizeCoord).forGetter(point -> point.offset)).apply(instance, ParameterPoint::new));
        }
    }
    
    protected static final class RTree<T>
    {
        private static final int CHILDREN_PER_NODE = 6;
        private final Node<T> root;
        private final ThreadLocal<Leaf<T>> lastResult;
        
        private RTree(final Node<T> root) {
            this.lastResult = new ThreadLocal<Leaf<T>>();
            this.root = root;
        }
        
        public static <T> RTree<T> create(final List<Pair<ParameterPoint, T>> nodes) {
            if (nodes.isEmpty()) {
                throw new IllegalArgumentException("Need at least one value to build the search tree.");
            }
            final int size = ((ParameterPoint)nodes.get(0).getFirst()).parameterSpace().size();
            if (size != 7) {
                throw new IllegalStateException("Expecting parameter space to be 7, got " + size);
            }
            final List<Leaf<T>> list = nodes.stream().map(node -> new Leaf(node.getFirst(), node.getSecond())).collect((Collector<? super Object, ?, List<Leaf<T>>>)Collectors.toCollection((Supplier<R>)ArrayList::new));
            return new RTree<T>(build(size, (List<? extends Node<T>>)list));
        }
        
        private static <T> Node<T> build(final int paramSpaceSize, final List<? extends Node<T>> children) {
            if (children.isEmpty()) {
                throw new IllegalStateException("Need at least one child to build a node");
            }
            if (children.size() == 1) {
                return (Node)children.get(0);
            }
            if (children.size() <= 6) {
                children.sort(Comparator.comparingLong(child -> {
                    long l3 = 0L;
                    for (int i3 = 0; i3 < paramSpaceSize; ++i3) {
                        final Parameter parameter = child.parameterSpace[i3];
                        l3 += Math.abs((parameter.min() + parameter.max()) / 2L);
                    }
                    return l3;
                }));
                return new SubTree<T>(children);
            }
            long l = Long.MAX_VALUE;
            int i = -1;
            List<SubTree<T>> list = null;
            for (int i2 = 0; i2 < paramSpaceSize; ++i2) {
                sort((List<? extends Node<Object>>)children, paramSpaceSize, i2, false);
                final List<SubTree<T>> list2 = bucketize(children);
                long l2 = 0L;
                for (final SubTree<T> subTree : list2) {
                    l2 += cost(subTree.parameterSpace);
                }
                if (l > l2) {
                    l = l2;
                    i = i2;
                    list = list2;
                }
            }
            sort((List<? extends Node<Object>>)list, paramSpaceSize, i, true);
            return new SubTree<T>((List<? extends Node<T>>)list.stream().map(subTree1 -> build(paramSpaceSize, (List<? extends Node<Object>>)Arrays.asList((Node<T>[])subTree1.children))).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()));
        }
        
        private static <T> void sort(final List<? extends Node<T>> children, final int paramSpaceSize, final int size, final boolean absolute) {
            Comparator<Node<T>> comparator = comparator(size, absolute);
            for (int i = 1; i < paramSpaceSize; ++i) {
                comparator = comparator.thenComparing((Comparator<? super Node<T>>)comparator((size + i) % paramSpaceSize, absolute));
            }
            children.sort(comparator);
        }
        
        private static <T> Comparator<Node<T>> comparator(final int size, final boolean absolute) {
            return Comparator.comparingLong(node -> {
                final Parameter parameter = node.parameterSpace[size];
                final long l = (parameter.min() + parameter.max()) / 2L;
                return absolute ? Math.abs(l) : l;
            });
        }
        
        private static <T> List<SubTree<T>> bucketize(final List<? extends Node<T>> nodes) {
            final List<SubTree<T>> list = (List<SubTree<T>>)Lists.newArrayList();
            List<Node<T>> list2 = (List<Node<T>>)Lists.newArrayList();
            final int i = (int)Math.pow(6.0, Math.floor(Math.log(nodes.size() - 0.01) / Math.log(6.0)));
            for (final Node<T> node : nodes) {
                list2.add(node);
                if (list2.size() >= i) {
                    list.add(new SubTree<T>(list2));
                    list2 = (List<Node<T>>)Lists.newArrayList();
                }
            }
            if (!list2.isEmpty()) {
                list.add(new SubTree<T>(list2));
            }
            return list;
        }
        
        private static long cost(final Parameter[] parameters) {
            long l = 0L;
            for (final Parameter parameter : parameters) {
                l += Math.abs(parameter.max() - parameter.min());
            }
            return l;
        }
        
        static <T> List<Parameter> buildParameterSpace(final List<? extends Node<T>> children) {
            if (children.isEmpty()) {
                throw new IllegalArgumentException("SubTree needs at least one child");
            }
            final int i = 7;
            final List<Parameter> list = (List<Parameter>)Lists.newArrayList();
            for (int i2 = 0; i2 < 7; ++i2) {
                list.add(null);
            }
            for (final Node<T> node : children) {
                for (int i3 = 0; i3 < 7; ++i3) {
                    list.set(i3, node.parameterSpace[i3].span(list.get(i3)));
                }
            }
            return list;
        }
        
        public T search(final TargetPoint targetPoint, final DistanceMetric<T> distanceMetric) {
            final long[] longs = targetPoint.toParameterArray();
            final Leaf<T> leaf = this.root.search(longs, this.lastResult.get(), distanceMetric);
            this.lastResult.set(leaf);
            return leaf.value;
        }
        
        static final class Leaf<T> extends Node<T>
        {
            final T value;
            
            Leaf(final ParameterPoint parameters, final T value) {
                super(parameters.parameterSpace());
                this.value = value;
            }
            
            @Override
            protected Leaf<T> search(final long[] searchedValues, final Leaf<T> leaf, final DistanceMetric<T> metric) {
                return this;
            }
        }
        
        abstract static class Node<T>
        {
            protected final Parameter[] parameterSpace;
            
            protected Node(final List<Parameter> parameters) {
                this.parameterSpace = parameters.toArray(new Parameter[0]);
            }
            
            protected abstract Leaf<T> search(final long[] p0, final Leaf<T> p1, final DistanceMetric<T> p2);
            
            protected long distance(final long[] values) {
                long l = 0L;
                for (int i = 0; i < 7; ++i) {
                    l += Mth.square(this.parameterSpace[i].distance(values[i]));
                }
                return l;
            }
            
            @Override
            public String toString() {
                return Arrays.toString(this.parameterSpace);
            }
        }
        
        static final class SubTree<T> extends Node<T>
        {
            final Node<T>[] children;
            
            protected SubTree(final List<? extends Node<T>> parameters) {
                this(RTree.buildParameterSpace((List<? extends Node<Object>>)parameters), parameters);
            }
            
            protected SubTree(final List<Parameter> parameters, final List<? extends Node<T>> children) {
                super(parameters);
                this.children = children.toArray(new Node[0]);
            }
            
            @Override
            protected Leaf<T> search(final long[] searchedValues, final Leaf<T> leaf, final DistanceMetric<T> metric) {
                long l = (leaf == null) ? Long.MAX_VALUE : metric.distance(leaf, searchedValues);
                Leaf<T> leaf2 = leaf;
                for (final Node<T> node : this.children) {
                    final long l2 = metric.distance(node, searchedValues);
                    if (l > l2) {
                        final Leaf<T> leaf3 = node.search(searchedValues, leaf2, metric);
                        final long l3 = (node == leaf3) ? l2 : metric.distance(leaf3, searchedValues);
                        if (l > l3) {
                            l = l3;
                            leaf2 = leaf3;
                        }
                    }
                }
                return leaf2;
            }
        }
    }
    
    record Sampler(DensityFunction temperature, DensityFunction humidity, DensityFunction continentalness, DensityFunction erosion, DensityFunction depth, DensityFunction weirdness, List<ParameterPoint> spawnTarget) {
        public TargetPoint sample(final int x, final int y, final int z) {
            final int blockPosX = QuartPos.toBlock(x);
            final int blockPosY = QuartPos.toBlock(y);
            final int blockPosZ = QuartPos.toBlock(z);
            final DensityFunction.SinglePointContext singlePointContext = new DensityFunction.SinglePointContext(blockPosX, blockPosY, blockPosZ);
            return Climate.target((float)this.temperature.compute(singlePointContext), (float)this.humidity.compute(singlePointContext), (float)this.continentalness.compute(singlePointContext), (float)this.erosion.compute(singlePointContext), (float)this.depth.compute(singlePointContext), (float)this.weirdness.compute(singlePointContext));
        }
        
        public BlockPos findSpawnPosition() {
            return this.spawnTarget.isEmpty() ? BlockPos.ZERO : Climate.findSpawnPosition(this.spawnTarget, this);
        }
    }
    
    static class SpawnFinder
    {
        private static final long MAX_RADIUS = 2048L;
        Result result;
        
        SpawnFinder(final List<ParameterPoint> points, final Sampler sampler) {
            this.result = getSpawnPositionAndFitness(points, sampler, 0, 0);
            this.radialSearch(points, sampler, 2048.0f, 512.0f);
            this.radialSearch(points, sampler, 512.0f, 32.0f);
        }
        
        private void radialSearch(final List<ParameterPoint> point, final Sampler sampler, final float max, final float min) {
            float f = 0.0f;
            float f2 = min;
            final BlockPos blockPos = this.result.location();
            while (f2 <= max) {
                final int i = blockPos.getX() + (int)(Math.sin(f) * f2);
                final int i2 = blockPos.getZ() + (int)(Math.cos(f) * f2);
                final Result spawnPositionAndFitness = getSpawnPositionAndFitness(point, sampler, i, i2);
                if (spawnPositionAndFitness.fitness() < this.result.fitness()) {
                    this.result = spawnPositionAndFitness;
                }
                f += min / f2;
                if (f > 6.283185307179586) {
                    f = 0.0f;
                    f2 += min;
                }
            }
        }
        
        private static Result getSpawnPositionAndFitness(final List<ParameterPoint> points, final Sampler sampler, final int x, final int z) {
            final TargetPoint targetPoint = sampler.sample(QuartPos.fromBlock(x), 0, QuartPos.fromBlock(z));
            final TargetPoint targetPoint2 = new TargetPoint(targetPoint.temperature(), targetPoint.humidity(), targetPoint.continentalness(), targetPoint.erosion(), 0L, targetPoint.weirdness());
            long l = Long.MAX_VALUE;
            for (final ParameterPoint parameterPoint : points) {
                l = Math.min(l, parameterPoint.fitness(targetPoint2));
            }
            final long l2 = Mth.square((long)x) + Mth.square((long)z);
            final long l3 = l * Mth.square(2048L) + l2;
            return new Result(new BlockPos(x, 0, z), l3);
        }
        
        record Result(BlockPos location, long fitness) {}
    }
    
    record TargetPoint(long temperature, long humidity, long continentalness, long erosion, long depth, long weirdness) {
        @VisibleForTesting
        protected long[] toParameterArray() {
            return new long[] { this.temperature, this.humidity, this.continentalness, this.erosion, this.depth, this.weirdness, 0L };
        }
    }
    
    interface DistanceMetric<T>
    {
        long distance(final RTree.Node<T> p0, final long[] p1);
    }
}
