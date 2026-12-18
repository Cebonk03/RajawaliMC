// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.arrow;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;

public class Arrow extends AbstractArrow
{
    private static final int EXPOSED_POTION_DECAY_TIME = 600;
    public static final int NO_EFFECT_COLOR = -1;
    public static final EntityDataAccessor<Integer> ID_EFFECT_COLOR;
    private static final byte EVENT_POTION_PUFF = 0;
    
    public Arrow(final EntityType<? extends Arrow> type, final Level level) {
        super(type, level);
    }
    
    public Arrow(final Level level, final double x, final double y, final double z, final ItemStack pickupItemStack, final ItemStack firedFromWeapon) {
        super(EntityType.ARROW, x, y, z, level, pickupItemStack, firedFromWeapon);
        this.updateColor();
    }
    
    public Arrow(final Level level, final LivingEntity owner, final ItemStack pickupItemStack, final ItemStack firedFromWeapon) {
        super(EntityType.ARROW, owner, level, pickupItemStack, firedFromWeapon);
        this.updateColor();
    }
    
    public PotionContents getPotionContents() {
        return this.getPickupItemStackOrigin().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    }
    
    private float getPotionDurationScale() {
        return this.getPickupItemStackOrigin().getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0f);
    }
    
    public void setPotionContents(final PotionContents potionContents) {
        this.getPickupItemStackOrigin().set(DataComponents.POTION_CONTENTS, potionContents);
        this.updateColor();
    }
    
    @Override
    public void setPickupItemStack(final ItemStack pickupItemStack) {
        super.setPickupItemStack(pickupItemStack);
        this.updateColor();
    }
    
    public void updateColor() {
        final PotionContents potionContents = this.getPotionContents();
        super.entityData.set(Arrow.ID_EFFECT_COLOR, potionContents.equals(PotionContents.EMPTY) ? -1 : potionContents.getColor());
    }
    
    public void addEffect(final MobEffectInstance effectInstance) {
        this.setPotionContents(this.getPotionContents().withEffectAdded(effectInstance));
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Arrow.ID_EFFECT_COLOR, -1);
    }
    
    @Override
    public void inactiveTick() {
        if (this.isInGround()) {
            ++super.life;
        }
        super.inactiveTick();
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.isInGround()) {
                if (super.inGroundTime % 5 == 0) {
                    this.makeParticle(1);
                }
            }
            else {
                this.makeParticle(2);
            }
        }
        else if (this.isInGround() && super.inGroundTime != 0 && !this.getPotionContents().equals(PotionContents.EMPTY) && super.inGroundTime >= 600) {
            this.level().broadcastEntityEvent(this, (byte)0);
            this.setPickupItemStack(new ItemStack(Items.ARROW));
        }
    }
    
    private void makeParticle(final int particleAmount) {
        final int color = this.getColor();
        if (color != -1 && particleAmount > 0) {
            for (int i = 0; i < particleAmount; ++i) {
                this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color), this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0, 0.0, 0.0);
            }
        }
    }
    
    public int getColor() {
        return super.entityData.get(Arrow.ID_EFFECT_COLOR);
    }
    
    @Override
    protected void doPostHurtEffects(final LivingEntity target) {
        super.doPostHurtEffects(target);
        final Entity effectSource = this.getEffectSource();
        final PotionContents potionContents = this.getPotionContents();
        final float potionDurationScale = this.getPotionDurationScale();
        potionContents.forEachEffect(mobEffectInstance -> target.addEffect(mobEffectInstance, effectSource, EntityPotionEffectEvent.Cause.ARROW), potionDurationScale);
    }
    
    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.ARROW);
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 0) {
            final int color = this.getColor();
            if (color != -1) {
                final float f = (color >> 16 & 0xFF) / 255.0f;
                final float f2 = (color >> 8 & 0xFF) / 255.0f;
                final float f3 = (color >> 0 & 0xFF) / 255.0f;
                for (int i = 0; i < 20; ++i) {
                    this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, f, f2, f3), this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0, 0.0, 0.0);
                }
            }
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    static {
        ID_EFFECT_COLOR = SynchedEntityData.defineId(Arrow.class, EntityDataSerializers.INT);
    }
}
