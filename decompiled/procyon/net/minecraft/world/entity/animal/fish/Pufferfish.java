// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.fish;

import java.util.List;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import java.util.Iterator;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import io.papermc.paper.event.entity.PufferFishStateChangeEvent;
import org.bukkit.entity.PufferFish;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.network.syncher.EntityDataAccessor;

public class Pufferfish extends AbstractFish
{
    public static final EntityDataAccessor<Integer> PUFF_STATE;
    int inflateCounter;
    int deflateTimer;
    private static final TargetingConditions.Selector SCARY_MOB;
    static final TargetingConditions TARGETING_CONDITIONS;
    public static final int STATE_SMALL = 0;
    public static final int STATE_MID = 1;
    public static final int STATE_FULL = 2;
    private static final int DEFAULT_PUFF_STATE = 0;
    
    public Pufferfish(final EntityType<? extends Pufferfish> type, final Level level) {
        super(type, level);
        this.refreshDimensions();
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Pufferfish.PUFF_STATE, 0);
    }
    
    public int getPuffState() {
        return super.entityData.get(Pufferfish.PUFF_STATE);
    }
    
    public void setPuffState(final int puffState) {
        super.entityData.set(Pufferfish.PUFF_STATE, puffState);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Pufferfish.PUFF_STATE.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("PuffState", this.getPuffState());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setPuffState(Math.min(input.getIntOr("PuffState", 0), 2));
    }
    
    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(Items.PUFFERFISH_BUCKET);
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        super.goalSelector.addGoal(1, new PufferfishPuffGoal(this));
    }
    
    @Override
    public void tick() {
        if (!this.level().isClientSide() && this.isAlive() && this.isEffectiveAi()) {
            if (this.inflateCounter > 0) {
                boolean increase = true;
                if (this.getPuffState() == 0) {
                    if (new PufferFishStateChangeEvent((PufferFish)this.getBukkitEntity(), 1).callEvent()) {
                        this.makeSound(SoundEvents.PUFFER_FISH_BLOW_UP);
                        this.setPuffState(1);
                    }
                    else {
                        increase = false;
                    }
                }
                else if (this.inflateCounter > 40 && this.getPuffState() == 1) {
                    if (new PufferFishStateChangeEvent((PufferFish)this.getBukkitEntity(), 2).callEvent()) {
                        this.makeSound(SoundEvents.PUFFER_FISH_BLOW_UP);
                        this.setPuffState(2);
                    }
                    else {
                        increase = false;
                    }
                }
                if (increase) {
                    ++this.inflateCounter;
                }
            }
            else if (this.getPuffState() != 0) {
                boolean increase = true;
                if (this.deflateTimer > 60 && this.getPuffState() == 2) {
                    if (new PufferFishStateChangeEvent((PufferFish)this.getBukkitEntity(), 1).callEvent()) {
                        this.makeSound(SoundEvents.PUFFER_FISH_BLOW_OUT);
                        this.setPuffState(1);
                    }
                    else {
                        increase = false;
                    }
                }
                else if (this.deflateTimer > 100 && this.getPuffState() == 1) {
                    if (new PufferFishStateChangeEvent((PufferFish)this.getBukkitEntity(), 0).callEvent()) {
                        this.makeSound(SoundEvents.PUFFER_FISH_BLOW_OUT);
                        this.setPuffState(0);
                    }
                    else {
                        increase = false;
                    }
                }
                if (increase) {
                    ++this.deflateTimer;
                }
            }
        }
        super.tick();
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.isAlive() && this.getPuffState() > 0) {
                for (final Mob mob : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(0.3), mob1 -> Pufferfish.TARGETING_CONDITIONS.test(serverLevel, this, mob1))) {
                    if (mob.isAlive()) {
                        this.touch(serverLevel, mob);
                    }
                }
            }
        }
    }
    
    private void touch(final ServerLevel level, final Mob mob) {
        final int puffState = this.getPuffState();
        if (mob.hurtServer(level, this.damageSources().mobAttack(this), (float)(1 + puffState))) {
            mob.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * puffState, 0), this, EntityPotionEffectEvent.Cause.ATTACK);
            this.playSound(SoundEvents.PUFFER_FISH_STING, 1.0f, 1.0f);
        }
    }
    
    @Override
    public void playerTouch(final Player entity) {
        final int puffState = this.getPuffState();
        if (entity instanceof final ServerPlayer serverPlayer) {
            if (puffState > 0 && entity.hurtServer(serverPlayer.level(), this.damageSources().mobAttack(this), (float)(1 + puffState))) {
                if (!this.isSilent()) {
                    serverPlayer.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.PUFFER_FISH_STING, 0.0f));
                }
                entity.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * puffState, 0), this, EntityPotionEffectEvent.Cause.ATTACK);
            }
        }
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.PUFFER_FISH_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.PUFFER_FISH_HURT;
    }
    
    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.PUFFER_FISH_FLOP;
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return super.getDefaultDimensions(pose).scale(getScale(this.getPuffState()));
    }
    
    private static float getScale(final int puffState) {
        switch (puffState) {
            case 0: {
                return 0.5f;
            }
            case 1: {
                return 0.7f;
            }
            default: {
                return 1.0f;
            }
        }
    }
    
    static {
        PUFF_STATE = SynchedEntityData.defineId(Pufferfish.class, EntityDataSerializers.INT);
        SCARY_MOB = ((entity, level) -> {
            if (entity instanceof final Player player) {
                if (!(!player.isCreative())) {
                    return 0 != 0;
                }
            }
            final boolean b;
            if (!entity.getType().is(EntityTypeTags.NOT_SCARY_FOR_PUFFERFISH)) {
                return b;
            }
            return b;
        });
        TARGETING_CONDITIONS = TargetingConditions.forNonCombat().ignoreInvisibilityTesting().ignoreLineOfSight().selector(Pufferfish.SCARY_MOB);
    }
    
    static class PufferfishPuffGoal extends Goal
    {
        private final Pufferfish fish;
        
        public PufferfishPuffGoal(final Pufferfish fish) {
            this.fish = fish;
        }
        
        @Override
        public boolean canUse() {
            final List<LivingEntity> entitiesOfClass = this.fish.level().getEntitiesOfClass(LivingEntity.class, this.fish.getBoundingBox().inflate(2.0), entity -> Pufferfish.TARGETING_CONDITIONS.test(Goal.getServerLevel(this.fish), this.fish, entity));
            return !entitiesOfClass.isEmpty();
        }
        
        @Override
        public void start() {
            this.fish.inflateCounter = 1;
            this.fish.deflateTimer = 0;
        }
        
        @Override
        public void stop() {
            this.fish.inflateCounter = 0;
        }
    }
}
