// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import java.util.List;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import java.util.concurrent.TimeUnit;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.resources.Identifier;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.stream.Stream;
import net.minecraft.world.level.ChunkPos;
import java.util.function.Predicate;
import java.util.Objects;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.network.chat.Component;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import com.google.common.collect.Lists;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.block.Rotation;
import com.google.common.base.Stopwatch;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import java.util.Collection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;

public class GameTestInfo
{
    private final Holder.Reference<GameTestInstance> test;
    private BlockPos testBlockPos;
    private final ServerLevel level;
    private final Collection<GameTestListener> listeners;
    private final int timeoutTicks;
    private final Collection<GameTestSequence> sequences;
    private final Object2LongMap<Runnable> runAtTickTimeMap;
    private boolean placedStructure;
    private boolean chunksLoaded;
    private int tickCount;
    private boolean started;
    private final RetryOptions retryOptions;
    private final Stopwatch timer;
    private boolean done;
    private final Rotation extraRotation;
    private GameTestException error;
    private TestInstanceBlockEntity testInstanceBlockEntity;
    
    public GameTestInfo(final Holder.Reference<GameTestInstance> test, final Rotation extraRotation, final ServerLevel level, final RetryOptions retryOptions) {
        this.listeners = (Collection<GameTestListener>)Lists.newArrayList();
        this.sequences = (Collection<GameTestSequence>)Lists.newCopyOnWriteArrayList();
        this.runAtTickTimeMap = (Object2LongMap<Runnable>)new Object2LongOpenHashMap();
        this.timer = Stopwatch.createUnstarted();
        this.test = test;
        this.level = level;
        this.retryOptions = retryOptions;
        this.timeoutTicks = test.value().maxTicks();
        this.extraRotation = extraRotation;
    }
    
    public void setTestBlockPos(final BlockPos testBlockPos) {
        this.testBlockPos = testBlockPos;
    }
    
    public GameTestInfo startExecution(final int delay) {
        this.tickCount = -(this.test.value().setupTicks() + delay + 1);
        return this;
    }
    
    public void placeStructure() {
        if (!this.placedStructure) {
            final TestInstanceBlockEntity testInstanceBlockEntity = this.getTestInstanceBlockEntity();
            if (!testInstanceBlockEntity.placeStructure()) {
                this.fail(Component.translatable("test.error.structure.failure", testInstanceBlockEntity.getTestName().getString()));
            }
            this.placedStructure = true;
            testInstanceBlockEntity.encaseStructure();
            final BoundingBox structureBoundingBox = testInstanceBlockEntity.getStructureBoundingBox();
            this.level.getBlockTicks().clearArea(structureBoundingBox);
            this.level.clearBlockEvents(structureBoundingBox);
            this.listeners.forEach(listener -> listener.testStructureLoaded(this));
        }
    }
    
    public void tick(final GameTestRunner runner) {
        if (!this.isDone()) {
            if (!this.placedStructure) {
                this.fail(Component.translatable("test.error.ticking_without_structure"));
            }
            if (this.testInstanceBlockEntity == null) {
                this.fail(Component.translatable("test.error.missing_block_entity"));
            }
            if (this.error != null) {
                this.finish();
            }
            if (!this.chunksLoaded) {
                final Stream<ChunkPos> intersectingChunks = this.testInstanceBlockEntity.getStructureBoundingBox().intersectingChunks();
                final ServerLevel level = this.level;
                Objects.requireNonNull(level);
                if (!intersectingChunks.allMatch(level::areEntitiesActuallyLoadedAndTicking)) {
                    return;
                }
            }
            this.chunksLoaded = true;
            this.tickInternal();
            if (this.isDone()) {
                if (this.error != null) {
                    this.listeners.forEach(listener -> listener.testFailed(this, runner));
                }
                else {
                    this.listeners.forEach(listener -> listener.testPassed(this, runner));
                }
            }
        }
    }
    
    private void tickInternal() {
        ++this.tickCount;
        if (this.tickCount >= 0) {
            if (!this.started) {
                this.startTest();
            }
            final ObjectIterator<Object2LongMap.Entry<Runnable>> objectIterator = this.runAtTickTimeMap.object2LongEntrySet().iterator();
            while (objectIterator.hasNext()) {
                final Object2LongMap.Entry<Runnable> entry = (Object2LongMap.Entry<Runnable>)objectIterator.next();
                if (entry.getLongValue() <= this.tickCount) {
                    try {
                        ((Runnable)entry.getKey()).run();
                    }
                    catch (final GameTestException var4) {
                        this.fail(var4);
                    }
                    catch (final Exception var5) {
                        this.fail(new UnknownGameTestException(var5));
                    }
                    objectIterator.remove();
                }
            }
            if (this.tickCount > this.timeoutTicks) {
                if (this.sequences.isEmpty()) {
                    this.fail(new GameTestTimeoutException(Component.translatable("test.error.timeout.no_result", this.test.value().maxTicks())));
                }
                else {
                    this.sequences.forEach(sequence -> sequence.tickAndFailIfNotComplete(this.tickCount));
                    if (this.error == null) {
                        this.fail(new GameTestTimeoutException(Component.translatable("test.error.timeout.no_sequences_finished", this.test.value().maxTicks())));
                    }
                }
            }
            else {
                this.sequences.forEach(sequence -> sequence.tickAndContinue(this.tickCount));
            }
        }
    }
    
    private void startTest() {
        if (!this.started) {
            this.started = true;
            this.timer.start();
            this.getTestInstanceBlockEntity().setRunning();
            try {
                this.test.value().run(new GameTestHelper(this));
            }
            catch (final GameTestException var2) {
                this.fail(var2);
            }
            catch (final Exception var3) {
                this.fail(new UnknownGameTestException(var3));
            }
        }
    }
    
    public void setRunAtTickTime(final long tickTime, final Runnable task) {
        this.runAtTickTimeMap.put(task, tickTime);
    }
    
    public Identifier id() {
        return this.test.key().identifier();
    }
    
    public BlockPos getTestBlockPos() {
        return this.testBlockPos;
    }
    
    public BlockPos getTestOrigin() {
        return this.testInstanceBlockEntity.getStartCorner();
    }
    
    public AABB getStructureBounds() {
        final TestInstanceBlockEntity testInstanceBlockEntity = this.getTestInstanceBlockEntity();
        return testInstanceBlockEntity.getStructureBounds();
    }
    
    public TestInstanceBlockEntity getTestInstanceBlockEntity() {
        if (this.testInstanceBlockEntity == null) {
            if (this.testBlockPos == null) {
                throw new IllegalStateException("This GameTestInfo has no position");
            }
            final BlockEntity blockEntity = this.level.getBlockEntity(this.testBlockPos);
            if (blockEntity instanceof final TestInstanceBlockEntity testInstanceBlockEntity) {
                this.testInstanceBlockEntity = testInstanceBlockEntity;
            }
            if (this.testInstanceBlockEntity == null) {
                throw new IllegalStateException("Could not find a test instance block entity at the given coordinate " + String.valueOf(this.testBlockPos));
            }
        }
        return this.testInstanceBlockEntity;
    }
    
    public ServerLevel getLevel() {
        return this.level;
    }
    
    public boolean hasSucceeded() {
        return this.done && this.error == null;
    }
    
    public boolean hasFailed() {
        return this.error != null;
    }
    
    public boolean hasStarted() {
        return this.started;
    }
    
    public boolean isDone() {
        return this.done;
    }
    
    public long getRunTime() {
        return this.timer.elapsed(TimeUnit.MILLISECONDS);
    }
    
    private void finish() {
        if (!this.done) {
            this.done = true;
            if (this.timer.isRunning()) {
                this.timer.stop();
            }
        }
    }
    
    public void succeed() {
        if (this.error == null) {
            this.finish();
            final AABB structureBounds = this.getStructureBounds();
            final List<Entity> entitiesOfClass = this.getLevel().getEntitiesOfClass(Entity.class, structureBounds.inflate(1.0), entity -> !(entity instanceof Player));
            entitiesOfClass.forEach(entity -> entity.remove(Entity.RemovalReason.DISCARDED, EntityRemoveEvent.Cause.DISCARD));
        }
    }
    
    public void fail(final Component message) {
        this.fail(new GameTestAssertException(message, this.tickCount));
    }
    
    public void fail(final GameTestException error) {
        this.error = error;
    }
    
    public GameTestException getError() {
        return this.error;
    }
    
    @Override
    public String toString() {
        return this.id().toString();
    }
    
    public void addListener(final GameTestListener listener) {
        this.listeners.add(listener);
    }
    
    public GameTestInfo prepareTestStructure() {
        final TestInstanceBlockEntity testInstanceBlockEntity = this.createTestInstanceBlock(Objects.requireNonNull(this.testBlockPos), this.extraRotation, this.level);
        if (testInstanceBlockEntity != null) {
            this.testInstanceBlockEntity = testInstanceBlockEntity;
            this.placeStructure();
            return this;
        }
        return null;
    }
    
    private TestInstanceBlockEntity createTestInstanceBlock(final BlockPos pos, final Rotation rotation, final ServerLevel level) {
        level.setBlockAndUpdate(pos, Blocks.TEST_INSTANCE_BLOCK.defaultBlockState());
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final TestInstanceBlockEntity testInstanceBlockEntity) {
            final ResourceKey<GameTestInstance> resourceKey = this.getTestHolder().key();
            final Vec3i vec3i = TestInstanceBlockEntity.getStructureSize(level, resourceKey).orElse(new Vec3i(1, 1, 1));
            testInstanceBlockEntity.set(new TestInstanceBlockEntity.Data(Optional.of(resourceKey), vec3i, rotation, false, TestInstanceBlockEntity.Status.CLEARED, Optional.empty()));
            return testInstanceBlockEntity;
        }
        return null;
    }
    
    int getTick() {
        return this.tickCount;
    }
    
    GameTestSequence createSequence() {
        final GameTestSequence gameTestSequence = new GameTestSequence(this);
        this.sequences.add(gameTestSequence);
        return gameTestSequence;
    }
    
    public boolean isRequired() {
        return this.test.value().required();
    }
    
    public boolean isOptional() {
        return !this.test.value().required();
    }
    
    public Identifier getStructure() {
        return this.test.value().structure();
    }
    
    public Rotation getRotation() {
        return this.test.value().info().rotation().getRotated(this.extraRotation);
    }
    
    public GameTestInstance getTest() {
        return this.test.value();
    }
    
    public Holder.Reference<GameTestInstance> getTestHolder() {
        return this.test;
    }
    
    public int getTimeoutTicks() {
        return this.timeoutTicks;
    }
    
    public boolean isFlaky() {
        return this.test.value().maxAttempts() > 1;
    }
    
    public int maxAttempts() {
        return this.test.value().maxAttempts();
    }
    
    public int requiredSuccesses() {
        return this.test.value().requiredSuccesses();
    }
    
    public RetryOptions retryOptions() {
        return this.retryOptions;
    }
    
    public Stream<GameTestListener> getListeners() {
        return this.listeners.stream();
    }
    
    public GameTestInfo copyReset() {
        final GameTestInfo gameTestInfo = new GameTestInfo(this.test, this.extraRotation, this.level, this.retryOptions());
        if (this.testBlockPos != null) {
            gameTestInfo.setTestBlockPos(this.testBlockPos);
        }
        return gameTestInfo;
    }
}
