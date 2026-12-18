// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import net.minecraft.world.entity.ai.gossip.GossipType;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Map;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.memory.ExpirableValue;
import java.util.ArrayList;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import java.util.function.Function;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.codec.StreamEncoder;
import java.util.Collection;
import net.minecraft.network.codec.StreamDecoder;
import java.util.HashSet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.BlockPos;
import java.util.Set;
import java.util.List;

record DebugBrainDump(String name, String profession, int xp, float health, float maxHealth, String inventory, boolean wantsGolem, int angerLevel, List<String> activities, List<String> behaviors, List<String> memories, List<String> gossips, Set<BlockPos> pois, Set<BlockPos> potentialPois) {
    public static final StreamCodec<FriendlyByteBuf, DebugBrainDump> STREAM_CODEC;
    
    public DebugBrainDump(final FriendlyByteBuf buffer) {
        this(buffer.readUtf(), buffer.readUtf(), buffer.readInt(), buffer.readFloat(), buffer.readFloat(), buffer.readUtf(), buffer.readBoolean(), buffer.readInt(), buffer.readList(FriendlyByteBuf::readUtf), buffer.readList(FriendlyByteBuf::readUtf), buffer.readList(FriendlyByteBuf::readUtf), buffer.readList(FriendlyByteBuf::readUtf), buffer.readCollection(HashSet::new, BlockPos.STREAM_CODEC), buffer.readCollection(HashSet::new, BlockPos.STREAM_CODEC));
    }
    
    public void write(final FriendlyByteBuf buffer) {
        buffer.writeUtf(this.name);
        buffer.writeUtf(this.profession);
        buffer.writeInt(this.xp);
        buffer.writeFloat(this.health);
        buffer.writeFloat(this.maxHealth);
        buffer.writeUtf(this.inventory);
        buffer.writeBoolean(this.wantsGolem);
        buffer.writeInt(this.angerLevel);
        buffer.writeCollection(this.activities, FriendlyByteBuf::writeUtf);
        buffer.writeCollection(this.behaviors, FriendlyByteBuf::writeUtf);
        buffer.writeCollection(this.memories, FriendlyByteBuf::writeUtf);
        buffer.writeCollection(this.gossips, FriendlyByteBuf::writeUtf);
        buffer.writeCollection(this.pois, BlockPos.STREAM_CODEC);
        buffer.writeCollection(this.potentialPois, BlockPos.STREAM_CODEC);
    }
    
    public static DebugBrainDump takeBrainDump(final ServerLevel level, final LivingEntity entity) {
        final String entityName = DebugEntityNameGenerator.getEntityName(entity);
        String registeredName;
        int villagerXp;
        if (entity instanceof final Villager villager) {
            registeredName = villager.getVillagerData().profession().getRegisteredName();
            villagerXp = villager.getVillagerXp();
        }
        else {
            registeredName = "";
            villagerXp = 0;
        }
        final float health = entity.getHealth();
        final float maxHealth = entity.getMaxHealth();
        final Brain<?> brain = entity.getBrain();
        final long gameTime = entity.level().getGameTime();
        String string;
        if (entity instanceof final InventoryCarrier inventoryCarrier) {
            final Container inventory = inventoryCarrier.getInventory();
            string = (inventory.isEmpty() ? "" : inventory.toString());
        }
        else {
            string = "";
        }
        boolean b = false;
        Label_0156: {
            if (entity instanceof final Villager villager2) {
                if (villager2.wantsToSpawnGolem(gameTime)) {
                    b = true;
                    break Label_0156;
                }
            }
            b = false;
        }
        final boolean flag = b;
        int clientAngerLevel;
        if (entity instanceof final Warden warden) {
            clientAngerLevel = warden.getClientAngerLevel();
        }
        else {
            clientAngerLevel = -1;
        }
        final int i = clientAngerLevel;
        final List<String> list = brain.getActiveActivities().stream().map((Function<? super Object, ? extends String>)Activity::getName).toList();
        final List<String> list2 = brain.getRunningBehaviors().stream().map((Function<? super Object, ? extends String>)BehaviorControl::debugString).toList();
        final List<String> list3 = getMemoryDescriptions(level, entity, gameTime).map(string1 -> StringUtil.truncateStringIfNecessary(string1, 255, true)).toList();
        final Set<BlockPos> knownBlockPositions = getKnownBlockPositions(brain, MemoryModuleType.JOB_SITE, MemoryModuleType.HOME, MemoryModuleType.MEETING_POINT);
        final Set<BlockPos> knownBlockPositions2 = getKnownBlockPositions(brain, MemoryModuleType.POTENTIAL_JOB_SITE);
        List<String> list5;
        if (entity instanceof final Villager villager3) {
            list5 = getVillagerGossips(villager3);
        }
        else {
            list5 = List.of();
        }
        final List<String> list4 = list5;
        return new DebugBrainDump(entityName, registeredName, villagerXp, health, maxHealth, string, flag, i, list, list2, list3, list4, knownBlockPositions, knownBlockPositions2);
    }
    
    @SafeVarargs
    private static Set<BlockPos> getKnownBlockPositions(final Brain<?> brain, final MemoryModuleType<GlobalPos>... memoryTypes) {
        final Stream<MemoryModuleType<GlobalPos>> of = Stream.of(memoryTypes);
        Objects.requireNonNull(brain);
        final Stream<MemoryModuleType<GlobalPos>> filter = of.filter(brain::hasMemoryValue);
        Objects.requireNonNull(brain);
        return filter.map((Function<? super MemoryModuleType<GlobalPos>, ?>)brain::getMemory).flatMap((Function<? super Object, ? extends Stream<?>>)Optional::stream).map((Function<? super Object, ?>)GlobalPos::pos).collect((Collector<? super Object, ?, Set<BlockPos>>)Collectors.toSet());
    }
    
    private static List<String> getVillagerGossips(final Villager villager) {
        final List<String> list = new ArrayList<String>();
        villager.getGossips().getGossipEntries().forEach((uuid, map) -> {
            final String entityName = DebugEntityNameGenerator.getEntityName(uuid);
            map.forEach((gossipType, i) -> list.add(entityName + ": " + String.valueOf(gossipType) + ": " + i));
            return;
        });
        return list;
    }
    
    private static Stream<String> getMemoryDescriptions(final ServerLevel level, final LivingEntity entity, final long gameTime) {
        return entity.getBrain().getMemories().entrySet().stream().map(entry -> {
            final MemoryModuleType<?> memoryModuleType = entry.getKey();
            final Optional<? extends ExpirableValue<?>> optional = entry.getValue();
            return getMemoryDescription(level, gameTime, memoryModuleType, optional);
        }).sorted();
    }
    
    private static String getMemoryDescription(final ServerLevel level, final long gameTime, final MemoryModuleType<?> memoryType, final Optional<? extends ExpirableValue<?>> value) {
        String string;
        if (value.isPresent()) {
            final ExpirableValue<?> expirableValue = (ExpirableValue<?>)value.get();
            final Object value2 = expirableValue.getValue();
            if (memoryType == MemoryModuleType.HEARD_BELL_TIME) {
                final long l = gameTime - (long)value2;
                string = l + " ticks ago";
            }
            else if (expirableValue.canExpire()) {
                string = getShortDescription(level, value2) + " (ttl: " + expirableValue.getTimeToLive();
            }
            else {
                string = getShortDescription(level, value2);
            }
        }
        else {
            string = "-";
        }
        return BuiltInRegistries.MEMORY_MODULE_TYPE.getKey(memoryType).getPath() + ": " + string;
    }
    
    private static String getShortDescription(final ServerLevel level, final Object object) {
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_21.invoke(object, false)) {
            case -1 -> "-";
            case 0 -> {
                final UUID uuid = (UUID)object;
                yield getShortDescription(level, level.getEntity(uuid));
            }
            case 1 -> {
                final Entity entity = (Entity)object;
                yield DebugEntityNameGenerator.getEntityName(entity);
            }
            case 2 -> {
                final WalkTarget walkTarget = (WalkTarget)object;
                yield getShortDescription(level, walkTarget.getTarget());
            }
            case 3 -> {
                final EntityTracker entityTracker = (EntityTracker)object;
                yield getShortDescription(level, entityTracker.getEntity());
            }
            case 4 -> {
                final GlobalPos globalPos = (GlobalPos)object;
                yield getShortDescription(level, globalPos.pos());
            }
            case 5 -> {
                final BlockPosTracker blockPosTracker = (BlockPosTracker)object;
                yield getShortDescription(level, blockPosTracker.currentBlockPosition());
            }
            case 6 -> {
                final DamageSource damageSource = (DamageSource)object;
                final Entity entity2 = damageSource.getEntity();
                yield (entity2 == null) ? object.toString() : getShortDescription(level, entity2);
            }
            case 7 -> {
                final Collection<?> collection = (Collection<?>)object;
                yield "[" + (String)collection.stream().map(object1 -> getShortDescription(level, object1)).collect((Collector<? super Object, ?, String>)Collectors.joining(", "));
            }
            default -> object.toString();
        };
    }
    
    public boolean hasPoi(final BlockPos pos) {
        return this.pois.contains(pos);
    }
    
    public boolean hasPotentialPoi(final BlockPos pos) {
        return this.potentialPois.contains(pos);
    }
    
    static {
        STREAM_CODEC = StreamCodec.of((buffer, value) -> value.write(buffer), DebugBrainDump::new);
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_21
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_21.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_21.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_21.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_21.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_21.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), UUID.class, Entity.class, WalkTarget.class, EntityTracker.class, GlobalPos.class, BlockPosTracker.class, DamageSource.class, Collection.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_21.fence = 1;
                ProcyonInvokeDynamicHelper_21.handle = handle;
                ProcyonInvokeDynamicHelper_21.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_21.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
