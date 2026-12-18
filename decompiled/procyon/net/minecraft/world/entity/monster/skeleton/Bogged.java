// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.skeleton;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Shearable;

public class Bogged extends AbstractSkeleton implements Shearable
{
    public static final EntityDataAccessor<Boolean> DATA_SHEARED;
    private static final String SHEARED_TAG_NAME = "sheared";
    private static final boolean DEFAULT_SHEARED = false;
    
    public static AttributeSupplier.Builder createAttributes() {
        return AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 16.0);
    }
    
    public Bogged(final EntityType<? extends Bogged> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Bogged.DATA_SHEARED, false);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("sheared", this.isSheared());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setSheared(input.getBooleanOr("sheared", false));
    }
    
    public boolean isSheared() {
        return super.entityData.get(Bogged.DATA_SHEARED);
    }
    
    public void setSheared(final boolean sheared) {
        super.entityData.set(Bogged.DATA_SHEARED, sheared);
    }
    
    @Override
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final net.minecraft.world.item.ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(Items.SHEARS) && this.readyForShearing()) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                List<net.minecraft.world.item.ItemStack> drops = this.generateDefaultDrops(serverLevel, itemInHand);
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
        return super.mobInteract(player, hand);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.BOGGED_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.BOGGED_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.BOGGED_DEATH;
    }
    
    protected SoundEvent getStepSound() {
        return SoundEvents.BOGGED_STEP;
    }
    
    @Override
    protected AbstractArrow getArrow(final net.minecraft.world.item.ItemStack arrow, final float velocity, final net.minecraft.world.item.ItemStack weapon) {
        final AbstractArrow abstractArrow = super.getArrow(arrow, velocity, weapon);
        if (abstractArrow instanceof final Arrow arrow2) {
            arrow2.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
        }
        return abstractArrow;
    }
    
    @Override
    protected int getHardAttackInterval() {
        return 50;
    }
    
    @Override
    protected int getAttackInterval() {
        return 70;
    }
    
    @Override
    public void shear(final ServerLevel level, final SoundSource source, final net.minecraft.world.item.ItemStack shears) {
        this.shear(level, source, shears, this.generateDefaultDrops(level, shears));
    }
    
    @Override
    public List<net.minecraft.world.item.ItemStack> generateDefaultDrops(final ServerLevel level, final net.minecraft.world.item.ItemStack shears) {
        final List<net.minecraft.world.item.ItemStack> drops = new ObjectArrayList<net.minecraft.world.item.ItemStack>();
        this.dropFromShearingLootTable(level, BuiltInLootTables.BOGGED_SHEAR, shears, (ignored, stack) -> drops.add(stack));
        return drops;
    }
    
    @Override
    public void shear(final ServerLevel level, final SoundSource source, final net.minecraft.world.item.ItemStack shears, final List<net.minecraft.world.item.ItemStack> drops) {
        level.playSound(null, this, SoundEvents.BOGGED_SHEAR, source, 1.0f, 1.0f);
        this.spawnShearedMushrooms(level, shears, drops);
        this.setSheared(true);
    }
    
    private void spawnShearedMushrooms(final ServerLevel level, final net.minecraft.world.item.ItemStack stack, final List<net.minecraft.world.item.ItemStack> drops) {
        super.forceDrops = true;
        drops.forEach(drop -> this.spawnAtLocation(level, drop, this.getBbHeight()));
        super.forceDrops = false;
    }
    
    @Override
    public boolean readyForShearing() {
        return !this.isSheared() && this.isAlive();
    }
    
    static {
        DATA_SHEARED = SynchedEntityData.defineId(Bogged.class, EntityDataSerializers.BOOLEAN);
    }
}
