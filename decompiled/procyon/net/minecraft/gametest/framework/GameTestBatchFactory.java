// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.world.level.block.Rotation;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.stream.Stream;
import com.google.common.collect.Streams;
import com.google.common.collect.Lists;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Holder;
import java.util.Collection;

public class GameTestBatchFactory
{
    private static final int MAX_TESTS_PER_BATCH = 50;
    public static final TestDecorator DIRECT;
    
    public static List<GameTestBatch> divideIntoBatches(final Collection<Holder.Reference<GameTestInstance>> instances, final TestDecorator decorator, final ServerLevel level) {
        final Map<Holder<TestEnvironmentDefinition>, List<GameTestInfo>> map = instances.stream().flatMap(instance -> decorator.decorate(instance, level)).collect((Collector<? super Object, ?, Map<Holder<TestEnvironmentDefinition>, List<GameTestInfo>>>)Collectors.groupingBy(testInfo -> testInfo.getTest().batch()));
        return map.entrySet().stream().flatMap(entry -> {
            final Holder<TestEnvironmentDefinition> holder = entry.getKey();
            final List<GameTestInfo> list = entry.getValue();
            return Streams.mapWithIndex((Stream)Lists.partition(list, 50).stream(), (gameTestInfos, index) -> toGameTestBatch(gameTestInfos, holder, (int)index));
        }).toList();
    }
    
    public static GameTestRunner.GameTestBatcher fromGameTestInfo() {
        return fromGameTestInfo(50);
    }
    
    public static GameTestRunner.GameTestBatcher fromGameTestInfo(final int maxTests) {
        return infos -> {
            final Map<Holder<TestEnvironmentDefinition>, List<GameTestInfo>> map = infos.stream().filter(Objects::nonNull).collect((Collector<? super Object, ?, Map<Holder<TestEnvironmentDefinition>, List<GameTestInfo>>>)Collectors.groupingBy(gameTestInfo -> gameTestInfo.getTest().batch()));
            return (Collection<GameTestBatch>)map.entrySet().stream().flatMap(entry -> {
                final Holder<TestEnvironmentDefinition> holder = entry.getKey();
                final List<GameTestInfo> list = entry.getValue();
                return Streams.mapWithIndex((Stream)Lists.partition(list, maxTests).stream(), (list1, l) -> toGameTestBatch((Collection<GameTestInfo>)List.copyOf((Collection<?>)list1), holder, (int)l));
            }).toList();
        };
    }
    
    public static GameTestBatch toGameTestBatch(final Collection<GameTestInfo> gameTestInfos, final Holder<TestEnvironmentDefinition> environment, final int index) {
        return new GameTestBatch(index, gameTestInfos, environment);
    }
    
    static {
        DIRECT = ((instance, level) -> Stream.of(new GameTestInfo(instance, Rotation.NONE, level, RetryOptions.noRetries())));
    }
    
    @FunctionalInterface
    public interface TestDecorator
    {
        Stream<GameTestInfo> decorate(final Holder.Reference<GameTestInstance> p0, final ServerLevel p1);
    }
}
