// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.golem;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.bukkit.event.player.PlayerShearEntityEvent;
import net.minecraft.sounds.SoundSource;
import java.util.List;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.event.entity.EntityDamageEvent;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.Shearable;

public class SnowGolem extends AbstractGolem implements Shearable, RangedAttackMob
{
    public static final EntityDataAccessor<Byte> DATA_PUMPKIN_ID;
    private static final byte PUMPKIN_FLAG = 16;
    private static final boolean DEFAULT_PUMPKIN = true;
    
    public SnowGolem(final EntityType<? extends SnowGolem> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.25, 20, 10.0f));
        super.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0, 1.0000001E-5f));
        super.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0f));
        super.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        super.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Object>(this, Mob.class, 10, true, false, (entity, level) -> entity instanceof Enemy));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 4.0).add(Attributes.MOVEMENT_SPEED, 0.20000000298023224);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SnowGolem.DATA_PUMPKIN_ID, (Byte)16);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Pumpkin", this.hasPumpkin());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setPumpkin(input.getBooleanOr("Pumpkin", true));
    }
    
    @Override
    public boolean isSensitiveToWater() {
        return true;
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (serverLevel.environmentAttributes().getValue(EnvironmentAttributes.SNOW_GOLEM_MELTS, this.position())) {
                this.hurtServer(serverLevel, this.damageSources().onFire().knownCause(EntityDamageEvent.DamageCause.MELTING), 1.0f);
            }
            if (!serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
                return;
            }
            final BlockState blockState = Blocks.SNOW.defaultBlockState();
            for (int i = 0; i < 4; ++i) {
                final int floor = Mth.floor(this.getX() + (i % 2 * 2 - 1) * 0.25f);
                final int floor2 = Mth.floor(this.getY());
                final int floor3 = Mth.floor(this.getZ() + (i / 2 % 2 * 2 - 1) * 0.25f);
                final BlockPos blockPos = new BlockPos(floor, floor2, floor3);
                if (this.level().getBlockState(blockPos).isAir() && blockState.canSurvive(this.level(), blockPos)) {
                    if (CraftEventFactory.handleBlockFormEvent(this.level(), blockPos, blockState, 3, this)) {
                        this.level().gameEvent(GameEvent.BLOCK_PLACE, blockPos, GameEvent.Context.of(this, blockState));
                    }
                }
            }
        }
    }
    
    @Override
    public void performRangedAttack(final LivingEntity target, final float distanceFactor) {
        final double d = target.getX() - this.getX();
        final double d2 = target.getEyeY() - 1.100000023841858;
        final double d3 = target.getZ() - this.getZ();
        final double d4 = Math.sqrt(d * d + d3 * d3) * 0.20000000298023224;
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final ItemStack itemStack = new ItemStack(Items.SNOWBALL);
            Projectile.spawnProjectile(new Snowball(serverLevel, this, itemStack), serverLevel, itemStack, snowball -> snowball.shoot(d, d1 + d3 - snowball.getY(), d2, 1.6f, 12.0f));
        }
        this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0f, 0.4f / (this.getRandom().nextFloat() * 0.4f + 0.8f));
    }
    
    @Override
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(Items.SHEARS) && this.readyForShearing()) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                List<ItemStack> drops = this.generateDefaultDrops(serverLevel, itemInHand);
                final PlayerShearEntityEvent event = CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemInHand, hand, drops);
                if (event != null) {
                    if (event.isCancelled()) {
                        return InteractionResult.PASS;
                    }
                    drops = CraftItemStack.asNMSCopy(event.getDrops());
                }
                this.shear(serverLevel, SoundSource.PLAYERS, itemInHand, drops);
                this.gameEvent(GameEvent.SHEAR, player);
                itemInHand.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    
    @Override
    public void shear(final ServerLevel level, final SoundSource source, final ItemStack shears) {
        this.shear(level, source, shears, this.generateDefaultDrops(level, shears));
    }
    
    @Override
    public List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack shears) {
        final List<ItemStack> drops = new ObjectArrayList<ItemStack>();
        this.dropFromShearingLootTable(level, BuiltInLootTables.SHEAR_SNOW_GOLEM, shears, (ignored, stack) -> drops.add(stack));
        return drops;
    }
    
    @Override
    public void shear(final ServerLevel level, final SoundSource source, final ItemStack shears, final List<ItemStack> drops) {
        level.playSound(null, this, SoundEvents.SNOW_GOLEM_SHEAR, source, 1.0f, 1.0f);
        this.setPumpkin(false);
        drops.forEach(itemStack -> {
            super.forceDrops = true;
            this.spawnAtLocation(level, itemStack, this.getEyeHeight());
            super.forceDrops = false;
        });
    }
    
    @Override
    public boolean readyForShearing() {
        return this.isAlive() && this.hasPumpkin();
    }
    
    public boolean hasPumpkin() {
        return (super.entityData.get(SnowGolem.DATA_PUMPKIN_ID) & 0x10) != 0x0;
    }
    
    public void setPumpkin(final boolean pumpkinEquipped) {
        final byte b = super.entityData.get(SnowGolem.DATA_PUMPKIN_ID);
        if (pumpkinEquipped) {
            super.entityData.set(SnowGolem.DATA_PUMPKIN_ID, (byte)(b | 0x10));
        }
        else {
            super.entityData.set(SnowGolem.DATA_PUMPKIN_ID, (byte)(b & 0xFFFFFFEF));
        }
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.SNOW_GOLEM_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.SNOW_GOLEM_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.SNOW_GOLEM_DEATH;
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.75f * this.getEyeHeight(), this.getBbWidth() * 0.4f);
    }
    
    static {
        DATA_PUMPKIN_ID = SynchedEntityData.defineId(SnowGolem.class, EntityDataSerializers.BYTE);
    }
}
