// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import com.mojang.logging.LogUtils;
import java.util.stream.Stream;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.stream.Collector;
import net.minecraft.util.Util;
import com.google.common.collect.Lists;
import java.util.Collection;
import net.minecraft.core.Holder;
import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;

public class GameTestRunner
{
    public static final int DEFAULT_TESTS_PER_ROW = 8;
    private static final Logger LOGGER;
    final ServerLevel level;
    private final GameTestTicker testTicker;
    private final List<GameTestInfo> allTestInfos;
    private ImmutableList<GameTestBatch> batches;
    final List<GameTestBatchListener> batchListeners;
    private final List<GameTestInfo> scheduledForRerun;
    private final GameTestBatcher testBatcher;
    private boolean stopped;
    private Holder<TestEnvironmentDefinition> currentEnvironment;
    private final StructureSpawner existingStructureSpawner;
    private final StructureSpawner newStructureSpawner;
    final boolean haltOnError;
    private final boolean clearBetweenBatches;
    
    protected GameTestRunner(final GameTestBatcher testBatcher, final Collection<GameTestBatch> batches, final ServerLevel level, final GameTestTicker testTicker, final StructureSpawner existingStructureSpawner, final StructureSpawner newStructureSpawner, final boolean haltOnError, final boolean clearBetweenBatches) {
        this.batchListeners = (List<GameTestBatchListener>)Lists.newArrayList();
        this.scheduledForRerun = (List<GameTestInfo>)Lists.newArrayList();
        this.stopped = true;
        this.level = level;
        this.testTicker = testTicker;
        this.testBatcher = testBatcher;
        this.existingStructureSpawner = existingStructureSpawner;
        this.newStructureSpawner = newStructureSpawner;
        this.batches = ImmutableList.copyOf((Collection<? extends GameTestBatch>)batches);
        this.haltOnError = haltOnError;
        this.clearBetweenBatches = clearBetweenBatches;
        this.allTestInfos = this.batches.stream().flatMap(gameTestBatch -> gameTestBatch.gameTestInfos().stream()).collect((Collector<? super Object, ?, List<GameTestInfo>>)Util.toMutableList());
        testTicker.setRunner(this);
        this.allTestInfos.forEach(gameTestInfo -> gameTestInfo.addListener(new ReportGameListener()));
    }
    
    public List<GameTestInfo> getTestInfos() {
        return this.allTestInfos;
    }
    
    public void start() {
        this.stopped = false;
        this.runBatch(0);
    }
    
    public void stop() {
        this.stopped = true;
        if (this.currentEnvironment != null) {
            this.endCurrentEnvironment();
        }
    }
    
    public void rerunTest(final GameTestInfo test) {
        final GameTestInfo gameTestInfo = test.copyReset();
        test.getListeners().forEach(gameTestListener -> gameTestListener.testAddedForRerun(test, gameTestInfo, this));
        this.allTestInfos.add(gameTestInfo);
        this.scheduledForRerun.add(gameTestInfo);
        if (this.stopped) {
            this.runScheduledRerunTests();
        }
    }
    
    void runBatch(final int index) {
        if (index >= this.batches.size()) {
            this.endCurrentEnvironment();
            this.runScheduledRerunTests();
        }
        else {
            if (index > 0 && this.clearBetweenBatches) {
                final GameTestBatch gameTestBatch = this.batches.get(index - 1);
                gameTestBatch.gameTestInfos().forEach(gameTestInfo -> {
                    final TestInstanceBlockEntity testInstanceBlockEntity = gameTestInfo.getTestInstanceBlockEntity();
                    StructureUtils.clearSpaceForStructure(testInstanceBlockEntity.getStructureBoundingBox(), this.level);
                    this.level.destroyBlock(testInstanceBlockEntity.getBlockPos(), false);
                    return;
                });
            }
            final GameTestBatch gameTestBatch = this.batches.get(index);
            this.existingStructureSpawner.onBatchStart(this.level);
            this.newStructureSpawner.onBatchStart(this.level);
            final Collection<GameTestInfo> collection = this.createStructuresForBatch(gameTestBatch.gameTestInfos());
            GameTestRunner.LOGGER.info("Running test environment '{}' batch {} ({} tests)...", gameTestBatch.environment().getRegisteredName(), gameTestBatch.index(), collection.size());
            this.endCurrentEnvironment();
            this.currentEnvironment = gameTestBatch.environment();
            this.currentEnvironment.value().setup(this.level);
            this.batchListeners.forEach(gameTestBatchListener -> gameTestBatchListener.testBatchStarting(gameTestBatch));
            final MultipleTestTracker multipleTestTracker = new MultipleTestTracker();
            final Collection<GameTestInfo> collection2 = collection;
            final MultipleTestTracker obj = multipleTestTracker;
            Objects.requireNonNull(obj);
            collection2.forEach(obj::addTestToTrack);
            multipleTestTracker.addListener(new GameTestListener() {
                private void testCompleted(final GameTestInfo testInfo) {
                    testInfo.getTestInstanceBlockEntity().removeBarriers();
                    if (multipleTestTracker.isDone()) {
                        GameTestRunner.this.batchListeners.forEach(gameTestBatchListener -> {
                            final Object val$gameTestBatch = gameTestBatch;
                            gameTestBatchListener.testBatchFinished(gameTestBatch);
                            return;
                        });
                        final LongSet set = (LongSet)new LongArraySet(GameTestRunner.this.level.getForceLoadedChunks());
                        set.forEach(l -> GameTestRunner.this.level.setChunkForced(ChunkPos.getX(l), ChunkPos.getZ(l), false));
                        GameTestRunner.this.runBatch(index + 1);
                    }
                }
                
                @Override
                public void testStructureLoaded(final GameTestInfo testInfo) {
                }
                
                @Override
                public void testPassed(final GameTestInfo test, final GameTestRunner runner) {
                    this.testCompleted(test);
                }
                
                @Override
                public void testFailed(final GameTestInfo test, final GameTestRunner runner) {
                    if (GameTestRunner.this.haltOnError) {
                        GameTestRunner.this.endCurrentEnvironment();
                        final LongSet set = (LongSet)new LongArraySet(GameTestRunner.this.level.getForceLoadedChunks());
                        set.forEach(l -> GameTestRunner.this.level.setChunkForced(ChunkPos.getX(l), ChunkPos.getZ(l), false));
                        GameTestTicker.SINGLETON.clear();
                        test.getTestInstanceBlockEntity().removeBarriers();
                    }
                    else {
                        this.testCompleted(test);
                    }
                }
                
                @Override
                public void testAddedForRerun(final GameTestInfo oldTest, final GameTestInfo newTest, final GameTestRunner runner) {
                }
            });
            final Collection<GameTestInfo> collection3 = collection;
            final GameTestTicker testTicker = this.testTicker;
            Objects.requireNonNull(testTicker);
            collection3.forEach(testTicker::add);
        }
    }
    
    void endCurrentEnvironment() {
        if (this.currentEnvironment != null) {
            this.currentEnvironment.value().teardown(this.level);
            this.currentEnvironment = null;
        }
    }
    
    private void runScheduledRerunTests() {
        if (!this.scheduledForRerun.isEmpty()) {
            GameTestRunner.LOGGER.info("Starting re-run of tests: {}", this.scheduledForRerun.stream().map(gameTestInfo -> gameTestInfo.id().toString()).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
            this.batches = ImmutableList.copyOf((Collection<? extends GameTestBatch>)this.testBatcher.batch(this.scheduledForRerun));
            this.scheduledForRerun.clear();
            this.stopped = false;
            this.runBatch(0);
        }
        else {
            this.batches = ImmutableList.of();
            this.stopped = true;
        }
    }
    
    public void addListener(final GameTestBatchListener listener) {
        this.batchListeners.add(listener);
    }
    
    private Collection<GameTestInfo> createStructuresForBatch(final Collection<GameTestInfo> batch) {
        return (Collection<GameTestInfo>)batch.stream().map((Function<? super GameTestInfo, ?>)this::spawn).flatMap((Function<? super Object, ? extends Stream<?>>)Optional::stream).toList();
    }
    
    private Optional<GameTestInfo> spawn(final GameTestInfo test) {
        return (test.getTestBlockPos() == null) ? this.newStructureSpawner.spawnStructure(test) : this.existingStructureSpawner.spawnStructure(test);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public static class Builder
    {
        private final ServerLevel level;
        private final GameTestTicker testTicker;
        private GameTestBatcher batcher;
        private StructureSpawner existingStructureSpawner;
        private StructureSpawner newStructureSpawner;
        private final Collection<GameTestBatch> batches;
        private boolean haltOnError;
        private boolean clearBetweenBatches;
        
        private Builder(final Collection<GameTestBatch> batches, final ServerLevel level) {
            this.testTicker = GameTestTicker.SINGLETON;
            this.batcher = GameTestBatchFactory.fromGameTestInfo();
            this.existingStructureSpawner = StructureSpawner.IN_PLACE;
            this.newStructureSpawner = StructureSpawner.NOT_SET;
            this.haltOnError = false;
            this.clearBetweenBatches = false;
            this.batches = batches;
            this.level = level;
        }
        
        public static Builder fromBatches(final Collection<GameTestBatch> batches, final ServerLevel level) {
            return new Builder(batches, level);
        }
        
        public static Builder fromInfo(final Collection<GameTestInfo> infos, final ServerLevel level) {
            return fromBatches(GameTestBatchFactory.fromGameTestInfo().batch(infos), level);
        }
        
        public Builder haltOnError() {
            this.haltOnError = true;
            return this;
        }
        
        public Builder clearBetweenBatches() {
            this.clearBetweenBatches = true;
            return this;
        }
        
        public Builder newStructureSpawner(final StructureSpawner newStructureSpawner) {
            this.newStructureSpawner = newStructureSpawner;
            return this;
        }
        
        public Builder existingStructureSpawner(final StructureGridSpawner existingStructureSpawner) {
            this.existingStructureSpawner = existingStructureSpawner;
            return this;
        }
        
        public Builder batcher(final GameTestBatcher batcher) {
            this.batcher = batcher;
            return this;
        }
        
        public GameTestRunner build() {
            return new GameTestRunner(this.batcher, this.batches, this.level, this.testTicker, this.existingStructureSpawner, this.newStructureSpawner, this.haltOnError, this.clearBetweenBatches);
        }
    }
    
    public interface StructureSpawner
    {
        public static final StructureSpawner IN_PLACE = gameTestInfo -> Optional.ofNullable(gameTestInfo.prepareTestStructure()).map(gameTestInfo1 -> gameTestInfo1.startExecution(1));
        public static final StructureSpawner NOT_SET = gameTestInfo -> Optional.empty();
        
        Optional<GameTestInfo> spawnStructure(final GameTestInfo p0);
        
        default void onBatchStart(final ServerLevel level) {
        }
    }
    
    public interface GameTestBatcher
    {
        Collection<GameTestBatch> batch(final Collection<GameTestInfo> p0);
    }
}
