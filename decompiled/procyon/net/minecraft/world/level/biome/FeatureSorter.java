// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import net.minecraft.util.Util;
import java.util.function.ToIntFunction;
import java.util.ListIterator;
import java.util.Iterator;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import com.google.common.collect.ImmutableList;
import java.util.Collections;
import java.util.Collection;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.util.Graph;
import java.util.Objects;
import java.util.TreeSet;
import net.minecraft.core.Holder;
import com.google.common.collect.Lists;
import java.util.Set;
import java.util.TreeMap;
import java.util.Comparator;
import org.apache.commons.lang3.mutable.MutableInt;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.HolderSet;
import java.util.function.Function;
import java.util.List;

public class FeatureSorter
{
    public static <T> List<StepFeatureData> buildFeaturesPerStep(final List<T> featureSetSources, final Function<T, List<HolderSet<PlacedFeature>>> toFeatureSetFunction, final boolean notRecursiveFlag) {
        final Object2IntMap<PlacedFeature> map = new Object2IntOpenHashMap<PlacedFeature>();
        final MutableInt mutableInt = new MutableInt(0);
        record FeatureData(int featureIndex, int step, PlacedFeature feature) {}
        final Comparator<FeatureData> comparator = Comparator.comparingInt(FeatureData::step).thenComparingInt(FeatureData::featureIndex);
        final Map<FeatureData, Set<FeatureData>> map2 = new TreeMap<FeatureData, Set<FeatureData>>(comparator);
        int i = 0;
        int i2 = 0;
        for (final T object : featureSetSources) {
            final List<FeatureData> list = (List<FeatureData>)Lists.newArrayList();
            final List<HolderSet<PlacedFeature>> list2 = toFeatureSetFunction.apply(object);
            i = Math.max(i, list2.size());
            for (i2 = 0; i2 < list2.size(); ++i2) {
                for (final Holder<PlacedFeature> holder : list2.get(i2)) {
                    final PlacedFeature placedFeature = holder.value();
                    list.add(new FeatureData(map.computeIfAbsent(placedFeature, key -> mutableInt.getAndIncrement()), i2, placedFeature));
                }
            }
            for (i2 = 0; i2 < list.size(); ++i2) {
                final Set<FeatureData> set = map2.computeIfAbsent((FeatureData)list.get(i2), key -> new TreeSet(comparator));
                if (i2 < list.size() - 1) {
                    set.add(list.get(i2 + 1));
                }
            }
        }
        final Set<FeatureData> set2 = new TreeSet<FeatureData>(comparator);
        final Set<FeatureData> set3 = new TreeSet<FeatureData>(comparator);
        final List<FeatureData> list = (List<FeatureData>)Lists.newArrayList();
        for (final FeatureData featureData : map2.keySet()) {
            if (!set3.isEmpty()) {
                throw new IllegalStateException("You somehow broke the universe; DFS bork (iteration finished with non-empty in-progress vertex set");
            }
            if (set2.contains(featureData)) {
                continue;
            }
            final Map<FeatureData, Set<FeatureData>> graph = map2;
            final Set<FeatureData> nonCyclicalNodes = set2;
            final Set<FeatureData> pathSet = set3;
            final List<FeatureData> obj = list;
            Objects.requireNonNull(obj);
            if (!Graph.depthFirstSearch(graph, nonCyclicalNodes, pathSet, (Consumer<FeatureData>)obj::add, featureData)) {
                continue;
            }
            if (!notRecursiveFlag) {
                throw new IllegalStateException("Feature order cycle found");
            }
            final List<T> list3 = new ArrayList<T>((Collection<? extends T>)featureSetSources);
            int size;
            do {
                size = list3.size();
                final ListIterator<T> listIterator = list3.listIterator();
                while (listIterator.hasNext()) {
                    final T object2 = listIterator.next();
                    listIterator.remove();
                    try {
                        buildFeaturesPerStep((List<Object>)list3, (Function<Object, List<HolderSet<PlacedFeature>>>)toFeatureSetFunction, false);
                    }
                    catch (final IllegalStateException var18) {
                        continue;
                    }
                    listIterator.add(object2);
                }
            } while (size != list3.size());
            throw new IllegalStateException("Feature order cycle found, involved sources: " + String.valueOf(list3));
        }
        Collections.reverse(list);
        final ImmutableList.Builder<StepFeatureData> builder = ImmutableList.builder();
        for (int i1x = 0; i1x < i; ++i1x) {
            final int i3 = i1x;
            final List<PlacedFeature> list4 = list.stream().filter(featureData1 -> featureData1.step() == i2).map((Function<? super Object, ?>)FeatureData::feature).collect((Collector<? super Object, ?, List<PlacedFeature>>)Collectors.toList());
            builder.add(new StepFeatureData(list4));
        }
        return builder.build();
    }
    
    record StepFeatureData(List<PlacedFeature> features, ToIntFunction<PlacedFeature> indexMapping) {
        StepFeatureData(final List<PlacedFeature> features) {
            this(features, Util.createIndexIdentityLookup(features));
        }
    }
}
