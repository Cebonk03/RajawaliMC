// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.nbt.CompoundTag;
import java.util.Objects;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import java.util.Arrays;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.debug.DebugHiveInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Function;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Bees;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.ValueInput;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.tags.BlockTags;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.block.Block;
import org.bukkit.event.entity.EntityEnterBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.Entity;
import java.util.Iterator;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.entity.player.Player;
import com.google.common.collect.Lists;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.List;
import org.slf4j.Logger;

public class BeehiveBlockEntity extends BlockEntity
{
    static final Logger LOGGER;
    private static final String TAG_FLOWER_POS = "flower_pos";
    private static final String BEES = "bees";
    static final List<String> IGNORED_BEE_TAGS;
    public static final int MAX_OCCUPANTS = 3;
    private static final int MIN_TICKS_BEFORE_REENTERING_HIVE = 400;
    private static final int MIN_OCCUPATION_TICKS_NECTAR = 2400;
    public static final int MIN_OCCUPATION_TICKS_NECTARLESS = 600;
    private List<BeeData> stored;
    public BlockPos savedFlowerPos;
    public int maxBees;
    
    public BeehiveBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.BEEHIVE, pos, blockState);
        this.stored = (List<BeeData>)Lists.newArrayList();
        this.maxBees = 3;
    }
    
    @Override
    public void setChanged() {
        if (this.isFireNearby()) {
            this.emptyAllLivingFromHive(null, super.level.getBlockState(this.getBlockPos()), BeeReleaseStatus.EMERGENCY);
        }
        super.setChanged();
    }
    
    public boolean isFireNearby() {
        if (super.level == null) {
            return false;
        }
        for (final BlockPos blockPos : BlockPos.betweenClosed(super.worldPosition.offset(-1, -1, -1), super.worldPosition.offset(1, 1, 1))) {
            if (super.level.getBlockState(blockPos).getBlock() instanceof FireBlock) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isEmpty() {
        return this.stored.isEmpty();
    }
    
    public boolean isFull() {
        return this.stored.size() == this.maxBees;
    }
    
    public void emptyAllLivingFromHive(final Player player, final BlockState state, final BeeReleaseStatus releaseStatus) {
        final List<Entity> list = this.releaseAllOccupants(state, releaseStatus);
        if (player != null) {
            for (final Entity entity : list) {
                if (entity instanceof final Bee bee) {
                    if (player.position().distanceToSqr(entity.position()) > 16.0) {
                        continue;
                    }
                    if (!this.isSedated()) {
                        bee.setTarget(player, EntityTargetEvent.TargetReason.CLOSEST_PLAYER);
                    }
                    else {
                        bee.setStayOutOfHiveCountdown(400);
                    }
                }
            }
        }
    }
    
    private List<Entity> releaseAllOccupants(final BlockState state, final BeeReleaseStatus releaseStatus) {
        return this.releaseBees(state, releaseStatus, false);
    }
    
    public List<Entity> releaseBees(final BlockState state, final BeeReleaseStatus releaseStatus, final boolean force) {
        final List<Entity> list = (List<Entity>)Lists.newArrayList();
        this.stored.removeIf(data -> releaseOccupant(super.level, super.worldPosition, state, data.toOccupant(), list, releaseStatus, this.savedFlowerPos, force));
        if (!list.isEmpty()) {
            super.setChanged();
        }
        return list;
    }
    
    @VisibleForDebug
    public int getOccupantCount() {
        return this.stored.size();
    }
    
    public void clearBees() {
        this.stored.clear();
    }
    
    public static int getHoneyLevel(final BlockState state) {
        return state.getValue((Property<Integer>)BeehiveBlock.HONEY_LEVEL);
    }
    
    @VisibleForDebug
    public boolean isSedated() {
        return CampfireBlock.isSmokeyPos(super.level, this.getBlockPos());
    }
    
    public void addOccupant(final Bee bee) {
        if (this.stored.size() < this.maxBees) {
            if (super.level != null) {
                final EntityEnterBlockEvent event = new EntityEnterBlockEvent(bee.getBukkitEntity(), CraftBlock.at(super.level, this.getBlockPos()));
                if (!event.callEvent()) {
                    bee.setStayOutOfHiveCountdown(400);
                    return;
                }
            }
            bee.stopRiding();
            bee.ejectPassengers();
            bee.dropLeash();
            this.storeBee(Occupant.of(bee));
            if (super.level != null) {
                if (bee.hasSavedFlowerPos() && (!this.hasSavedFlowerPos() || super.level.random.nextBoolean())) {
                    this.savedFlowerPos = bee.getSavedFlowerPos();
                }
                final BlockPos blockPos = this.getBlockPos();
                super.level.playSound(null, blockPos.getX(), blockPos.getY(), blockPos.getZ(), SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1.0f, 1.0f);
                super.level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(bee, this.getBlockState()));
            }
            bee.discard(EntityRemoveEvent.Cause.ENTER_BLOCK);
            super.setChanged();
        }
    }
    
    public void storeBee(final Occupant occupant) {
        this.stored.add(new BeeData(occupant));
    }
    
    private static boolean releaseOccupant(final Level level, final BlockPos pos, final BlockState state, final Occupant occupant, final List<Entity> storedInHives, final BeeReleaseStatus releaseStatus, final BlockPos storedFlowerPos) {
        return releaseOccupant(level, pos, state, occupant, storedInHives, releaseStatus, storedFlowerPos, false);
    }
    
    private static boolean releaseOccupant(final Level level, final BlockPos pos, final BlockState state, final Occupant occupant, final List<Entity> storedInHives, final BeeReleaseStatus releaseStatus, final BlockPos storedFlowerPos, final boolean force) {
        if (!force && level.environmentAttributes().getValue(EnvironmentAttributes.BEES_STAY_IN_HIVE, pos) && releaseStatus != BeeReleaseStatus.EMERGENCY) {
            return false;
        }
        final Direction direction = state.getValue(BeehiveBlock.FACING);
        final BlockPos blockPos = pos.relative(direction);
        final boolean flag = !level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty();
        if (flag && releaseStatus != BeeReleaseStatus.EMERGENCY) {
            return false;
        }
        final Entity entity = occupant.createEntity(level, pos);
        if (entity == null) {
            return false;
        }
        if (entity instanceof Bee) {
            final float bbWidth = entity.getBbWidth();
            final double d = flag ? 0.0 : (0.55 + bbWidth / 2.0f);
            final double d2 = pos.getX() + 0.5 + d * direction.getStepX();
            final double d3 = pos.getY() + 0.5 - entity.getBbHeight() / 2.0f;
            final double d4 = pos.getZ() + 0.5 + d * direction.getStepZ();
            entity.snapTo(d2, d3, d4, entity.getYRot(), entity.getXRot());
        }
        if (!level.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.BEEHIVE)) {
            return false;
        }
        if (entity instanceof final Bee bee) {
            if (storedFlowerPos != null && !bee.hasSavedFlowerPos() && level.random.nextFloat() < 0.9f) {
                bee.setSavedFlowerPos(storedFlowerPos);
            }
            if (releaseStatus == BeeReleaseStatus.HONEY_DELIVERED) {
                bee.dropOffNectar();
                if (state.is(BlockTags.BEEHIVES, blockStateBase -> blockStateBase.hasProperty(BeehiveBlock.HONEY_LEVEL))) {
                    final int honeyLevel = getHoneyLevel(state);
                    if (honeyLevel < 5) {
                        int i = (level.random.nextInt(100) == 0) ? 2 : 1;
                        if (honeyLevel + i > 5) {
                            --i;
                        }
                        final BlockState newBlockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BeehiveBlock.HONEY_LEVEL, honeyLevel + i);
                        if (CraftEventFactory.callEntityChangeBlockEvent(entity, pos, newBlockState)) {
                            level.setBlockAndUpdate(pos, newBlockState);
                        }
                    }
                }
            }
            if (storedInHives != null) {
                storedInHives.add(bee);
            }
        }
        level.playSound(null, pos, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, level.getBlockState(pos)));
        return true;
    }
    
    private boolean hasSavedFlowerPos() {
        return this.savedFlowerPos != null;
    }
    
    private static void tickOccupants(final Level level, final BlockPos pos, final BlockState state, final List<BeeData> data, final BlockPos savedFlowerPos) {
        boolean flag = false;
        final Iterator<BeeData> iterator = data.iterator();
        while (iterator.hasNext()) {
            final BeeData beeData = iterator.next();
            if (beeData.tick()) {
                final BeeReleaseStatus beeReleaseStatus = beeData.hasNectar() ? BeeReleaseStatus.HONEY_DELIVERED : BeeReleaseStatus.BEE_RELEASED;
                if (releaseOccupant(level, pos, state, beeData.toOccupant(), null, beeReleaseStatus, savedFlowerPos)) {
                    flag = true;
                    iterator.remove();
                }
                else {
                    if (!level.paperConfig().entities.behavior.cooldownFailedBeehiveReleases) {
                        continue;
                    }
                    beeData.exitTickCounter = beeData.occupant.minTicksInHive / 2;
                }
            }
        }
        if (flag) {
            BlockEntity.setChanged(level, pos, state);
        }
    }
    
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final BeehiveBlockEntity beehive) {
        tickOccupants(level, pos, state, beehive.stored, beehive.savedFlowerPos);
        if (!beehive.stored.isEmpty() && level.getRandom().nextDouble() < 0.005) {
            final double d = pos.getX() + 0.5;
            final double d2 = pos.getY();
            final double d3 = pos.getZ() + 0.5;
            level.playSound(null, d, d2, d3, SoundEvents.BEEHIVE_WORK, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.stored = (List<BeeData>)Lists.newArrayList();
        input.read("bees", Occupant.LIST_CODEC).orElse(List.of()).forEach(this::storeBee);
        this.savedFlowerPos = input.read("flower_pos", BlockPos.CODEC).orElse(null);
        this.maxBees = input.getIntOr("Bukkit.MaxEntities", 3);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.store("bees", Occupant.LIST_CODEC, this.getBees());
        output.storeNullable("flower_pos", BlockPos.CODEC, this.savedFlowerPos);
        output.putInt("Bukkit.MaxEntities", this.maxBees);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        this.stored = (List<BeeData>)Lists.newArrayList();
        final List<Occupant> list = componentGetter.getOrDefault(DataComponents.BEES, Bees.EMPTY).bees();
        list.forEach(this::storeBee);
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.BEES, new Bees(this.getBees()));
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("bees");
    }
    
    private List<Occupant> getBees() {
        return this.stored.stream().map((Function<? super Object, ? extends Occupant>)BeeData::toOccupant).toList();
    }
    
    @Override
    public void registerDebugValues(final ServerLevel level, final DebugValueSource.Registration registrar) {
        registrar.register(DebugSubscriptions.BEE_HIVES, () -> DebugHiveInfo.pack(this));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        IGNORED_BEE_TAGS = Arrays.asList("Air", "drop_chances", "equipment", "Brain", "CanPickUpLoot", "DeathTime", "fall_distance", "FallFlying", "Fire", "HurtByTimestamp", "HurtTime", "LeftHanded", "Motion", "NoGravity", "OnGround", "PortalCooldown", "Pos", "Rotation", "sleeping_pos", "CannotEnterHiveTicks", "TicksSincePollination", "CropsGrownSincePollination", "hive_pos", "Passengers", "leash", "UUID");
    }
    
    static class BeeData
    {
        private final Occupant occupant;
        private int exitTickCounter;
        private int ticksInHive;
        
        BeeData(final Occupant occupant) {
            this.occupant = occupant;
            this.ticksInHive = occupant.ticksInHive();
            this.exitTickCounter = this.ticksInHive;
        }
        
        public boolean tick() {
            ++this.ticksInHive;
            return this.exitTickCounter++ > this.occupant.minTicksInHive;
        }
        
        public Occupant toOccupant() {
            return new Occupant(this.occupant.entityData, this.ticksInHive, this.occupant.minTicksInHive);
        }
        
        public boolean hasNectar() {
            return this.occupant.entityData.getUnsafe().getBooleanOr("HasNectar", false);
        }
    }
    
    public enum BeeReleaseStatus
    {
        HONEY_DELIVERED, 
        BEE_RELEASED, 
        EMERGENCY;
    }
    
    record Occupant(TypedEntityData<EntityType<?>> entityData, int ticksInHive, int minTicksInHive) {
        public static final Codec<Occupant> CODEC;
        public static final Codec<List<Occupant>> LIST_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, Occupant> STREAM_CODEC;
        
        public static Occupant of(final Entity entity) {
            Occupant var5;
            try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(entity.problemPath(), BeehiveBlockEntity.LOGGER)) {
                final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, entity.registryAccess());
                entity.save(tagValueOutput);
                final List<String> ignored_BEE_TAGS = BeehiveBlockEntity.IGNORED_BEE_TAGS;
                final TagValueOutput obj = tagValueOutput;
                Objects.requireNonNull(obj);
                ignored_BEE_TAGS.forEach(obj::discard);
                final CompoundTag compoundTag = tagValueOutput.buildResult();
                final boolean booleanOr = compoundTag.getBooleanOr("HasNectar", false);
                var5 = new Occupant(TypedEntityData.of(entity.getType(), compoundTag), 0, booleanOr ? 2400 : 600);
            }
            return var5;
        }
        
        public static Occupant create(final int ticksInHive) {
            return new Occupant((TypedEntityData<EntityType<?>>)TypedEntityData.of(EntityType.BEE, new CompoundTag()), ticksInHive, 600);
        }
        
        public Entity createEntity(final Level level, final BlockPos pos) {
            final CompoundTag compoundTag = this.entityData.copyTagWithoutId();
            final List<String> ignored_BEE_TAGS = BeehiveBlockEntity.IGNORED_BEE_TAGS;
            final CompoundTag obj = compoundTag;
            Objects.requireNonNull(obj);
            ignored_BEE_TAGS.forEach(obj::remove);
            final Entity entity = EntityType.loadEntityRecursive(this.entityData.type(), compoundTag, level, EntitySpawnReason.LOAD, EntityProcessor.NOP);
            if (entity != null && entity.getType().is(EntityTypeTags.BEEHIVE_INHABITORS)) {
                entity.setNoGravity(true);
                if (entity instanceof final Bee bee) {
                    bee.setHivePos(pos);
                    setBeeReleaseData(this.ticksInHive, bee);
                }
                return entity;
            }
            return null;
        }
        
        private static void setBeeReleaseData(final int ticksInHive, final Bee bee) {
            if (!bee.ageLocked) {
                final int age = bee.getAge();
                if (age < 0) {
                    bee.setAge(Math.min(0, age + ticksInHive));
                }
                else if (age > 0) {
                    bee.setAge(Math.max(0, age - ticksInHive));
                }
                bee.setInLoveTime(Math.max(0, bee.getInLoveTime() - ticksInHive));
            }
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(TypedEntityData.codec(EntityType.CODEC).fieldOf("entity_data").forGetter(Occupant::entityData), Codec.INT.fieldOf("ticks_in_hive").forGetter(Occupant::ticksInHive), Codec.INT.fieldOf("min_ticks_in_hive").forGetter(Occupant::minTicksInHive)).apply(instance, Occupant::new));
            LIST_CODEC = Occupant.CODEC.listOf();
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, TypedEntityData<EntityType<?>>>)TypedEntityData.streamCodec((StreamCodec<? super B, EntityType<?>>)EntityType.STREAM_CODEC), Occupant::entityData, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, Occupant::ticksInHive, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, Occupant::minTicksInHive, Occupant::new);
        }
    }
}
