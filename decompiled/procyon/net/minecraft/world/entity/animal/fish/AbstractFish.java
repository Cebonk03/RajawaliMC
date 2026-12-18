// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.fish;

import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.Bucketable;

public abstract class AbstractFish extends WaterAnimal implements Bucketable
{
    public static final EntityDataAccessor<Boolean> FROM_BUCKET;
    private static final boolean DEFAULT_FROM_BUCKET = false;
    
    public AbstractFish(final EntityType<? extends AbstractFish> type, final Level level) {
        super(type, level);
        super.moveControl = new FishMoveControl(this);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 3.0);
    }
    
    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.fromBucket();
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return !this.fromBucket() && !this.hasCustomName();
    }
    
    @Override
    public int getMaxSpawnClusterSize() {
        return 8;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(AbstractFish.FROM_BUCKET, false);
    }
    
    @Override
    public boolean fromBucket() {
        return super.entityData.get(AbstractFish.FROM_BUCKET);
    }
    
    @Override
    public void setFromBucket(final boolean fromBucket) {
        super.entityData.set(AbstractFish.FROM_BUCKET, fromBucket);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("FromBucket", this.fromBucket());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setFromBucket(input.getBooleanOr("FromBucket", false));
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        super.goalSelector.addGoal(0, new PanicGoal(this, 1.25));
        super.goalSelector.addGoal(2, new AvoidEntityGoal<Object>(this, Player.class, 8.0f, 1.6, 1.4, EntitySelector.NO_SPECTATORS));
        super.goalSelector.addGoal(4, new FishSwimGoal(this));
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new WaterBoundPathNavigation(this, level);
    }
    
    @Override
    protected void travelInWater(final Vec3 travelVector, final double gravity, final boolean isFalling, final double previousY) {
        this.moveRelative(0.01f, travelVector);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        if (this.getTarget() == null) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
        }
    }
    
    @Override
    public void aiStep() {
        if (!this.isInWater() && this.onGround() && super.verticalCollision) {
            this.setDeltaMovement(this.getDeltaMovement().add((super.random.nextFloat() * 2.0f - 1.0f) * 0.05f, 0.4000000059604645, (super.random.nextFloat() * 2.0f - 1.0f) * 0.05f));
            this.setOnGround(false);
            super.needsSync = true;
            this.makeSound(this.getFlopSound());
        }
        super.aiStep();
    }
    
    @Override
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElse(super.mobInteract(player, hand));
    }
    
    @Override
    public void saveToBucketTag(final ItemStack stack) {
        Bucketable.saveDefaultDataToBucketTag(this, stack);
    }
    
    @Override
    public void loadFromBucketTag(final CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
    }
    
    @Override
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }
    
    protected boolean canRandomSwim() {
        return true;
    }
    
    protected abstract SoundEvent getFlopSound();
    
    @Override
    public SoundEvent getSwimSound() {
        return SoundEvents.FISH_SWIM;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
    }
    
    static {
        FROM_BUCKET = SynchedEntityData.defineId(AbstractFish.class, EntityDataSerializers.BOOLEAN);
    }
    
    static class FishMoveControl extends MoveControl
    {
        private final AbstractFish fish;
        
        FishMoveControl(final AbstractFish mob) {
            super(mob);
            this.fish = mob;
        }
        
        @Override
        public void tick() {
            if (this.fish.isEyeInWater) {
                this.fish.setDeltaMovement(this.fish.getDeltaMovement().add(0.0, 0.005, 0.0));
            }
            if (super.operation == Operation.MOVE_TO && !this.fish.getNavigation().isDone()) {
                final float f = (float)(super.speedModifier * this.fish.getAttributeValue(Attributes.MOVEMENT_SPEED));
                this.fish.setSpeed(Mth.lerp(0.125f, this.fish.getSpeed(), f));
                final double d = super.wantedX - this.fish.getX();
                final double d2 = super.wantedY - this.fish.getY();
                final double d3 = super.wantedZ - this.fish.getZ();
                if (d2 != 0.0) {
                    final double squareRoot = Math.sqrt(d * d + d2 * d2 + d3 * d3);
                    this.fish.setDeltaMovement(this.fish.getDeltaMovement().add(0.0, this.fish.getSpeed() * (d2 / squareRoot) * 0.1, 0.0));
                }
                if (d != 0.0 || d3 != 0.0) {
                    final float f2 = (float)(Mth.atan2(d3, d) * 180.0 / 3.1415927410125732) - 90.0f;
                    this.fish.setYRot(this.rotlerp(this.fish.getYRot(), f2, 90.0f));
                    this.fish.yBodyRot = this.fish.getYRot();
                }
            }
            else {
                this.fish.setSpeed(0.0f);
            }
        }
    }
    
    static class FishSwimGoal extends RandomSwimmingGoal
    {
        private final AbstractFish fish;
        
        public FishSwimGoal(final AbstractFish fish) {
            super(fish, 1.0, 40);
            this.fish = fish;
        }
        
        @Override
        public boolean canUse() {
            return this.fish.canRandomSwim() && super.canUse();
        }
    }
}
