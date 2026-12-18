// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.npc.wanderingtrader;

import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Iterator;
import net.minecraft.world.item.trading.MerchantOffers;
import org.apache.commons.lang3.tuple.Pair;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.goal.UseItemGoal;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.entity.npc.villager.AbstractVillager;

public class WanderingTrader extends AbstractVillager implements Consumable.OverrideConsumeSound
{
    private static final int DEFAULT_DESPAWN_DELAY = 0;
    private BlockPos wanderTarget;
    private int despawnDelay;
    public boolean canDrinkPotion;
    public boolean canDrinkMilk;
    
    public WanderingTrader(final EntityType<? extends WanderingTrader> type, final Level level) {
        super(type, level);
        this.despawnDelay = 0;
        this.canDrinkPotion = true;
        this.canDrinkMilk = true;
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(0, new UseItemGoal<Object>(this, PotionContents.createItemStack(Items.POTION, Potions.INVISIBILITY), SoundEvents.WANDERING_TRADER_DISAPPEARED, wanderingTrader -> this.canDrinkPotion && this.level().isDarkOutside() && !wanderingTrader.isInvisible()));
        super.goalSelector.addGoal(0, new UseItemGoal<Object>(this, new ItemStack(Items.MILK_BUCKET), SoundEvents.WANDERING_TRADER_REAPPEARED, wanderingTrader -> this.canDrinkMilk && this.level().isBrightOutside() && wanderingTrader.isInvisible()));
        super.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        super.goalSelector.addGoal(1, new AvoidEntityGoal<Object>(this, Zombie.class, 8.0f, 0.5, 0.5));
        super.goalSelector.addGoal(1, new AvoidEntityGoal<Object>(this, Evoker.class, 12.0f, 0.5, 0.5));
        super.goalSelector.addGoal(1, new AvoidEntityGoal<Object>(this, Vindicator.class, 8.0f, 0.5, 0.5));
        super.goalSelector.addGoal(1, new AvoidEntityGoal<Object>(this, Vex.class, 8.0f, 0.5, 0.5));
        super.goalSelector.addGoal(1, new AvoidEntityGoal<Object>(this, Pillager.class, 15.0f, 0.5, 0.5));
        super.goalSelector.addGoal(1, new AvoidEntityGoal<Object>(this, Illusioner.class, 12.0f, 0.5, 0.5));
        super.goalSelector.addGoal(1, new AvoidEntityGoal<Object>(this, Zoglin.class, 10.0f, 0.5, 0.5));
        super.goalSelector.addGoal(1, new PanicGoal(this, 0.5));
        super.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        super.goalSelector.addGoal(2, new WanderToPositionGoal(this, 2.0, 0.35));
        super.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.35));
        super.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.35));
        super.goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3.0f, 1.0f));
        super.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return null;
    }
    
    @Override
    public boolean showProgressBar() {
        return false;
    }
    
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (!itemInHand.is(Items.VILLAGER_SPAWN_EGG) && this.isAlive() && !this.isTrading() && !this.isBaby()) {
            if (hand == InteractionHand.MAIN_HAND) {
                player.awardStat(Stats.TALKED_TO_VILLAGER);
            }
            if (!this.level().isClientSide()) {
                if (this.getOffers().isEmpty()) {
                    return InteractionResult.CONSUME;
                }
                this.setTradingPlayer(player);
                this.openTradingScreen(player, this.getDisplayName(), 1);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
    
    @Override
    protected void updateTrades(final ServerLevel level) {
        final MerchantOffers offers = this.getOffers();
        for (final Pair<VillagerTrades.ItemListing[], Integer> pair : VillagerTrades.WANDERING_TRADER_TRADES) {
            final VillagerTrades.ItemListing[] itemListings = pair.getLeft();
            this.addOffersFromItemListings(level, offers, itemListings, pair.getRight());
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("DespawnDelay", this.despawnDelay);
        output.storeNullable("wander_target", BlockPos.CODEC, this.wanderTarget);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.despawnDelay = input.getIntOr("DespawnDelay", 0);
        this.wanderTarget = input.read("wander_target", BlockPos.CODEC).orElse(null);
        this.setAge(Math.max(0, this.getAge()));
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return false;
    }
    
    @Override
    protected void rewardTradeXp(final MerchantOffer offer) {
        if (offer.shouldRewardExp()) {
            final int i = 3 + super.random.nextInt(4);
            this.level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), i, ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTradingPlayer(), this));
        }
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isTrading() ? SoundEvents.WANDERING_TRADER_TRADE : SoundEvents.WANDERING_TRADER_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.WANDERING_TRADER_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.WANDERING_TRADER_DEATH;
    }
    
    @Override
    public SoundEvent getConsumeSound(final ItemStack stack) {
        return stack.is(Items.MILK_BUCKET) ? SoundEvents.WANDERING_TRADER_DRINK_MILK : SoundEvents.WANDERING_TRADER_DRINK_POTION;
    }
    
    @Override
    protected SoundEvent getTradeUpdatedSound(final boolean getYesSound) {
        return getYesSound ? SoundEvents.WANDERING_TRADER_YES : SoundEvents.WANDERING_TRADER_NO;
    }
    
    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.WANDERING_TRADER_YES;
    }
    
    public void setDespawnDelay(final int despawnDelay) {
        this.despawnDelay = despawnDelay;
    }
    
    public int getDespawnDelay() {
        return this.despawnDelay;
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            this.maybeDespawn();
        }
    }
    
    private void maybeDespawn() {
        if (this.despawnDelay > 0 && !this.isTrading() && --this.despawnDelay == 0) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
    }
    
    public void setWanderTarget(final BlockPos wanderTarget) {
        this.wanderTarget = wanderTarget;
    }
    
    public BlockPos getWanderTarget() {
        return this.wanderTarget;
    }
    
    class WanderToPositionGoal extends Goal
    {
        final WanderingTrader trader;
        final double stopDistance;
        final double speedModifier;
        
        WanderToPositionGoal(final WanderingTrader trader, final double stopDistance, final double speedModifier) {
            this.trader = trader;
            this.stopDistance = stopDistance;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public void stop() {
            this.trader.setWanderTarget(null);
            WanderingTrader.this.navigation.stop();
        }
        
        @Override
        public boolean canUse() {
            final BlockPos wanderTarget = this.trader.getWanderTarget();
            return wanderTarget != null && this.isTooFarAway(wanderTarget, this.stopDistance);
        }
        
        @Override
        public void tick() {
            final BlockPos wanderTarget = this.trader.getWanderTarget();
            if (wanderTarget != null && WanderingTrader.this.navigation.isDone()) {
                if (this.isTooFarAway(wanderTarget, 10.0)) {
                    final Vec3 vec3 = new Vec3(wanderTarget.getX() - this.trader.getX(), wanderTarget.getY() - this.trader.getY(), wanderTarget.getZ() - this.trader.getZ()).normalize();
                    final Vec3 vec4 = vec3.scale(10.0).add(this.trader.getX(), this.trader.getY(), this.trader.getZ());
                    WanderingTrader.this.navigation.moveTo(vec4.x, vec4.y, vec4.z, this.speedModifier);
                }
                else {
                    WanderingTrader.this.navigation.moveTo(wanderTarget.getX(), wanderTarget.getY(), wanderTarget.getZ(), this.speedModifier);
                }
            }
        }
        
        private boolean isTooFarAway(final BlockPos pos, final double distance) {
            return !pos.closerToCenterThan(this.trader.position(), distance);
        }
    }
}
