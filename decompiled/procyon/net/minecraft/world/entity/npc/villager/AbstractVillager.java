// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.npc.villager;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;
import com.google.common.collect.Lists;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import io.papermc.paper.event.player.PlayerPurchaseEvent;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.inventory.CraftMerchant;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.craftbukkit.entity.CraftAbstractVillager;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.AgeableMob;

public abstract class AbstractVillager extends AgeableMob implements InventoryCarrier, Npc, Merchant
{
    public static final EntityDataAccessor<Integer> DATA_UNHAPPY_COUNTER;
    public static final int VILLAGER_SLOT_OFFSET = 300;
    private static final int VILLAGER_INVENTORY_SIZE = 8;
    private Player tradingPlayer;
    protected MerchantOffers offers;
    private final SimpleContainer inventory;
    
    public AbstractVillager(final EntityType<? extends AbstractVillager> type, final Level level) {
        super(type, level);
        this.inventory = new SimpleContainer(8, (InventoryHolder)this.getBukkitEntity());
        this.setPathfindingMalus(PathType.DANGER_FIRE, 16.0f);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0f);
    }
    
    @Override
    public boolean stillValid() {
        return !this.isRemoved();
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        if (spawnGroupData == null) {
            spawnGroupData = new AgeableMobGroupData(false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public int getUnhappyCounter() {
        return super.entityData.get(AbstractVillager.DATA_UNHAPPY_COUNTER);
    }
    
    public void setUnhappyCounter(final int unhappyCounter) {
        super.entityData.set(AbstractVillager.DATA_UNHAPPY_COUNTER, unhappyCounter);
    }
    
    @Override
    public int getVillagerXp() {
        return 0;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(AbstractVillager.DATA_UNHAPPY_COUNTER, 0);
    }
    
    @Override
    public void setTradingPlayer(final Player player) {
        this.tradingPlayer = player;
    }
    
    @Override
    public Player getTradingPlayer() {
        return this.tradingPlayer;
    }
    
    public boolean isTrading() {
        return this.tradingPlayer != null;
    }
    
    @Override
    public CraftMerchant getCraftMerchant() {
        return (CraftAbstractVillager)this.getBukkitEntity();
    }
    
    public void resetOffers() {
        this.offers = new MerchantOffers();
        this.updateTrades((ServerLevel)this.level());
    }
    
    @Override
    public MerchantOffers getOffers() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.offers == null) {
                this.offers = new MerchantOffers();
                this.updateTrades(serverLevel);
            }
            return this.offers;
        }
        throw new IllegalStateException("Cannot load Villager offers on the client");
    }
    
    @Override
    public void overrideOffers(final MerchantOffers offers) {
    }
    
    @Override
    public void overrideXp(final int xp) {
    }
    
    @Override
    public void processTrade(final MerchantOffer offer, final PlayerPurchaseEvent event) {
        if (event == null || event.willIncreaseTradeUses()) {
            offer.increaseUses();
        }
        if (event == null || event.isRewardingExp()) {
            this.rewardTradeXp(offer);
        }
        this.notifyTrade(offer);
    }
    
    @Override
    public void notifyTrade(final MerchantOffer offer) {
        super.ambientSoundTime = -this.getAmbientSoundInterval();
        if (this.tradingPlayer instanceof final ServerPlayer serverPlayer) {
            CriteriaTriggers.TRADE.trigger(serverPlayer, this, offer.getResult());
        }
    }
    
    protected abstract void rewardTradeXp(final MerchantOffer p0);
    
    @Override
    public boolean showProgressBar() {
        return true;
    }
    
    @Override
    public void notifyTradeUpdated(final ItemStack stack) {
        if (super.ambientSoundTime > -this.getAmbientSoundInterval() + 20) {
            super.ambientSoundTime = -this.getAmbientSoundInterval();
            this.makeSound(this.getTradeUpdatedSound(!stack.isEmpty()));
        }
    }
    
    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }
    
    protected SoundEvent getTradeUpdatedSound(final boolean isYesSound) {
        return isYesSound ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO;
    }
    
    public void playCelebrateSound() {
        this.makeSound(SoundEvents.VILLAGER_CELEBRATE);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        final MerchantOffers offers = this.getOffers();
        if (!offers.isEmpty()) {
            output.store("Offers", MerchantOffers.CODEC, offers);
        }
        this.writeInventoryToTag(output);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.offers = input.read("Offers", MerchantOffers.CODEC).orElse(null);
        this.readInventoryFromTag(input);
    }
    
    @Override
    public Entity teleport(final TeleportTransition teleportTransition) {
        this.stopTrading();
        return super.teleport(teleportTransition);
    }
    
    protected void stopTrading() {
        this.setTradingPlayer(null);
    }
    
    @Override
    public void die(final DamageSource damageSource) {
        super.die(damageSource);
        this.stopTrading();
    }
    
    protected void addParticlesAroundSelf(final ParticleOptions options) {
        for (int i = 0; i < 5; ++i) {
            final double d = super.random.nextGaussian() * 0.02;
            final double d2 = super.random.nextGaussian() * 0.02;
            final double d3 = super.random.nextGaussian() * 0.02;
            this.level().addParticle(options, this.getRandomX(1.0), this.getRandomY() + 1.0, this.getRandomZ(1.0), d, d2, d3);
        }
    }
    
    @Override
    public boolean canBeLeashed() {
        return false;
    }
    
    @Override
    public SimpleContainer getInventory() {
        return this.inventory;
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        final int i = slot - 300;
        return (i >= 0 && i < this.inventory.getContainerSize()) ? this.inventory.getSlot(i) : super.getSlot(slot);
    }
    
    protected abstract void updateTrades(final ServerLevel p0);
    
    protected void addOffersFromItemListings(final ServerLevel level, final MerchantOffers givenMerchantOffers, final VillagerTrades.ItemListing[] newTrades, final int maxNumbers) {
        final ArrayList<VillagerTrades.ItemListing> list = Lists.newArrayList(newTrades);
        for (int i = 0; i < maxNumbers && !list.isEmpty(); ++i) {
            final MerchantOffer offer = list.remove(super.random.nextInt(list.size())).getOffer(level, this, super.random);
            if (offer != null) {
                final VillagerAcquireTradeEvent event = new VillagerAcquireTradeEvent((org.bukkit.entity.AbstractVillager)this.getBukkitEntity(), offer.asBukkit());
                if (super.valid) {
                    event.callEvent();
                }
                if (!event.isCancelled()) {
                    final CraftMerchantRecipe craftMerchantRecipe = CraftMerchantRecipe.fromBukkit(event.getRecipe());
                    if (craftMerchantRecipe.getIngredients().isEmpty()) {
                        return;
                    }
                    givenMerchantOffers.add(craftMerchantRecipe.toMinecraft());
                }
            }
        }
    }
    
    @Override
    public Vec3 getRopeHoldPosition(final float partialTick) {
        final float f = Mth.lerp(partialTick, super.yBodyRotO, super.yBodyRot) * 0.017453292f;
        final Vec3 vec3 = new Vec3(0.0, this.getBoundingBox().getYsize() - 1.0, 0.2);
        return this.getPosition(partialTick).add(vec3.yRot(-f));
    }
    
    @Override
    public boolean isClientSide() {
        return this.level().isClientSide();
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return this.getTradingPlayer() == player && this.isAlive() && player.isWithinEntityInteractionRange(this, 4.0);
    }
    
    static {
        DATA_UNHAPPY_COUNTER = SynchedEntityData.defineId(AbstractVillager.class, EntityDataSerializers.INT);
    }
}
