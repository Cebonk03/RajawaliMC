// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.entity.ai.Brain;
import java.util.Iterator;
import net.minecraft.world.entity.monster.zombie.Zombie;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.UUID;
import java.util.Optional;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;

public enum ConversionType permits ConversionType$1, ConversionType$2
{
    SINGLE(true) {
        @Override
        void convert(final Mob oldMob, final Mob newMob, final ConversionParams conversionParams) {
            final Entity firstPassenger = oldMob.getFirstPassenger();
            newMob.copyPosition(oldMob);
            newMob.setDeltaMovement(oldMob.getDeltaMovement());
            if (firstPassenger != null) {
                firstPassenger.stopRiding();
                firstPassenger.boardingCooldown = 0;
                for (final Entity entity : newMob.getPassengers()) {
                    entity.stopRiding();
                    entity.remove(Entity.RemovalReason.DISCARDED, EntityRemoveEvent.Cause.TRANSFORMATION);
                }
                firstPassenger.startRiding(newMob);
            }
            final Entity vehicle = oldMob.getVehicle();
            if (vehicle != null) {
                oldMob.stopRiding();
                newMob.startRiding(vehicle, false, false);
            }
            if (conversionParams.keepEquipment()) {
                for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
                    final ItemStack itemBySlot = oldMob.getItemBySlot(equipmentSlot);
                    if (!itemBySlot.isEmpty()) {
                        newMob.setItemSlot(equipmentSlot, itemBySlot.copyAndClear());
                        newMob.setDropChance(equipmentSlot, oldMob.getDropChances().byEquipment(equipmentSlot));
                    }
                }
            }
            newMob.fallDistance = oldMob.fallDistance;
            newMob.setSharedFlag(7, oldMob.isFallFlying());
            newMob.lastHurtByPlayerMemoryTime = oldMob.lastHurtByPlayerMemoryTime;
            newMob.hurtTime = oldMob.hurtTime;
            newMob.yBodyRot = oldMob.yBodyRot;
            newMob.setOnGround(oldMob.onGround());
            final Optional<BlockPos> sleepingPos = oldMob.getSleepingPos();
            Objects.requireNonNull(newMob);
            sleepingPos.ifPresent(newMob::setSleepingPos);
            Entity entity = oldMob.getLeashHolder();
            if (entity != null) {
                newMob.setLeashedTo(entity, true);
            }
            this.convertCommon(oldMob, newMob, conversionParams);
        }
    }, 
    SPLIT_ON_DEATH(false) {
        @Override
        void convert(final Mob oldMob, final Mob newMob, final ConversionParams conversionParams) {
            final Entity firstPassenger = oldMob.getFirstPassenger();
            if (firstPassenger != null) {
                firstPassenger.stopRiding();
            }
            final Entity leashHolder = oldMob.getLeashHolder();
            if (leashHolder != null) {
                oldMob.dropLeash();
            }
            newMob.aware = oldMob.aware;
            this.convertCommon(oldMob, newMob, conversionParams);
        }
    };
    
    private static final Set<DataComponentType<?>> COMPONENTS_TO_COPY;
    private final boolean discardAfterConversion;
    
    private ConversionType(final boolean discardAfterConversion) {
        this.discardAfterConversion = discardAfterConversion;
    }
    
    public boolean shouldDiscardAfterConversion() {
        return this.discardAfterConversion;
    }
    
    abstract void convert(final Mob p0, final Mob p1, final ConversionParams p2);
    
    void convertCommon(final Mob oldMob, final Mob newMob, final ConversionParams conversionParams) {
        newMob.setAbsorptionAmount(oldMob.getAbsorptionAmount());
        for (final MobEffectInstance mobEffectInstance : oldMob.getActiveEffects()) {
            newMob.addEffect(new MobEffectInstance(mobEffectInstance));
        }
        if (oldMob.isBaby()) {
            newMob.setBaby(true);
        }
        if (oldMob instanceof final AgeableMob ageableMob) {
            if (newMob instanceof final AgeableMob ageableMob2) {
                ageableMob2.setAge(ageableMob.getAge());
                ageableMob2.forcedAge = ageableMob.forcedAge;
                ageableMob2.forcedAgeTimer = ageableMob.forcedAgeTimer;
            }
        }
        final Brain<?> brain = oldMob.getBrain();
        final Brain<?> brain2 = newMob.getBrain();
        if (brain.checkMemory(MemoryModuleType.ANGRY_AT, MemoryStatus.REGISTERED) && brain.hasMemoryValue(MemoryModuleType.ANGRY_AT)) {
            brain2.setMemory(MemoryModuleType.ANGRY_AT, (Optional<? extends UUID>)brain.getMemory((MemoryModuleType<? extends U>)MemoryModuleType.ANGRY_AT));
        }
        if (conversionParams.preserveCanPickUpLoot()) {
            newMob.setCanPickUpLoot(oldMob.canPickUpLoot());
        }
        newMob.setLeftHanded(oldMob.isLeftHanded());
        newMob.setNoAi(oldMob.isNoAi());
        if (oldMob.isPersistenceRequired()) {
            newMob.setPersistenceRequired();
        }
        newMob.setCustomNameVisible(oldMob.isCustomNameVisible());
        newMob.setSharedFlagOnFire(oldMob.isOnFire());
        newMob.setInvulnerable(oldMob.isInvulnerable());
        newMob.setNoGravity(oldMob.isNoGravity());
        newMob.setPortalCooldown(oldMob.getPortalCooldown());
        newMob.setSilent(oldMob.isSilent());
        final Set<String> tags = oldMob.getTags();
        Objects.requireNonNull(newMob);
        tags.forEach(newMob::addTag);
        for (final DataComponentType<?> dataComponentType : ConversionType.COMPONENTS_TO_COPY) {
            copyComponent(oldMob, newMob, dataComponentType);
        }
        if (conversionParams.team() != null) {
            final Scoreboard scoreboard = newMob.level().getScoreboard();
            scoreboard.addPlayerToTeam(newMob.getStringUUID(), conversionParams.team());
            if (oldMob.getTeam() != null && oldMob.getTeam() == conversionParams.team()) {
                scoreboard.removePlayerFromTeam(oldMob.getStringUUID(), oldMob.getTeam());
            }
        }
        if (oldMob instanceof final Zombie zombie) {
            if (zombie.canBreakDoors() && newMob instanceof Zombie) {
                final Zombie zombie2 = (Zombie)newMob;
                zombie2.setCanBreakDoors(true);
            }
        }
    }
    
    private static <T> void copyComponent(final Mob oldMob, final Mob newMob, final DataComponentType<T> component) {
        final T object = oldMob.get((DataComponentType<? extends T>)component);
        if (object != null) {
            newMob.setComponent(component, object);
        }
    }
    
    static {
        COMPONENTS_TO_COPY = Set.of(DataComponents.CUSTOM_NAME, (DataComponentType<Component>)DataComponents.CUSTOM_DATA);
    }
}
