// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import io.papermc.paper.event.entity.EntityLoadCrossbowEvent;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.joml.Vector3fc;
import org.joml.Vector3f;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvents;
import org.joml.Quaternionfc;
import org.joml.Quaternionf;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.Projectile;
import java.util.List;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import java.util.function.Predicate;

public class CrossbowItem extends ProjectileWeaponItem
{
    private static final float MAX_CHARGE_DURATION = 1.25f;
    public static final int DEFAULT_RANGE = 8;
    private boolean startSoundPlayed;
    private boolean midLoadSoundPlayed;
    private static final float START_SOUND_PERCENT = 0.2f;
    private static final float MID_SOUND_PERCENT = 0.5f;
    private static final float ARROW_POWER = 3.15f;
    public static final float FIREWORK_POWER = 1.6f;
    public static final float MOB_ARROW_POWER = 1.6f;
    private static final ChargingSounds DEFAULT_SOUNDS;
    
    public CrossbowItem(final Properties properties) {
        super(properties);
        this.startSoundPlayed = false;
        this.midLoadSoundPlayed = false;
    }
    
    @Override
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return ProjectileWeaponItem.ARROW_OR_FIREWORK;
    }
    
    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return ProjectileWeaponItem.ARROW_ONLY;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final ChargedProjectiles chargedProjectiles = itemInHand.get((DataComponentType<? extends ChargedProjectiles>)DataComponents.CHARGED_PROJECTILES);
        if (chargedProjectiles != null && !chargedProjectiles.isEmpty()) {
            this.performShooting(level, player, hand, itemInHand, getShootingPower(chargedProjectiles), 1.0f, null);
            return InteractionResult.CONSUME;
        }
        if (!player.getProjectile(itemInHand).isEmpty()) {
            this.startSoundPlayed = false;
            this.midLoadSoundPlayed = false;
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }
    
    private static float getShootingPower(final ChargedProjectiles projectile) {
        return projectile.contains(Items.FIREWORK_ROCKET) ? 1.6f : 3.15f;
    }
    
    @Override
    public boolean releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int timeLeft) {
        final int i = this.getUseDuration(stack, entity) - timeLeft;
        return getPowerForTime(i, stack, entity) >= 1.0f && isCharged(stack);
    }
    
    @Deprecated
    @DoNotUse
    private static boolean tryLoadProjectiles(final LivingEntity shooter, final ItemStack crossbowStack) {
        return tryLoadProjectiles(shooter, crossbowStack, true);
    }
    
    private static boolean tryLoadProjectiles(final LivingEntity shooter, final ItemStack crossbowStack, final boolean consume) {
        final List<ItemStack> list = ProjectileWeaponItem.draw(crossbowStack, shooter.getProjectile(crossbowStack), shooter, consume);
        if (!list.isEmpty()) {
            crossbowStack.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(list));
            return true;
        }
        return false;
    }
    
    public static boolean isCharged(final ItemStack crossbowStack) {
        final ChargedProjectiles chargedProjectiles = crossbowStack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        return !chargedProjectiles.isEmpty();
    }
    
    @Override
    protected void shootProjectile(final LivingEntity shooter, final Projectile projectile, final int index, final float velocity, final float inaccuracy, final float angle, final LivingEntity target) {
        Vector3f projectileShotVector;
        if (target != null) {
            final double d = target.getX() - shooter.getX();
            final double d2 = target.getZ() - shooter.getZ();
            final double squareRoot = Math.sqrt(d * d + d2 * d2);
            final double d3 = target.getY(0.3333333333333333) - projectile.getY() + squareRoot * 0.20000000298023224;
            projectileShotVector = getProjectileShotVector(shooter, new Vec3(d, d3, d2), angle);
        }
        else {
            final Vec3 upVector = shooter.getUpVector(1.0f);
            final Quaternionf quaternionf = new Quaternionf().setAngleAxis(angle * 0.017453292f, upVector.x, upVector.y, upVector.z);
            final Vec3 viewVector = shooter.getViewVector(1.0f);
            projectileShotVector = viewVector.toVector3f().rotate(quaternionf);
        }
        projectile.shoot(projectileShotVector.x(), projectileShotVector.y(), projectileShotVector.z(), velocity, inaccuracy);
        final float shotPitch = getShotPitch(shooter.getRandom(), index);
        shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), SoundEvents.CROSSBOW_SHOOT, shooter.getSoundSource(), 1.0f, shotPitch);
    }
    
    private static Vector3f getProjectileShotVector(final LivingEntity shooter, final Vec3 distance, final float angle) {
        final Vector3f vector3f = distance.toVector3f().normalize();
        Vector3f vector3f2 = new Vector3f(vector3f).cross(new Vector3f(0.0f, 1.0f, 0.0f));
        if (vector3f2.lengthSquared() <= 1.0E-7) {
            final Vec3 upVector = shooter.getUpVector(1.0f);
            vector3f2 = new Vector3f(vector3f).cross(upVector.toVector3f());
        }
        final Vector3f vector3f3 = new Vector3f(vector3f).rotateAxis(1.5707964f, vector3f2.x, vector3f2.y, vector3f2.z);
        return new Vector3f(vector3f).rotateAxis(angle * 0.017453292f, vector3f3.x, vector3f3.y, vector3f3.z);
    }
    
    @Override
    protected Projectile createProjectile(final Level level, final LivingEntity shooter, final ItemStack weapon, final ItemStack ammo, final boolean isCrit) {
        if (ammo.is(Items.FIREWORK_ROCKET)) {
            final FireworkRocketEntity entity = new FireworkRocketEntity(level, ammo, shooter, shooter.getX(), shooter.getEyeY() - 0.15000000596046448, shooter.getZ(), true);
            entity.spawningEntity = shooter.getUUID();
            return entity;
        }
        final Projectile projectile = super.createProjectile(level, shooter, weapon, ammo, isCrit);
        if (projectile instanceof final AbstractArrow abstractArrow) {
            abstractArrow.setSoundEvent(SoundEvents.CROSSBOW_HIT);
        }
        return projectile;
    }
    
    @Override
    protected int getDurabilityUse(final ItemStack stack) {
        return stack.is(Items.FIREWORK_ROCKET) ? 3 : 1;
    }
    
    public void performShooting(final Level level, final LivingEntity shooter, final InteractionHand hand, final ItemStack weapon, final float velocity, final float inaccuracy, final LivingEntity target) {
        if (level instanceof final ServerLevel serverLevel) {
            final ChargedProjectiles chargedProjectiles = weapon.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
            if (chargedProjectiles != null && !chargedProjectiles.isEmpty()) {
                this.shoot(serverLevel, shooter, hand, weapon, chargedProjectiles.getItems(), velocity, inaccuracy, shooter instanceof Player, target, 1.0f);
                if (shooter instanceof final ServerPlayer serverPlayer) {
                    CriteriaTriggers.SHOT_CROSSBOW.trigger(serverPlayer, weapon);
                    serverPlayer.awardStat(Stats.ITEM_USED.get(weapon.getItem()));
                }
            }
        }
    }
    
    private static float getShotPitch(final RandomSource random, final int index) {
        return (index == 0) ? 1.0f : getRandomShotPitch((index & 0x1) == 0x1, random);
    }
    
    private static float getRandomShotPitch(final boolean isHighPitched, final RandomSource random) {
        final float f = isHighPitched ? 0.63f : 0.43f;
        return 1.0f / (random.nextFloat() * 0.5f + 1.8f) + f;
    }
    
    @Override
    public void onUseTick(final Level level, final LivingEntity livingEntity, final ItemStack stack, final int count) {
        if (!level.isClientSide()) {
            final ChargingSounds chargingSounds = this.getChargingSounds(stack);
            final float f = (stack.getUseDuration(livingEntity) - count) / (float)getChargeDuration(stack, livingEntity);
            if (f < 0.2f) {
                this.startSoundPlayed = false;
                this.midLoadSoundPlayed = false;
            }
            if (f >= 0.2f && !this.startSoundPlayed) {
                this.startSoundPlayed = true;
                chargingSounds.start().ifPresent(sound -> level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), sound.value(), SoundSource.PLAYERS, 0.5f, 1.0f));
            }
            if (f >= 0.5f && !this.midLoadSoundPlayed) {
                this.midLoadSoundPlayed = true;
                chargingSounds.mid().ifPresent(sound -> level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), sound.value(), SoundSource.PLAYERS, 0.5f, 1.0f));
            }
            if (f >= 1.0f && !isCharged(stack)) {
                final EntityLoadCrossbowEvent event = new EntityLoadCrossbowEvent(livingEntity.getBukkitLivingEntity(), stack.asBukkitMirror(), CraftEquipmentSlot.getHand(livingEntity.getUsedItemHand()));
                if (!event.callEvent() || !tryLoadProjectiles(livingEntity, stack, event.shouldConsumeItem()) || !event.shouldConsumeItem()) {
                    return;
                }
                chargingSounds.end().ifPresent(sound -> level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), sound.value(), livingEntity.getSoundSource(), 1.0f, 1.0f / (level.getRandom().nextFloat() * 0.5f + 1.0f) + 0.2f));
            }
        }
    }
    
    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        return 72000;
    }
    
    public static int getChargeDuration(final ItemStack stack, final LivingEntity shooter) {
        final float f = EnchantmentHelper.modifyCrossbowChargingTime(stack, shooter, 1.25f);
        return Mth.floor(f * 20.0f);
    }
    
    @Override
    public ItemUseAnimation getUseAnimation(final ItemStack stack) {
        return ItemUseAnimation.CROSSBOW;
    }
    
    ChargingSounds getChargingSounds(final ItemStack stack) {
        return EnchantmentHelper.pickHighestLevel(stack, EnchantmentEffectComponents.CROSSBOW_CHARGING_SOUNDS).orElse(CrossbowItem.DEFAULT_SOUNDS);
    }
    
    private static float getPowerForTime(final int timeLeft, final ItemStack stack, final LivingEntity shooter) {
        float f = timeLeft / (float)getChargeDuration(stack, shooter);
        if (f > 1.0f) {
            f = 1.0f;
        }
        return f;
    }
    
    @Override
    public boolean useOnRelease(final ItemStack stack) {
        return stack.is(this);
    }
    
    @Override
    public int getDefaultProjectileRange() {
        return 8;
    }
    
    static {
        DEFAULT_SOUNDS = new ChargingSounds(Optional.of(SoundEvents.CROSSBOW_LOADING_START), Optional.of(SoundEvents.CROSSBOW_LOADING_MIDDLE), Optional.of(SoundEvents.CROSSBOW_LOADING_END));
    }
    
    public enum ChargeType implements StringRepresentable
    {
        NONE("none"), 
        ARROW("arrow"), 
        ROCKET("rocket");
        
        public static final Codec<ChargeType> CODEC;
        private final String name;
        
        private ChargeType(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(ChargeType::values);
        }
    }
    
    record ChargingSounds(Optional<Holder<SoundEvent>> start, Optional<Holder<SoundEvent>> mid, Optional<Holder<SoundEvent>> end) {
        public static final Codec<ChargingSounds> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(SoundEvent.CODEC.optionalFieldOf("start").forGetter(ChargingSounds::start), SoundEvent.CODEC.optionalFieldOf("mid").forGetter(ChargingSounds::mid), SoundEvent.CODEC.optionalFieldOf("end").forGetter(ChargingSounds::end)).apply(instance, ChargingSounds::new));
        }
    }
}
