// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.throwableitemprojectile;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.Objects;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.tags.BlockTags;
import io.papermc.paper.event.entity.WaterBottleSplashEvent;
import java.util.Set;
import java.util.Map;
import net.minecraft.world.phys.AABB;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import java.util.HashSet;
import java.util.HashMap;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.HitResult;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Predicate;

public abstract class AbstractThrownPotion extends ThrowableItemProjectile
{
    public static final double SPLASH_RANGE = 4.0;
    protected static final double SPLASH_RANGE_SQ = 16.0;
    public static final Predicate<LivingEntity> WATER_SENSITIVE_OR_ON_FIRE;
    private static final Predicate<LivingEntity> APPLY_WATER_GET_ENTITIES_PREDICATE;
    
    public AbstractThrownPotion(final EntityType<? extends AbstractThrownPotion> type, final Level level) {
        super(type, level);
    }
    
    public AbstractThrownPotion(final EntityType<? extends AbstractThrownPotion> type, final Level level, final LivingEntity owner, final ItemStack item) {
        super(type, owner, level, item);
    }
    
    public AbstractThrownPotion(final EntityType<? extends AbstractThrownPotion> type, final Level level, final double x, final double y, final double z, final ItemStack item) {
        super(type, x, y, z, level, item);
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.05;
    }
    
    @Override
    protected void onHitBlock(final BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            final ItemStack item = this.getItem();
            final Direction direction = result.getDirection();
            final BlockPos blockPos = result.getBlockPos();
            final BlockPos blockPos2 = blockPos.relative(direction);
            final PotionContents potionContents = item.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (potionContents.is(Potions.WATER)) {
                this.dowseFire(blockPos2);
                this.dowseFire(blockPos2.relative(direction.getOpposite()));
                for (final Direction direction2 : Direction.Plane.HORIZONTAL) {
                    this.dowseFire(blockPos2.relative(direction2));
                }
            }
        }
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        this.splash(result);
    }
    
    public void splash(final HitResult result) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final ItemStack item = this.getItem();
            final PotionContents potionContents = item.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            boolean showParticles = true;
            if (potionContents.is(Potions.WATER)) {
                showParticles = this.onHitAsWater(serverLevel, result);
            }
            else {
                showParticles = this.onHitAsPotion(serverLevel, item, result);
            }
            if (showParticles) {
                final int i = (potionContents.potion().isPresent() && potionContents.potion().get().value().hasInstantEffects()) ? 2007 : 2002;
                serverLevel.levelEvent(i, this.blockPosition(), potionContents.getColor());
            }
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
    
    private boolean onHitAsWater(final ServerLevel level, final HitResult result) {
        final AABB aabb = this.getBoundingBox().inflate(4.0, 2.0, 4.0);
        final Map<org.bukkit.entity.LivingEntity, Double> affected = new HashMap<org.bukkit.entity.LivingEntity, Double>();
        final Set<org.bukkit.entity.LivingEntity> rehydrate = new HashSet<org.bukkit.entity.LivingEntity>();
        final Set<org.bukkit.entity.LivingEntity> extinguish = new HashSet<org.bukkit.entity.LivingEntity>();
        for (final LivingEntity livingEntity : this.level().getEntitiesOfClass(LivingEntity.class, aabb, (Predicate<? super LivingEntity>)AbstractThrownPotion.APPLY_WATER_GET_ENTITIES_PREDICATE)) {
            if (livingEntity instanceof final Axolotl axolotl) {
                rehydrate.add((org.bukkit.entity.Axolotl)axolotl.getBukkitEntity());
            }
            final double d = this.distanceToSqr(livingEntity);
            if (d < 16.0) {
                if (livingEntity.isSensitiveToWater()) {
                    affected.put(livingEntity.getBukkitLivingEntity(), 1.0);
                }
                if (!livingEntity.isOnFire() || !livingEntity.isAlive()) {
                    continue;
                }
                extinguish.add(livingEntity.getBukkitLivingEntity());
            }
        }
        final WaterBottleSplashEvent event = CraftEventFactory.callWaterBottleSplashEvent(this, result, affected, rehydrate, extinguish);
        if (!event.isCancelled()) {
            for (final org.bukkit.entity.LivingEntity affectedEntity : event.getToDamage()) {
                ((CraftLivingEntity)affectedEntity).getHandle().hurtServer(level, this.damageSources().indirectMagic(this, this.getOwner()), 1.0f);
            }
            for (final org.bukkit.entity.LivingEntity toExtinguish : event.getToExtinguish()) {
                ((CraftLivingEntity)toExtinguish).getHandle().extinguishFire();
            }
            for (final org.bukkit.entity.LivingEntity toRehydrate : event.getToRehydrate()) {
                final LivingEntity handle = ((CraftLivingEntity)toRehydrate).getHandle();
                if (handle instanceof final Axolotl axolotl2) {
                    axolotl2.rehydrate();
                }
            }
        }
        return !event.isCancelled();
    }
    
    protected abstract boolean onHitAsPotion(final ServerLevel p0, final ItemStack p1, final HitResult p2);
    
    private void dowseFire(final BlockPos pos) {
        final BlockState blockState = this.level().getBlockState(pos);
        if (blockState.is(BlockTags.FIRE)) {
            if (CraftEventFactory.callEntityChangeBlockEvent(this, pos, blockState.getFluidState().createLegacyBlock())) {
                this.level().destroyBlock(pos, false, this);
            }
        }
        else if (AbstractCandleBlock.isLit(blockState)) {
            if (CraftEventFactory.callEntityChangeBlockEvent(this, pos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)AbstractCandleBlock.LIT, false))) {
                AbstractCandleBlock.extinguish(null, blockState, this.level(), pos);
            }
        }
        else if (CampfireBlock.isLitCampfire(blockState) && CraftEventFactory.callEntityChangeBlockEvent(this, pos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)CampfireBlock.LIT, false))) {
            this.level().levelEvent(null, 1009, pos, 0);
            CampfireBlock.dowse(this.getOwner(), this.level(), pos, blockState);
            this.level().setBlockAndUpdate(pos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)CampfireBlock.LIT, false));
        }
    }
    
    @Override
    public DoubleDoubleImmutablePair calculateHorizontalHurtKnockbackDirection(final LivingEntity entity, final DamageSource damageSource) {
        final double d = entity.position().x - this.position().x;
        final double d2 = entity.position().z - this.position().z;
        return DoubleDoubleImmutablePair.of(d, d2);
    }
    
    static {
        WATER_SENSITIVE_OR_ON_FIRE = (livingEntity -> livingEntity.isSensitiveToWater() || livingEntity.isOnFire());
        final Predicate<LivingEntity> water_SENSITIVE_OR_ON_FIRE = AbstractThrownPotion.WATER_SENSITIVE_OR_ON_FIRE;
        final Class<Axolotl> obj = Axolotl.class;
        Objects.requireNonNull(obj);
        APPLY_WATER_GET_ENTITIES_PREDICATE = water_SENSITIVE_OR_ON_FIRE.or(obj::isInstance);
    }
}
