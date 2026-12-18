// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.MapCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.HolderGetter;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function16;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.scores.Team;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.SlotProvider;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.stream.Stream;
import java.util.List;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.util.Optional;

record EntityPredicate(Optional<EntityTypePredicate> entityType, Optional<DistancePredicate> distanceToPlayer, Optional<MovementPredicate> movement, LocationWrapper location, Optional<MobEffectsPredicate> effects, Optional<NbtPredicate> nbt, Optional<EntityFlagsPredicate> flags, Optional<EntityEquipmentPredicate> equipment, Optional<EntitySubPredicate> subPredicate, Optional<Integer> periodicTick, Optional<EntityPredicate> vehicle, Optional<EntityPredicate> passenger, Optional<EntityPredicate> targetedEntity, Optional<String> team, Optional<SlotsPredicate> slots, DataComponentMatchers components) {
    public static final Codec<EntityPredicate> CODEC;
    public static final Codec<ContextAwarePredicate> ADVANCEMENT_CODEC;
    
    public static ContextAwarePredicate wrap(final Builder builder) {
        return wrap(builder.build());
    }
    
    public static Optional<ContextAwarePredicate> wrap(final Optional<EntityPredicate> predicate) {
        return predicate.map((Function<? super EntityPredicate, ? extends ContextAwarePredicate>)EntityPredicate::wrap);
    }
    
    public static List<ContextAwarePredicate> wrap(final Builder... builders) {
        return Stream.of(builders).map((Function<? super Builder, ? extends ContextAwarePredicate>)EntityPredicate::wrap).toList();
    }
    
    public static ContextAwarePredicate wrap(final EntityPredicate predicate) {
        final LootItemCondition lootItemCondition = LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, predicate).build();
        return new ContextAwarePredicate(List.of(lootItemCondition));
    }
    
    public boolean matches(final ServerPlayer player, final Entity entity) {
        return this.matches(player.level(), player.position(), entity);
    }
    
    public boolean matches(final ServerLevel level, final Vec3 position, final Entity entity) {
        if (entity == null) {
            return false;
        }
        if (this.entityType.isPresent() && !this.entityType.get().matches(entity.getType())) {
            return false;
        }
        if (position == null) {
            if (this.distanceToPlayer.isPresent()) {
                return false;
            }
        }
        else if (this.distanceToPlayer.isPresent() && !this.distanceToPlayer.get().matches(position.x, position.y, position.z, entity.getX(), entity.getY(), entity.getZ())) {
            return false;
        }
        if (this.movement.isPresent()) {
            final Vec3 knownMovement = entity.getKnownMovement();
            final Vec3 vec3 = knownMovement.scale(20.0);
            if (!this.movement.get().matches(vec3.x, vec3.y, vec3.z, entity.fallDistance)) {
                return false;
            }
        }
        if (this.location.located.isPresent() && !this.location.located.get().matches(level, entity.getX(), entity.getY(), entity.getZ())) {
            return false;
        }
        if (this.location.steppingOn.isPresent()) {
            final Vec3 knownMovement = Vec3.atCenterOf(entity.getOnPos());
            if (!entity.onGround() || !this.location.steppingOn.get().matches(level, knownMovement.x(), knownMovement.y(), knownMovement.z())) {
                return false;
            }
        }
        if (this.location.affectsMovement.isPresent()) {
            final Vec3 knownMovement = Vec3.atCenterOf(entity.getBlockPosBelowThatAffectsMyMovement());
            if (!this.location.affectsMovement.get().matches(level, knownMovement.x(), knownMovement.y(), knownMovement.z())) {
                return false;
            }
        }
        if (this.effects.isPresent() && !this.effects.get().matches(entity)) {
            return false;
        }
        if (this.flags.isPresent() && !this.flags.get().matches(entity)) {
            return false;
        }
        if (this.equipment.isPresent() && !this.equipment.get().matches(entity)) {
            return false;
        }
        if (this.subPredicate.isPresent() && !this.subPredicate.get().matches(entity, level, position)) {
            return false;
        }
        if (this.vehicle.isPresent() && !this.vehicle.get().matches(level, position, entity.getVehicle())) {
            return false;
        }
        if (this.passenger.isPresent() && entity.getPassengers().stream().noneMatch(entity1 -> this.passenger.get().matches(level, position, entity1))) {
            return false;
        }
        if (this.targetedEntity.isPresent() && !this.targetedEntity.get().matches(level, position, (entity instanceof Mob) ? ((Mob)entity).getTarget() : null)) {
            return false;
        }
        if (this.periodicTick.isPresent() && entity.tickCount % this.periodicTick.get() != 0) {
            return false;
        }
        if (this.team.isPresent()) {
            final Team team = entity.getTeam();
            if (team == null || !this.team.get().equals(team.getName())) {
                return false;
            }
        }
        return (!this.slots.isPresent() || this.slots.get().matches(entity)) && this.components.test(entity) && (this.nbt.isEmpty() || this.nbt.get().matches(entity));
    }
    
    public static LootContext createContext(final ServerPlayer player, final Entity entity) {
        final LootParams lootParams = new LootParams.Builder(player.level()).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ORIGIN, player.position()).create(LootContextParamSets.ADVANCEMENT_ENTITY);
        return new LootContext.Builder(lootParams).create(Optional.empty());
    }
    
    static {
        CODEC = Codec.recursive("EntityPredicate", codec -> RecordCodecBuilder.create(instance -> instance.group(EntityTypePredicate.CODEC.optionalFieldOf("type").forGetter(EntityPredicate::entityType), DistancePredicate.CODEC.optionalFieldOf("distance").forGetter(EntityPredicate::distanceToPlayer), MovementPredicate.CODEC.optionalFieldOf("movement").forGetter(EntityPredicate::movement), LocationWrapper.CODEC.forGetter(EntityPredicate::location), MobEffectsPredicate.CODEC.optionalFieldOf("effects").forGetter(EntityPredicate::effects), NbtPredicate.CODEC.optionalFieldOf("nbt").forGetter(EntityPredicate::nbt), EntityFlagsPredicate.CODEC.optionalFieldOf("flags").forGetter(EntityPredicate::flags), EntityEquipmentPredicate.CODEC.optionalFieldOf("equipment").forGetter(EntityPredicate::equipment), EntitySubPredicate.CODEC.optionalFieldOf("type_specific").forGetter(EntityPredicate::subPredicate), ExtraCodecs.POSITIVE_INT.optionalFieldOf("periodic_tick").forGetter(EntityPredicate::periodicTick), codec.optionalFieldOf("vehicle").forGetter(EntityPredicate::vehicle), codec.optionalFieldOf("passenger").forGetter(EntityPredicate::passenger), codec.optionalFieldOf("targeted_entity").forGetter(EntityPredicate::targetedEntity), Codec.STRING.optionalFieldOf("team").forGetter(EntityPredicate::team), SlotsPredicate.CODEC.optionalFieldOf("slots").forGetter(EntityPredicate::slots), DataComponentMatchers.CODEC.forGetter(EntityPredicate::components)).apply(instance, EntityPredicate::new)));
        ADVANCEMENT_CODEC = Codec.withAlternative(ContextAwarePredicate.CODEC, EntityPredicate.CODEC, EntityPredicate::wrap);
    }
    
    public static class Builder
    {
        private Optional<EntityTypePredicate> entityType;
        private Optional<DistancePredicate> distanceToPlayer;
        private Optional<MovementPredicate> movement;
        private Optional<LocationPredicate> located;
        private Optional<LocationPredicate> steppingOnLocation;
        private Optional<LocationPredicate> movementAffectedBy;
        private Optional<MobEffectsPredicate> effects;
        private Optional<NbtPredicate> nbt;
        private Optional<EntityFlagsPredicate> flags;
        private Optional<EntityEquipmentPredicate> equipment;
        private Optional<EntitySubPredicate> subPredicate;
        private Optional<Integer> periodicTick;
        private Optional<EntityPredicate> vehicle;
        private Optional<EntityPredicate> passenger;
        private Optional<EntityPredicate> targetedEntity;
        private Optional<String> team;
        private Optional<SlotsPredicate> slots;
        private DataComponentMatchers components;
        
        public Builder() {
            this.entityType = Optional.empty();
            this.distanceToPlayer = Optional.empty();
            this.movement = Optional.empty();
            this.located = Optional.empty();
            this.steppingOnLocation = Optional.empty();
            this.movementAffectedBy = Optional.empty();
            this.effects = Optional.empty();
            this.nbt = Optional.empty();
            this.flags = Optional.empty();
            this.equipment = Optional.empty();
            this.subPredicate = Optional.empty();
            this.periodicTick = Optional.empty();
            this.vehicle = Optional.empty();
            this.passenger = Optional.empty();
            this.targetedEntity = Optional.empty();
            this.team = Optional.empty();
            this.slots = Optional.empty();
            this.components = DataComponentMatchers.ANY;
        }
        
        public static Builder entity() {
            return new Builder();
        }
        
        public Builder of(final HolderGetter<EntityType<?>> entityTypeRegistry, final EntityType<?> entityType) {
            this.entityType = Optional.of(EntityTypePredicate.of(entityTypeRegistry, entityType));
            return this;
        }
        
        public Builder of(final HolderGetter<EntityType<?>> entityTypeRegistry, final TagKey<EntityType<?>> entityTypeTag) {
            this.entityType = Optional.of(EntityTypePredicate.of(entityTypeRegistry, entityTypeTag));
            return this;
        }
        
        public Builder entityType(final EntityTypePredicate entityType) {
            this.entityType = Optional.of(entityType);
            return this;
        }
        
        public Builder distance(final DistancePredicate distanceToPlayer) {
            this.distanceToPlayer = Optional.of(distanceToPlayer);
            return this;
        }
        
        public Builder moving(final MovementPredicate movement) {
            this.movement = Optional.of(movement);
            return this;
        }
        
        public Builder located(final LocationPredicate.Builder location) {
            this.located = Optional.of(location.build());
            return this;
        }
        
        public Builder steppingOn(final LocationPredicate.Builder steppingOnLocation) {
            this.steppingOnLocation = Optional.of(steppingOnLocation.build());
            return this;
        }
        
        public Builder movementAffectedBy(final LocationPredicate.Builder movementAffectedBy) {
            this.movementAffectedBy = Optional.of(movementAffectedBy.build());
            return this;
        }
        
        public Builder effects(final MobEffectsPredicate.Builder effects) {
            this.effects = effects.build();
            return this;
        }
        
        public Builder nbt(final NbtPredicate nbt) {
            this.nbt = Optional.of(nbt);
            return this;
        }
        
        public Builder flags(final EntityFlagsPredicate.Builder flags) {
            this.flags = Optional.of(flags.build());
            return this;
        }
        
        public Builder equipment(final EntityEquipmentPredicate.Builder equipment) {
            this.equipment = Optional.of(equipment.build());
            return this;
        }
        
        public Builder equipment(final EntityEquipmentPredicate equipment) {
            this.equipment = Optional.of(equipment);
            return this;
        }
        
        public Builder subPredicate(final EntitySubPredicate subPredicate) {
            this.subPredicate = Optional.of(subPredicate);
            return this;
        }
        
        public Builder periodicTick(final int periodicTick) {
            this.periodicTick = Optional.of(periodicTick);
            return this;
        }
        
        public Builder vehicle(final Builder vehicle) {
            this.vehicle = Optional.of(vehicle.build());
            return this;
        }
        
        public Builder passenger(final Builder passenger) {
            this.passenger = Optional.of(passenger.build());
            return this;
        }
        
        public Builder targetedEntity(final Builder targetedEntity) {
            this.targetedEntity = Optional.of(targetedEntity.build());
            return this;
        }
        
        public Builder team(final String team) {
            this.team = Optional.of(team);
            return this;
        }
        
        public Builder slots(final SlotsPredicate slots) {
            this.slots = Optional.of(slots);
            return this;
        }
        
        public Builder components(final DataComponentMatchers components) {
            this.components = components;
            return this;
        }
        
        public EntityPredicate build() {
            return new EntityPredicate(this.entityType, this.distanceToPlayer, this.movement, new LocationWrapper(this.located, this.steppingOnLocation, this.movementAffectedBy), this.effects, this.nbt, this.flags, this.equipment, this.subPredicate, this.periodicTick, this.vehicle, this.passenger, this.targetedEntity, this.team, this.slots, this.components);
        }
    }
    
    record LocationWrapper(Optional<LocationPredicate> located, Optional<LocationPredicate> steppingOn, Optional<LocationPredicate> affectsMovement) {
        public static final MapCodec<LocationWrapper> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LocationPredicate.CODEC.optionalFieldOf("location").forGetter(LocationWrapper::located), LocationPredicate.CODEC.optionalFieldOf("stepping_on").forGetter(LocationWrapper::steppingOn), LocationPredicate.CODEC.optionalFieldOf("movement_affected_by").forGetter(LocationWrapper::affectsMovement)).apply(instance, LocationWrapper::new));
        }
    }
}
