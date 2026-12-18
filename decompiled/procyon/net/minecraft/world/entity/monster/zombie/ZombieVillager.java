// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.zombie;

import java.util.EnumSet;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.SlotAccess;
import java.util.Iterator;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import net.minecraft.world.entity.ReputationEventHandler;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import java.util.Optional;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import java.util.function.Supplier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import java.util.UUID;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.Set;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.npc.villager.VillagerDataHolder;

public class ZombieVillager extends Zombie implements VillagerDataHolder
{
    public static final EntityDataAccessor<Boolean> DATA_CONVERTING_ID;
    public static final EntityDataAccessor<VillagerData> DATA_VILLAGER_DATA;
    private static final int VILLAGER_CONVERSION_WAIT_MIN = 3600;
    private static final int VILLAGER_CONVERSION_WAIT_MAX = 6000;
    private static final int MAX_SPECIAL_BLOCKS_COUNT = 14;
    private static final int SPECIAL_BLOCK_RADIUS = 4;
    private static final int NOT_CONVERTING = -1;
    private static final int DEFAULT_XP = 0;
    private static final Set<EntitySpawnReason> REASONS_NOT_TO_SET_TYPE;
    public int villagerConversionTime;
    public UUID conversionStarter;
    private GossipContainer gossips;
    private MerchantOffers tradeOffers;
    private int villagerXp;
    
    public ZombieVillager(final EntityType<? extends ZombieVillager> type, final Level level) {
        super(type, level);
        this.villagerXp = 0;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ZombieVillager.DATA_CONVERTING_ID, false);
        builder.define(ZombieVillager.DATA_VILLAGER_DATA, this.initializeVillagerData());
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("VillagerData", VillagerData.CODEC, this.getVillagerData());
        output.storeNullable("Offers", MerchantOffers.CODEC, this.tradeOffers);
        output.storeNullable("Gossips", GossipContainer.CODEC, this.gossips);
        output.putInt("ConversionTime", this.isConverting() ? this.villagerConversionTime : -1);
        output.storeNullable("ConversionPlayer", UUIDUtil.CODEC, this.conversionStarter);
        output.putInt("Xp", this.villagerXp);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        super.entityData.set(ZombieVillager.DATA_VILLAGER_DATA, input.read("VillagerData", VillagerData.CODEC).orElseGet(this::initializeVillagerData));
        this.tradeOffers = input.read("Offers", MerchantOffers.CODEC).orElse(null);
        this.gossips = input.read("Gossips", GossipContainer.CODEC).orElse(null);
        final int intOr = input.getIntOr("ConversionTime", -1);
        if (intOr != -1) {
            final UUID uuid = input.read("ConversionPlayer", UUIDUtil.CODEC).orElse(null);
            this.startConverting(uuid, intOr);
        }
        else {
            this.getEntityData().set(ZombieVillager.DATA_CONVERTING_ID, false);
            this.villagerConversionTime = -1;
        }
        this.villagerXp = input.getIntOr("Xp", 0);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        if (!ZombieVillager.REASONS_NOT_TO_SET_TYPE.contains(spawnReason)) {
            this.setVillagerData(this.getVillagerData().withType(level.registryAccess(), VillagerType.byBiome(level.getBiome(this.blockPosition()))));
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    private VillagerData initializeVillagerData() {
        final Optional<Holder.Reference<VillagerProfession>> random = BuiltInRegistries.VILLAGER_PROFESSION.getRandom(super.random);
        VillagerData villagerData = Villager.createDefaultVillagerData();
        if (random.isPresent()) {
            villagerData = villagerData.withProfession(random.get());
        }
        return villagerData;
    }
    
    @Override
    public void tick() {
        if (!this.level().isClientSide() && this.isAlive() && this.isConverting()) {
            final int conversionProgress = this.getConversionProgress();
            this.villagerConversionTime -= conversionProgress;
            if (this.villagerConversionTime <= 0) {
                this.finishConversion((ServerLevel)this.level());
            }
        }
        super.tick();
    }
    
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (!itemInHand.is(Items.GOLDEN_APPLE)) {
            return super.mobInteract(player, hand);
        }
        if (this.hasEffect(MobEffects.WEAKNESS)) {
            itemInHand.consume(1, player);
            if (!this.level().isClientSide()) {
                this.startConverting(player.getUUID(), super.random.nextInt(2401) + 3600);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.CONSUME;
    }
    
    @Override
    protected boolean convertsInWater() {
        return false;
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return !this.isConverting() && this.villagerXp == 0;
    }
    
    public boolean isConverting() {
        return this.getEntityData().get(ZombieVillager.DATA_CONVERTING_ID);
    }
    
    public void startConverting(final UUID conversionStarter, final int villagerConversionTime) {
        this.startConverting(conversionStarter, villagerConversionTime, true);
    }
    
    public void startConverting(final UUID conversionStarter, final int villagerConversionTime, final boolean broadcastEntityEvent) {
        this.conversionStarter = conversionStarter;
        this.villagerConversionTime = villagerConversionTime;
        this.getEntityData().set(ZombieVillager.DATA_CONVERTING_ID, true);
        this.removeEffect(MobEffects.WEAKNESS, EntityPotionEffectEvent.Cause.CONVERSION);
        this.addEffect(new MobEffectInstance(MobEffects.STRENGTH, villagerConversionTime, Math.min(this.level().getDifficulty().getId() - 1, 0)), EntityPotionEffectEvent.Cause.CONVERSION);
        if (broadcastEntityEvent) {
            this.level().broadcastEntityEvent(this, (byte)16);
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 16) {
            if (!this.isSilent()) {
                this.level().playLocalSound(this.getX(), this.getEyeY(), this.getZ(), SoundEvents.ZOMBIE_VILLAGER_CURE, this.getSoundSource(), 1.0f + super.random.nextFloat(), super.random.nextFloat() * 0.7f + 0.3f, false);
            }
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    private void finishConversion(final ServerLevel level) {
        final Villager converted = this.convertTo(EntityType.VILLAGER, ConversionParams.single(this, false, false), mob -> {
            this.dropPreservedEquipment(level, itemStack -> !EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)).iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final EquipmentSlot equipmentSlot = iterator.next();
                final SlotAccess slot = mob.getSlot(equipmentSlot.getIndex() + 300);
                if (slot != null) {
                    slot.set(this.getItemBySlot(equipmentSlot));
                }
            }
            mob.setVillagerData(this.getVillagerData());
            if (this.gossips != null) {
                mob.setGossips(this.gossips);
            }
            if (this.tradeOffers != null) {
                mob.setOffers(this.tradeOffers.copy());
            }
            mob.setVillagerXp(this.villagerXp);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.CONVERSION, null);
            mob.refreshBrain(level);
            if (this.conversionStarter != null) {
                final Player playerByUuid = level.getGlobalPlayerByUUID(this.conversionStarter);
                if (playerByUuid instanceof final ServerPlayer serverPlayer) {
                    CriteriaTriggers.CURED_ZOMBIE_VILLAGER.trigger(serverPlayer, this, mob);
                    level.onReputationEvent(ReputationEventType.ZOMBIE_VILLAGER_CURED, playerByUuid, mob);
                }
            }
            mob.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0), EntityPotionEffectEvent.Cause.CONVERSION);
            if (!this.isSilent()) {
                level.levelEvent(null, 1027, this.blockPosition(), 0);
            }
            return;
        }, EntityTransformEvent.TransformReason.CURED, CreatureSpawnEvent.SpawnReason.CURED);
        if (converted == null) {
            ((org.bukkit.entity.ZombieVillager)this.getBukkitEntity()).setConversionTime(-1);
        }
    }
    
    @VisibleForTesting
    public void setVillagerConversionTime(final int villagerConversionTime) {
        this.villagerConversionTime = villagerConversionTime;
    }
    
    private int getConversionProgress() {
        int i = 1;
        if (super.random.nextFloat() < 0.01f) {
            int i2 = 0;
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i3 = (int)this.getX() - 4; i3 < (int)this.getX() + 4 && i2 < 14; ++i3) {
                for (int i4 = (int)this.getY() - 4; i4 < (int)this.getY() + 4 && i2 < 14; ++i4) {
                    for (int i5 = (int)this.getZ() - 4; i5 < (int)this.getZ() + 4 && i2 < 14; ++i5) {
                        final BlockState blockState = this.level().getBlockState(mutableBlockPos.set(i3, i4, i5));
                        if (blockState.is(Blocks.IRON_BARS) || blockState.getBlock() instanceof BedBlock) {
                            if (super.random.nextFloat() < 0.3f) {
                                ++i;
                            }
                            ++i2;
                        }
                    }
                }
            }
        }
        return i;
    }
    
    @Override
    public float getVoicePitch() {
        return this.isBaby() ? ((super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 2.0f) : ((super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.ZOMBIE_VILLAGER_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_VILLAGER_DEATH;
    }
    
    public SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_VILLAGER_STEP;
    }
    
    public void setTradeOffers(final MerchantOffers tradeOffers) {
        this.tradeOffers = tradeOffers;
    }
    
    public void setGossips(final GossipContainer gossips) {
        this.gossips = gossips;
    }
    
    @Override
    public void setVillagerData(final VillagerData data) {
        final VillagerData villagerData = this.getVillagerData();
        if (!villagerData.profession().equals(data.profession())) {
            this.tradeOffers = null;
        }
        super.entityData.set(ZombieVillager.DATA_VILLAGER_DATA, data);
    }
    
    @Override
    public VillagerData getVillagerData() {
        return super.entityData.get(ZombieVillager.DATA_VILLAGER_DATA);
    }
    
    public int getVillagerXp() {
        return this.villagerXp;
    }
    
    public void setVillagerXp(final int villagerXp) {
        this.villagerXp = villagerXp;
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.VILLAGER_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVillagerData().type()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.VILLAGER_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.VILLAGER_VARIANT) {
            final Holder<VillagerType> holder = Entity.castComponentValue(DataComponents.VILLAGER_VARIANT, value);
            this.setVillagerData(this.getVillagerData().withType(holder));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    static {
        DATA_CONVERTING_ID = SynchedEntityData.defineId(ZombieVillager.class, EntityDataSerializers.BOOLEAN);
        DATA_VILLAGER_DATA = SynchedEntityData.defineId(ZombieVillager.class, EntityDataSerializers.VILLAGER_DATA);
        REASONS_NOT_TO_SET_TYPE = EnumSet.of(EntitySpawnReason.LOAD, new EntitySpawnReason[] { EntitySpawnReason.DIMENSION_TRAVEL, EntitySpawnReason.CONVERSION, EntitySpawnReason.SPAWN_ITEM_USE, EntitySpawnReason.SPAWNER, EntitySpawnReason.TRIAL_SPAWNER });
    }
}
