// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.equine;

import com.mojang.serialization.codecs.PrimitiveCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.LlamaFollowCaravanGoal;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class Llama extends AbstractChestedHorse implements RangedAttackMob
{
    private static final int MAX_STRENGTH = 5;
    public static final EntityDataAccessor<Integer> DATA_STRENGTH_ID;
    public static final EntityDataAccessor<Integer> DATA_VARIANT_ID;
    private static final EntityDimensions BABY_DIMENSIONS;
    boolean didSpit;
    private Llama caravanHead;
    public Llama caravanTail;
    
    public Llama(final EntityType<? extends Llama> type, final Level level) {
        super(type, level);
        this.getNavigation().setRequiredPathLength(40.0f);
        super.maxDomestication = 30;
    }
    
    public boolean isTraderLlama() {
        return false;
    }
    
    public void setStrength(final int strength) {
        super.entityData.set(Llama.DATA_STRENGTH_ID, Math.max(1, Math.min(5, strength)));
    }
    
    private void setRandomStrength(final RandomSource random) {
        final int i = (random.nextFloat() < 0.04f) ? 5 : 3;
        this.setStrength(1 + random.nextInt(i));
    }
    
    public int getStrength() {
        return super.entityData.get(Llama.DATA_STRENGTH_ID);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Variant", Variant.LEGACY_CODEC, this.getVariant());
        output.putInt("Strength", this.getStrength());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setStrength(input.getIntOr("Strength", 0));
        super.readAdditionalSaveData(input);
        this.setVariant(input.read("Variant", Variant.LEGACY_CODEC).orElse(Variant.DEFAULT));
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(1, new RunAroundLikeCrazyGoal(this, 1.2));
        super.goalSelector.addGoal(2, new LlamaFollowCaravanGoal(this, 2.0999999046325684));
        super.goalSelector.addGoal(3, new RangedAttackGoal(this, 1.25, 40, 20.0f));
        super.goalSelector.addGoal(3, new PanicGoal(this, 1.2));
        super.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
        super.goalSelector.addGoal(5, new TemptGoal(this, 1.25, GlobalTemptationLookup.LLAMA_TEMPT_ITEMS, false));
        super.goalSelector.addGoal(6, new FollowParentGoal(this, 1.0));
        super.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7));
        super.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0f));
        super.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        super.targetSelector.addGoal(1, new LlamaHurtByTargetGoal(this));
        super.targetSelector.addGoal(2, new LlamaAttackWolfGoal(this));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return AbstractChestedHorse.createBaseChestedHorseAttributes();
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Llama.DATA_STRENGTH_ID, 0);
        builder.define(Llama.DATA_VARIANT_ID, 0);
    }
    
    public Variant getVariant() {
        return Variant.byId(super.entityData.get(Llama.DATA_VARIANT_ID));
    }
    
    public void setVariant(final Variant variant) {
        super.entityData.set(Llama.DATA_VARIANT_ID, variant.id);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.LLAMA_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.LLAMA_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.LLAMA_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.LLAMA_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.LLAMA_FOOD);
    }
    
    @Override
    protected boolean handleEating(final Player player, final ItemStack stack) {
        int i = 0;
        int i2 = 0;
        float f = 0.0f;
        boolean flag = false;
        if (stack.is(Items.WHEAT)) {
            i = 10;
            i2 = 3;
            f = 2.0f;
        }
        else if (stack.is(Blocks.HAY_BLOCK.asItem())) {
            i = 90;
            i2 = 6;
            f = 10.0f;
            if (this.isTamed() && this.getAge() == 0 && this.canFallInLove()) {
                flag = true;
                this.setInLove(player, stack.copy());
            }
        }
        if (this.getHealth() < this.getMaxHealth() && f > 0.0f) {
            this.heal(f, EntityRegainHealthEvent.RegainReason.EATING);
            flag = true;
        }
        if (this.isBaby() && i > 0) {
            this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
            if (!this.level().isClientSide()) {
                this.ageUp(i);
                flag = true;
            }
        }
        if (i2 > 0 && (flag || !this.isTamed()) && this.getTemper() < this.getMaxTemper() && !this.level().isClientSide()) {
            this.modifyTemper(i2);
            flag = true;
        }
        if (flag && !this.isSilent()) {
            final SoundEvent eatingSound = this.getEatingSound();
            if (eatingSound != null) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), this.getEatingSound(), this.getSoundSource(), 1.0f, 1.0f + (super.random.nextFloat() - super.random.nextFloat()) * 0.2f);
            }
        }
        return flag;
    }
    
    @Override
    public boolean isImmobile() {
        return this.isDeadOrDying() || this.isEating();
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        this.setRandomStrength(random);
        Variant variant;
        if (spawnGroupData instanceof final LlamaGroupData llamaGroupData) {
            variant = llamaGroupData.variant;
        }
        else {
            variant = Util.getRandom(Variant.values(), random);
            spawnGroupData = new LlamaGroupData(variant);
        }
        this.setVariant(variant);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    protected boolean canPerformRearing() {
        return false;
    }
    
    @Override
    protected SoundEvent getAngrySound() {
        return SoundEvents.LLAMA_ANGRY;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.LLAMA_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.LLAMA_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.LLAMA_DEATH;
    }
    
    @Override
    protected SoundEvent getEatingSound() {
        return SoundEvents.LLAMA_EAT;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.LLAMA_STEP, 0.15f, 1.0f);
    }
    
    @Override
    protected void playChestEquipsSound() {
        this.playSound(SoundEvents.LLAMA_CHEST, 1.0f, (super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f);
    }
    
    @Override
    public int getInventoryColumns() {
        return this.hasChest() ? this.getStrength() : 0;
    }
    
    @Override
    public boolean canUseSlot(final EquipmentSlot slot) {
        return true;
    }
    
    @Override
    public int getMaxTemper() {
        return super.getMaxTemper();
    }
    
    @Override
    public boolean canMate(final Animal otherAnimal) {
        return otherAnimal != this && otherAnimal instanceof Llama && this.canParent() && ((Llama)otherAnimal).canParent();
    }
    
    @Override
    public Llama getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Llama llama = this.makeNewLlama();
        if (llama != null) {
            this.setOffspringAttributes(partner, llama);
            final Llama llama2 = (Llama)partner;
            int i = super.random.nextInt(Math.max(this.getStrength(), llama2.getStrength())) + 1;
            if (super.random.nextFloat() < 0.03f) {
                ++i;
            }
            llama.setStrength(i);
            llama.setVariant(super.random.nextBoolean() ? this.getVariant() : llama2.getVariant());
        }
        return llama;
    }
    
    protected Llama makeNewLlama() {
        return EntityType.LLAMA.create(this.level(), EntitySpawnReason.BREEDING);
    }
    
    private void spit(final LivingEntity target) {
        final LlamaSpit llamaSpit = new LlamaSpit(this.level(), this);
        final double d = target.getX() - this.getX();
        final double d2 = target.getY(0.3333333333333333) - llamaSpit.getY();
        final double d3 = target.getZ() - this.getZ();
        final double d4 = Math.sqrt(d * d + d3 * d3) * 0.20000000298023224;
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            Projectile.spawnProjectileUsingShoot(llamaSpit, serverLevel, ItemStack.EMPTY, d, d2 + d4, d3, 1.5f, 10.0f);
        }
        if (!this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LLAMA_SPIT, this.getSoundSource(), 1.0f, 1.0f + (super.random.nextFloat() - super.random.nextFloat()) * 0.2f);
        }
        this.didSpit = true;
    }
    
    void setDidSpit(final boolean didSpit) {
        this.didSpit = didSpit;
    }
    
    @Override
    public boolean causeFallDamage(final double fallDistance, final float damageMultiplier, final DamageSource damageSource) {
        final int i = this.calculateFallDamage(fallDistance, damageMultiplier);
        if (i <= 0) {
            return false;
        }
        if (fallDistance >= 6.0) {
            this.hurt(damageSource, (float)i);
            this.propagateFallToPassengers(fallDistance, damageMultiplier, damageSource);
        }
        this.playBlockFallSound();
        return true;
    }
    
    public void leaveCaravan() {
        if (this.caravanHead != null) {
            this.caravanHead.caravanTail = null;
        }
        this.caravanHead = null;
    }
    
    public void joinCaravan(final Llama caravanHead) {
        this.caravanHead = caravanHead;
        this.caravanHead.caravanTail = this;
    }
    
    public boolean hasCaravanTail() {
        return this.caravanTail != null;
    }
    
    public boolean inCaravan() {
        return this.caravanHead != null;
    }
    
    public Llama getCaravanHead() {
        return this.caravanHead;
    }
    
    @Override
    protected double followLeashSpeed() {
        return 2.0;
    }
    
    @Override
    public boolean supportQuadLeash() {
        return false;
    }
    
    @Override
    protected void followMommy(final ServerLevel level) {
        if (!this.inCaravan() && this.isBaby()) {
            super.followMommy(level);
        }
    }
    
    @Override
    public boolean canEatGrass() {
        return false;
    }
    
    @Override
    public void performRangedAttack(final LivingEntity target, final float distanceFactor) {
        this.spit(target);
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.75 * this.getEyeHeight(), this.getBbWidth() * 0.5);
    }
    
    @Override
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? Llama.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    @Override
    protected Vec3 getPassengerAttachmentPoint(final Entity entity, final EntityDimensions dimensions, final float partialTick) {
        return Entity.getDefaultPassengerAttachmentPoint(this, entity, dimensions.attachments());
    }
    
    static {
        DATA_STRENGTH_ID = SynchedEntityData.defineId(Llama.class, EntityDataSerializers.INT);
        DATA_VARIANT_ID = SynchedEntityData.defineId(Llama.class, EntityDataSerializers.INT);
        BABY_DIMENSIONS = EntityType.LLAMA.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, EntityType.LLAMA.getHeight() - 0.8125f, -0.3f)).scale(0.5f);
    }
    
    static class LlamaAttackWolfGoal extends NearestAttackableTargetGoal<Wolf>
    {
        public LlamaAttackWolfGoal(final Llama llama) {
            super(llama, Wolf.class, 16, false, true, (entity, level) -> !((Wolf)entity).isTame());
        }
        
        @Override
        protected double getFollowDistance() {
            return super.getFollowDistance() * 0.25;
        }
    }
    
    static class LlamaGroupData extends AgeableMobGroupData
    {
        public final Variant variant;
        
        LlamaGroupData(final Variant variant) {
            super(true);
            this.variant = variant;
        }
    }
    
    static class LlamaHurtByTargetGoal extends HurtByTargetGoal
    {
        public LlamaHurtByTargetGoal(final Llama llama) {
            super(llama, (Class<?>[])new Class[0]);
        }
        
        @Override
        public boolean canContinueToUse() {
            final Mob mob = super.mob;
            if (mob instanceof final Llama llama) {
                if (llama.didSpit) {
                    llama.setDidSpit(false);
                    return false;
                }
            }
            return super.canContinueToUse();
        }
    }
    
    public enum Variant implements StringRepresentable
    {
        CREAMY(0, "creamy"), 
        WHITE(1, "white"), 
        BROWN(2, "brown"), 
        GRAY(3, "gray");
        
        public static final Variant DEFAULT;
        private static final IntFunction<Variant> BY_ID;
        public static final Codec<Variant> CODEC;
        @Deprecated
        public static final Codec<Variant> LEGACY_CODEC;
        public static final StreamCodec<ByteBuf, Variant> STREAM_CODEC;
        final int id;
        private final String name;
        
        private Variant(final int id, final String name) {
            this.id = id;
            this.name = name;
        }
        
        public int getId() {
            return this.id;
        }
        
        public static Variant byId(final int id) {
            return Variant.BY_ID.apply(id);
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            DEFAULT = Variant.CREAMY;
            BY_ID = ByIdMap.continuous(Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.CLAMP);
            CODEC = StringRepresentable.fromEnum(Variant::values);
            final PrimitiveCodec<Integer> int1 = Codec.INT;
            final IntFunction<Variant> by_ID = Variant.BY_ID;
            Objects.requireNonNull(by_ID);
            LEGACY_CODEC = int1.xmap((Function<? super Object, ?>)by_ID::apply, (Function<? super Object, ?>)Variant::getId);
            STREAM_CODEC = ByteBufCodecs.idMapper(Variant.BY_ID, Variant::getId);
        }
    }
}
