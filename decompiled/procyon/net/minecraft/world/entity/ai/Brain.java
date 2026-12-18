// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai;

import com.mojang.serialization.Dynamic;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerLevel;
import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import java.util.List;
import net.minecraft.util.VisibleForDebug;
import com.google.common.collect.UnmodifiableIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import com.universeprojects.util.collection.sets.SingleElementSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.RecordBuilder;
import java.util.function.Function;
import java.util.function.Consumer;
import java.util.Objects;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapLike;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.stream.Stream;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import org.apache.commons.lang3.mutable.MutableObject;
import java.util.Collection;
import net.minecraft.world.entity.ai.behavior.Behavior;
import java.util.Iterator;
import com.universeprojects.util.collection.lists.MaskedList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import java.util.Set;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.memory.ExpirableValue;
import java.util.Optional;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Map;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import org.slf4j.Logger;
import net.minecraft.world.entity.LivingEntity;

public class Brain<E extends LivingEntity>
{
    static final Logger LOGGER;
    private final Supplier<Codec<Brain<E>>> codec;
    private static final int SCHEDULE_UPDATE_DELAY = 20;
    private final Map<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> memories;
    private final Map<SensorType<? extends Sensor<? super E>>, Sensor<? super E>> sensors;
    private final Map<Integer, Map<Activity, Set<BehaviorControl<? super E>>>> availableBehaviorsByPriority;
    private EnvironmentAttribute<Activity> schedule;
    private final Map<Activity, Set<Pair<MemoryModuleType<?>, MemoryStatus>>> activityRequirements;
    private final Map<Activity, Set<MemoryModuleType<?>>> activityMemoriesToEraseWhenStopped;
    private Set<Activity> coreActivities;
    private final Set<Activity> activeActivities;
    private Activity defaultActivity;
    private long lastScheduleUpdate;
    private ObjectArrayList<BehaviorControl<? super E>> possibleTasks;
    private MaskedList<BehaviorControl<? super E>> runningTasks;
    public long memoryModCount;
    
    private void onTasksChanged() {
        this.runningTasks = null;
        this.possibleTasks = null;
    }
    
    private void initPossibleTasks() {
        this.possibleTasks = new ObjectArrayList<BehaviorControl<? super E>>(32);
        for (final Map<Activity, Set<BehaviorControl<? super E>>> map : this.availableBehaviorsByPriority.values()) {
            for (final Map.Entry<Activity, Set<BehaviorControl<? super E>>> entry : map.entrySet()) {
                final Activity activity = entry.getKey();
                if (!this.activeActivities.contains(activity)) {
                    continue;
                }
                final Set<BehaviorControl<? super E>> set = entry.getValue();
                for (final BehaviorControl<? super E> task : set) {
                    this.possibleTasks.add(task);
                }
            }
        }
    }
    
    private ObjectArrayList<BehaviorControl<? super E>> getPossibleTasks() {
        if (this.possibleTasks == null) {
            this.initPossibleTasks();
        }
        return this.possibleTasks;
    }
    
    private void initCurrentlyRunningTasks() {
        final MaskedList<BehaviorControl<? super E>> list = new MaskedList<BehaviorControl<? super E>>(new ObjectArrayList<BehaviorControl<? super E>>(), false);
        for (final Map<Activity, Set<BehaviorControl<? super E>>> map : this.availableBehaviorsByPriority.values()) {
            for (final Set<BehaviorControl<? super E>> set : map.values()) {
                for (final BehaviorControl<? super E> task : set) {
                    list.addOrSet(task, task.getStatus() == Behavior.Status.RUNNING);
                }
            }
        }
        this.runningTasks = list;
    }
    
    public static <E extends LivingEntity> Provider<E> provider(final Collection<? extends MemoryModuleType<?>> memoryTypes, final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes) {
        return new Provider<E>(memoryTypes, sensorTypes);
    }
    
    public static <E extends LivingEntity> Codec<Brain<E>> codec(final Collection<? extends MemoryModuleType<?>> memoryTypes, final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes) {
        final MutableObject<Codec<Brain<E>>> mutableObject = new MutableObject<Codec<Brain<E>>>();
        mutableObject.setValue(new MapCodec<Brain<E>>() {
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                return memoryTypes.stream().flatMap(memoryModuleType -> memoryModuleType.getCodec().map(codec -> BuiltInRegistries.MEMORY_MODULE_TYPE.getKey(memoryModuleType)).stream()).map(identifier -> ops.createString(identifier.toString()));
            }
            
            @Override
            public <T> DataResult<Brain<E>> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                final MutableObject<DataResult<ImmutableList.Builder<MemoryValue<?>>>> mutableObject1 = new MutableObject<DataResult<ImmutableList.Builder<MemoryValue<?>>>>((DataResult<ImmutableList.Builder<MemoryValue<?>>>)DataResult.success(ImmutableList.builder()));
                input.entries().forEach(pair -> {
                    final DataResult<MemoryModuleType<?>> dataResult2 = BuiltInRegistries.MEMORY_MODULE_TYPE.byNameCodec().parse(ops, pair.getFirst());
                    final DataResult<? extends MemoryValue<?>> dataResult3 = dataResult2.flatMap(memoryModuleType -> this.captureRead((MemoryModuleType<Object>)memoryModuleType, ops, pair.getSecond()));
                    mutableObject1.setValue(((DataResult)mutableObject1.get()).apply2(ImmutableList.Builder::add, dataResult3));
                    return;
                });
                final DataResult dataResult = mutableObject1.get();
                final Logger logger = Brain.LOGGER;
                Objects.requireNonNull(logger);
                final ImmutableList<MemoryValue<?>> list = (ImmutableList<MemoryValue<?>>)dataResult.resultOrPartial(logger::error).map(ImmutableList.Builder::build).orElseGet(ImmutableList::of);
                return DataResult.success(new Brain<E>(memoryTypes, sensorTypes, list, mutableObject));
            }
            
            private <T, U> DataResult<MemoryValue<U>> captureRead(final MemoryModuleType<U> memoryModuleType, final DynamicOps<T> dynamicOps, final T object) {
                return memoryModuleType.getCodec().map((Function<? super Codec<ExpirableValue<U>>, ? extends DataResult<Object>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "No codec for memory: " + String.valueOf(memoryModuleType))).flatMap(codec -> codec.parse(dynamicOps, object)).map(expirableValue -> new MemoryValue(memoryModuleType, (Optional<? extends ExpirableValue<Object>>)Optional.of(expirableValue)));
            }
            
            @Override
            public <T> RecordBuilder<T> encode(final Brain<E> input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                input.memories().forEach(memoryValue -> memoryValue.serialize(ops, prefix));
                return prefix;
            }
        }.fieldOf("memories").codec());
        return mutableObject.get();
    }
    
    public Brain(final Collection<? extends MemoryModuleType<?>> memoryModuleTypes, final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes, final ImmutableList<MemoryValue<?>> memoryValues, final Supplier<Codec<Brain<E>>> codec) {
        this.memories = new Reference2ReferenceOpenHashMap<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>>();
        this.sensors = (Map<SensorType<? extends Sensor<? super E>>, Sensor<? super E>>)new Reference2ReferenceLinkedOpenHashMap();
        this.availableBehaviorsByPriority = (Map<Integer, Map<Activity, Set<BehaviorControl<? super E>>>>)new Object2ObjectRBTreeMap();
        this.activityRequirements = new Object2ObjectOpenHashMap<Activity, Set<Pair<MemoryModuleType<?>, MemoryStatus>>>();
        this.activityMemoriesToEraseWhenStopped = new Object2ObjectOpenHashMap<Activity, Set<MemoryModuleType<?>>>();
        this.coreActivities = new SingleElementSet<Activity>();
        this.activeActivities = new ObjectOpenHashSet<Activity>();
        this.defaultActivity = Activity.IDLE;
        this.lastScheduleUpdate = -9999L;
        this.memoryModCount = 1L;
        this.codec = codec;
        for (final MemoryModuleType<?> memoryModuleType : memoryModuleTypes) {
            this.memories.put(memoryModuleType, Optional.empty());
        }
        for (final SensorType<? extends Sensor<? super E>> sensorType : sensorTypes) {
            this.sensors.put(sensorType, (Sensor<? super E>)sensorType.create());
        }
        for (final Sensor<? super E> sensor : this.sensors.values()) {
            for (final MemoryModuleType<?> memoryModuleType2 : sensor.requires()) {
                this.memories.put(memoryModuleType2, Optional.empty());
            }
        }
        for (final MemoryValue<?> memoryValue : memoryValues) {
            memoryValue.setMemoryInternal(this);
        }
        this.onTasksChanged();
    }
    
    public <T> DataResult<T> serializeStart(final DynamicOps<T> ops) {
        return this.codec.get().encodeStart(ops, this);
    }
    
    Stream<MemoryValue<?>> memories() {
        return this.memories.entrySet().stream().map(memory -> MemoryValue.createUnchecked(memory.getKey(), memory.getValue()));
    }
    
    public boolean hasMemoryValue(final MemoryModuleType<?> type) {
        return this.checkMemory(type, MemoryStatus.VALUE_PRESENT);
    }
    
    public void clearMemories() {
        this.memories.keySet().forEach(memoryModuleType -> this.memories.put(memoryModuleType, Optional.empty()));
    }
    
    public <U> void eraseMemory(final MemoryModuleType<U> type) {
        this.setMemory(type, Optional.empty());
    }
    
    public <U> void setMemory(final MemoryModuleType<U> memoryType, final U memory) {
        this.setMemory(memoryType, (Optional<? extends U>)Optional.ofNullable(memory));
    }
    
    public <U> void setMemoryWithExpiry(final MemoryModuleType<U> memoryType, final U memory, final long timeToLive) {
        this.setMemoryInternal(memoryType, Optional.of(ExpirableValue.of(memory, timeToLive)));
    }
    
    public <U> void setMemory(final MemoryModuleType<U> memoryType, final Optional<? extends U> memory) {
        this.setMemoryInternal((MemoryModuleType<Object>)memoryType, memory.map((Function<? super U, ? extends ExpirableValue<?>>)ExpirableValue::of));
    }
    
     <U> void setMemoryInternal(final MemoryModuleType<U> memoryType, final Optional<? extends ExpirableValue<?>> memory) {
        if (this.memories.containsKey(memoryType)) {
            if (memory.isPresent() && this.isEmptyCollection(((ExpirableValue)memory.get()).getValue())) {
                this.eraseMemory(memoryType);
            }
            else {
                final Optional<?> oldValue = this.memories.put(memoryType, memory);
                if (oldValue == null || oldValue.isPresent() != memory.isPresent()) {
                    ++this.memoryModCount;
                }
            }
        }
    }
    
    public <U> Optional<U> getMemory(final MemoryModuleType<U> type) {
        return this.memories.get(type).map((Function)ExpirableValue::getValue);
    }
    
    public <U> Optional<U> getMemoryInternal(final MemoryModuleType<U> type) {
        final Optional<? extends ExpirableValue<?>> optional = this.memories.get(type);
        return (optional == null) ? null : optional.map((Function<? super ExpirableValue<?>, ? extends U>)ExpirableValue::getValue);
    }
    
    public <U> long getTimeUntilExpiry(final MemoryModuleType<U> memoryType) {
        final Optional<? extends ExpirableValue<?>> optional = this.memories.get(memoryType);
        return optional.map((Function<? super ExpirableValue<?>, ? extends Long>)ExpirableValue::getTimeToLive).orElse(0L);
    }
    
    @Deprecated
    @VisibleForDebug
    public Map<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> getMemories() {
        return this.memories;
    }
    
    public <U> boolean isMemoryValue(final MemoryModuleType<U> memoryType, final U memory) {
        return this.hasMemoryValue(memoryType) && this.getMemory(memoryType).filter(object -> object.equals(memory)).isPresent();
    }
    
    public boolean checkMemory(final MemoryModuleType<?> memoryType, final MemoryStatus memoryStatus) {
        final Optional<? extends ExpirableValue<?>> optional = this.memories.get(memoryType);
        return optional != null && (memoryStatus == MemoryStatus.REGISTERED || (memoryStatus == MemoryStatus.VALUE_PRESENT && optional.isPresent()) || (memoryStatus == MemoryStatus.VALUE_ABSENT && optional.isEmpty()));
    }
    
    public void setSchedule(final EnvironmentAttribute<Activity> newSchedule) {
        this.schedule = newSchedule;
    }
    
    public void setCoreActivities(final Set<Activity> newActivities) {
        this.coreActivities = new SingleElementSet<Activity>(Activity.CORE);
    }
    
    @Deprecated
    @VisibleForDebug
    public Set<Activity> getActiveActivities() {
        return this.activeActivities;
    }
    
    @Deprecated
    @VisibleForDebug
    public List<BehaviorControl<? super E>> getRunningBehaviors() {
        if (this.runningTasks == null) {
            this.initCurrentlyRunningTasks();
        }
        return this.runningTasks;
    }
    
    public void useDefaultActivity() {
        this.setActiveActivity(this.defaultActivity);
    }
    
    public Optional<Activity> getActiveNonCoreActivity() {
        for (final Activity activity : this.activeActivities) {
            if (!this.coreActivities.contains(activity)) {
                return Optional.of(activity);
            }
        }
        return Optional.empty();
    }
    
    public void setActiveActivityIfPossible(final Activity activity) {
        if (this.activityRequirementsAreMet(activity)) {
            this.setActiveActivity(activity);
        }
        else {
            this.useDefaultActivity();
        }
    }
    
    private void setActiveActivity(final Activity activity) {
        if (!this.isActive(activity)) {
            this.eraseMemoriesForOtherActivitesThan(activity);
            this.activeActivities.clear();
            this.activeActivities.addAll(this.coreActivities);
            this.activeActivities.add(activity);
            this.possibleTasks = null;
        }
    }
    
    private void eraseMemoriesForOtherActivitesThan(final Activity activity) {
        for (final Activity activity2 : this.activeActivities) {
            if (activity2 != activity) {
                final Set<MemoryModuleType<?>> set = this.activityMemoriesToEraseWhenStopped.get(activity2);
                if (set == null) {
                    continue;
                }
                for (final MemoryModuleType<?> memoryModuleType : set) {
                    this.eraseMemory(memoryModuleType);
                }
            }
        }
    }
    
    public void updateActivityFromSchedule(final EnvironmentAttributeSystem environmentAttributes, final long dayTime, final Vec3 pos) {
        if (dayTime - this.lastScheduleUpdate > 20L) {
            this.lastScheduleUpdate = dayTime;
            final Activity activity = (this.schedule != null) ? environmentAttributes.getValue(this.schedule, pos) : Activity.IDLE;
            if (!this.activeActivities.contains(activity)) {
                this.setActiveActivityIfPossible(activity);
            }
        }
    }
    
    public void setActiveActivityToFirstValid(final List<Activity> activities) {
        for (final Activity activity : activities) {
            if (this.activityRequirementsAreMet(activity)) {
                this.setActiveActivity(activity);
                break;
            }
        }
    }
    
    public void setDefaultActivity(final Activity newFallbackActivity) {
        this.defaultActivity = newFallbackActivity;
    }
    
    public void addActivity(final Activity activity, final int priorityStart, final ImmutableList<? extends BehaviorControl<? super E>> tasks) {
        this.addActivity(activity, this.createPriorityPairs(priorityStart, tasks));
    }
    
    public void addActivityAndRemoveMemoryWhenStopped(final Activity activity, final int priorityStart, final ImmutableList<? extends BehaviorControl<? super E>> tasks, final MemoryModuleType<?> memoryType) {
        final Set<Pair<MemoryModuleType<?>, MemoryStatus>> set = ImmutableSet.of(Pair.of(memoryType, MemoryStatus.VALUE_PRESENT));
        final Set<MemoryModuleType<?>> set2 = ImmutableSet.of(memoryType);
        this.addActivityAndRemoveMemoriesWhenStopped(activity, this.createPriorityPairs(priorityStart, tasks), set, set2);
    }
    
    public void addActivity(final Activity activity, final ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> tasks) {
        this.addActivityAndRemoveMemoriesWhenStopped(activity, tasks, (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(), new ObjectOpenHashSet<MemoryModuleType<?>>());
    }
    
    public void addActivityWithConditions(final Activity activity, final int priorityStart, final ImmutableList<? extends BehaviorControl<? super E>> tasks, final Set<Pair<MemoryModuleType<?>, MemoryStatus>> memoryStatuses) {
        this.addActivityWithConditions(activity, this.createPriorityPairs(priorityStart, tasks), memoryStatuses);
    }
    
    public void addActivityWithConditions(final Activity activity, final ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> tasks, final Set<Pair<MemoryModuleType<?>, MemoryStatus>> memoryStatuses) {
        this.addActivityAndRemoveMemoriesWhenStopped(activity, tasks, memoryStatuses, (Set<MemoryModuleType<?>>)Sets.newHashSet());
    }
    
    public void addActivityAndRemoveMemoriesWhenStopped(final Activity activity, final ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> tasks, final Set<Pair<MemoryModuleType<?>, MemoryStatus>> memoryStatuses, final Set<MemoryModuleType<?>> memoryTypes) {
        this.activityRequirements.put(activity, memoryStatuses);
        if (!memoryTypes.isEmpty()) {
            this.activityMemoriesToEraseWhenStopped.put(activity, memoryTypes);
        }
        for (final Pair<Integer, ? extends BehaviorControl<? super E>> pair : tasks) {
            ((Set)this.availableBehaviorsByPriority.computeIfAbsent(Integer.valueOf(pair.getFirst()), integer -> new Object2ObjectLinkedOpenHashMap()).computeIfAbsent((Object)activity, activity1 -> new ObjectLinkedOpenHashSet())).add(pair.getSecond());
        }
        this.onTasksChanged();
    }
    
    @VisibleForTesting
    public void removeAllBehaviors() {
        this.availableBehaviorsByPriority.clear();
        this.onTasksChanged();
    }
    
    public boolean isActive(final Activity activity) {
        return this.activeActivities.contains(activity);
    }
    
    public Brain<E> copyWithoutBehaviors() {
        final Brain<E> brain = new Brain<E>(this.memories.keySet(), this.sensors.keySet(), ImmutableList.of(), this.codec);
        for (final Map.Entry<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> entry : this.memories.entrySet()) {
            final MemoryModuleType<?> memoryModuleType = entry.getKey();
            if (entry.getValue().isPresent()) {
                brain.memories.put(memoryModuleType, entry.getValue());
            }
        }
        brain.memoryModCount = this.memoryModCount + 1L;
        return brain;
    }
    
    public void tick(final ServerLevel level, final E entity) {
        if (UniverseConfig.enableDAB && entity.behaviorTick++ % entity.activatedPriority != 0) {
            return;
        }
        this.forgetOutdatedMemories();
        this.tickSensors(level, entity);
        this.startEachNonRunningBehavior(level, entity);
        this.tickEachRunningBehavior(level, entity);
    }
    
    private void tickSensors(final ServerLevel level, final E brainHolder) {
        for (final Sensor<? super E> sensor : this.sensors.values()) {
            sensor.tick(level, brainHolder);
        }
    }
    
    private void forgetOutdatedMemories() {
        final Reference2ReferenceOpenHashMap<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> memories = (Reference2ReferenceOpenHashMap)this.memories;
        final ObjectIterator<Reference2ReferenceMap.Entry<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>>> iterator = memories.reference2ReferenceEntrySet().fastIterator();
        while (iterator.hasNext()) {
            final Reference2ReferenceMap.Entry<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> entry = iterator.next();
            final Optional<? extends ExpirableValue<?>> valueOpt = entry.getValue();
            if (valueOpt.isPresent()) {
                final ExpirableValue<?> expirableValue = (ExpirableValue<?>)valueOpt.get();
                if (expirableValue.hasExpired()) {
                    this.eraseMemory(entry.getKey());
                }
                expirableValue.tick();
            }
        }
    }
    
    public void stopAll(final ServerLevel level, final E owner) {
        final long gameTime = owner.level().getGameTime();
        for (final BehaviorControl<? super E> behaviorControl : this.getRunningBehaviors()) {
            if (this.runningTasks != null) {
                this.runningTasks.setVisible(behaviorControl, false);
            }
            behaviorControl.doStop(level, owner, gameTime);
        }
    }
    
    private void startEachNonRunningBehavior(final ServerLevel level, final E entity) {
        final long gameTime = level.getGameTime();
        for (final BehaviorControl<? super E> task : this.getPossibleTasks()) {
            if (task.getStatus() == Behavior.Status.STOPPED) {
                task.tryStart(level, entity, gameTime);
                if (this.runningTasks == null || task.getStatus() != Behavior.Status.RUNNING) {
                    continue;
                }
                this.runningTasks.setVisible(task, true);
            }
        }
    }
    
    private void tickEachRunningBehavior(final ServerLevel level, final E entity) {
        final long gameTime = level.getGameTime();
        for (final BehaviorControl<? super E> behaviorControl : this.getRunningBehaviors()) {
            behaviorControl.tickOrStop(level, entity, gameTime);
            if (this.runningTasks != null && behaviorControl.getStatus() != Behavior.Status.RUNNING) {
                this.runningTasks.setVisible(behaviorControl, false);
            }
        }
    }
    
    private boolean activityRequirementsAreMet(final Activity activity) {
        final Set<Pair<MemoryModuleType<?>, MemoryStatus>> activityRequirements = this.activityRequirements.get(activity);
        if (activityRequirements == null) {
            return false;
        }
        for (final Pair<MemoryModuleType<?>, MemoryStatus> pair : activityRequirements) {
            final MemoryModuleType<?> memoryModuleType = pair.getFirst();
            final MemoryStatus memoryStatus = pair.getSecond();
            if (!this.checkMemory(memoryModuleType, memoryStatus)) {
                return false;
            }
        }
        return true;
    }
    
    private boolean isEmptyCollection(final Object collection) {
        return collection instanceof Collection && ((Collection)collection).isEmpty();
    }
    
    ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> createPriorityPairs(final int priorityStart, final ImmutableList<? extends BehaviorControl<? super E>> tasks) {
        int i = priorityStart;
        final ImmutableList.Builder<Pair<Integer, ? extends BehaviorControl<? super E>>> builder = ImmutableList.builder();
        for (final BehaviorControl<? super E> behaviorControl : tasks) {
            builder.add(Pair.of(i++, behaviorControl));
        }
        return builder.build();
    }
    
    public boolean isBrainDead() {
        return this.memories.isEmpty() && this.sensors.isEmpty() && this.availableBehaviorsByPriority.isEmpty();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    static final class MemoryValue<U>
    {
        private final MemoryModuleType<U> type;
        private final Optional<? extends ExpirableValue<U>> value;
        
        static <U> MemoryValue<U> createUnchecked(final MemoryModuleType<U> memoryType, final Optional<? extends ExpirableValue<?>> memory) {
            return new MemoryValue<U>(memoryType, (Optional<? extends ExpirableValue<U>>)memory);
        }
        
        MemoryValue(final MemoryModuleType<U> type, final Optional<? extends ExpirableValue<U>> value) {
            this.type = type;
            this.value = value;
        }
        
        void setMemoryInternal(final Brain<?> brain) {
            brain.setMemoryInternal(this.type, this.value);
        }
        
        public <T> void serialize(final DynamicOps<T> ops, final RecordBuilder<T> builder) {
            this.type.getCodec().ifPresent(codec -> this.value.ifPresent(expirableValue -> builder.add(BuiltInRegistries.MEMORY_MODULE_TYPE.byNameCodec().encodeStart((DynamicOps<Object>)ops, this.type), codec.encodeStart(ops, expirableValue))));
        }
    }
    
    public static final class Provider<E extends LivingEntity>
    {
        private final Collection<? extends MemoryModuleType<?>> memoryTypes;
        private final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes;
        private final Codec<Brain<E>> codec;
        
        Provider(final Collection<? extends MemoryModuleType<?>> memoryTypes, final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes) {
            this.memoryTypes = memoryTypes;
            this.sensorTypes = sensorTypes;
            this.codec = Brain.codec(memoryTypes, sensorTypes);
        }
        
        public Brain<E> makeBrain(final Dynamic<?> ops) {
            final DataResult<Object> parse = this.codec.parse(ops);
            final Logger logger = Brain.LOGGER;
            Objects.requireNonNull(logger);
            return parse.resultOrPartial(logger::error).orElseGet(() -> new Brain(this.memoryTypes, (Collection<? extends SensorType<? extends Sensor<? super E>>>)this.sensorTypes, ImmutableList.of(), () -> this.codec));
        }
    }
}
