// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.sheep;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import org.bukkit.event.entity.SheepRegrowWoolEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.bukkit.event.player.PlayerShearEntityEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import java.util.List;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import com.universeprojects.ticklimiter.manager.TLManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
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
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.item.DyeColor;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.animal.Animal;

public class Sheep extends Animal implements Shearable
{
    private static final int EAT_ANIMATION_TICKS = 40;
    public static final EntityDataAccessor<Byte> DATA_WOOL_ID;
    private static final DyeColor DEFAULT_COLOR;
    private static final boolean DEFAULT_SHEARED = false;
    private int eatAnimationTick;
    private EatBlockGoal eatBlockGoal;
    
    public Sheep(final EntityType<? extends Sheep> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void registerGoals() {
        this.eatBlockGoal = new EatBlockGoal(this);
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
        super.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        super.goalSelector.addGoal(3, new TemptGoal(this, 1.1, GlobalTemptationLookup.SHEEP_FOOD, false));
        super.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        super.goalSelector.addGoal(5, this.eatBlockGoal);
        super.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
        super.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        super.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.SHEEP_FOOD);
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.eatAnimationTick = this.eatBlockGoal.getEatAnimationTick();
        super.customServerAiStep(level);
    }
    
    @Override
    public void aiStep() {
        if (this.level().isClientSide()) {
            this.eatAnimationTick = Math.max(0, this.eatAnimationTick - 1);
        }
        if (TLManager.getTickLimiter().doTick(super.tickCount, super.ticksToSkip)) {
            super.aiStep();
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.23000000417232513);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Sheep.DATA_WOOL_ID, (Byte)0);
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 10) {
            this.eatAnimationTick = 40;
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    public float getHeadEatPositionScale(final float partialTick) {
        if (this.eatAnimationTick <= 0) {
            return 0.0f;
        }
        if (this.eatAnimationTick >= 4 && this.eatAnimationTick <= 36) {
            return 1.0f;
        }
        return (this.eatAnimationTick < 4) ? ((this.eatAnimationTick - partialTick) / 4.0f) : (-(this.eatAnimationTick - 40 - partialTick) / 4.0f);
    }
    
    public float getHeadEatAngleScale(final float partialTick) {
        if (this.eatAnimationTick > 4 && this.eatAnimationTick <= 36) {
            final float f = (this.eatAnimationTick - 4 - partialTick) / 32.0f;
            return 0.62831855f + 0.21991149f * Mth.sin(f * 28.7f);
        }
        return (this.eatAnimationTick > 0) ? 0.62831855f : (this.getXRot(partialTick) * 0.017453292f);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(Items.SHEARS)) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                if (this.readyForShearing()) {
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
                    return InteractionResult.SUCCESS_SERVER;
                }
            }
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }
    
    @Override
    public void shear(final ServerLevel level, final SoundSource source, final ItemStack shears) {
        this.shear(level, source, shears, this.generateDefaultDrops(level, shears));
    }
    
    @Override
    public List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack shears) {
        final List<ItemStack> drops = new ObjectArrayList<ItemStack>();
        this.dropFromShearingLootTable(level, BuiltInLootTables.SHEAR_SHEEP, shears, (ignored, stack) -> {
            for (int i = 0; i < stack.getCount(); ++i) {
                drops.add(stack.copyWithCount(1));
            }
            return;
        });
        return drops;
    }
    
    @Override
    public void shear(final ServerLevel level, final SoundSource source, final ItemStack shears, final List<ItemStack> drops) {
        level.playSound(null, this, SoundEvents.SHEEP_SHEAR, source, 1.0f, 1.0f);
        drops.forEach(itemStack -> {
            super.forceDrops = true;
            final ItemEntity itemEntity = this.spawnAtLocation(level, itemStack, 1.0f);
            super.forceDrops = false;
            if (itemEntity != null) {
                itemEntity.setDeltaMovement(itemEntity.getDeltaMovement().add((super.random.nextFloat() - super.random.nextFloat()) * 0.1f, super.random.nextFloat() * 0.05f, (super.random.nextFloat() - super.random.nextFloat()) * 0.1f));
            }
            return;
        });
        this.setSheared(true);
    }
    
    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isSheared() && !this.isBaby();
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Sheared", this.isSheared());
        output.store("Color", DyeColor.LEGACY_ID_CODEC, this.getColor());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setSheared(input.getBooleanOr("Sheared", false));
        this.setColor(input.read("Color", DyeColor.LEGACY_ID_CODEC).orElse(Sheep.DEFAULT_COLOR));
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.SHEEP_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.SHEEP_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.SHEEP_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        this.playSound(SoundEvents.SHEEP_STEP, 0.15f, 1.0f);
    }
    
    public DyeColor getColor() {
        return DyeColor.byId(super.entityData.get(Sheep.DATA_WOOL_ID) & 0xF);
    }
    
    public void setColor(final DyeColor color) {
        final byte b = super.entityData.get(Sheep.DATA_WOOL_ID);
        super.entityData.set(Sheep.DATA_WOOL_ID, (byte)((b & 0xF0) | (color.getId() & 0xF)));
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.SHEEP_COLOR) ? Entity.castComponentValue((DataComponentType<T>)component, this.getColor()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.SHEEP_COLOR);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.SHEEP_COLOR) {
            this.setColor(Entity.castComponentValue(DataComponents.SHEEP_COLOR, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    public boolean isSheared() {
        return (super.entityData.get(Sheep.DATA_WOOL_ID) & 0x10) != 0x0;
    }
    
    public void setSheared(final boolean sheared) {
        final byte b = super.entityData.get(Sheep.DATA_WOOL_ID);
        if (sheared) {
            super.entityData.set(Sheep.DATA_WOOL_ID, (byte)(b | 0x10));
        }
        else {
            super.entityData.set(Sheep.DATA_WOOL_ID, (byte)(b & 0xFFFFFFEF));
        }
    }
    
    public static DyeColor getRandomSheepColor(final ServerLevelAccessor level, final BlockPos pos) {
        final Holder<Biome> biome = level.getBiome(pos);
        return SheepColorSpawnRules.getSheepColor(biome, level.getRandom());
    }
    
    @Override
    public Sheep getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Sheep sheep = EntityType.SHEEP.create(level, EntitySpawnReason.BREEDING);
        if (sheep != null) {
            final DyeColor color = this.getColor();
            final DyeColor color2 = ((Sheep)partner).getColor();
            sheep.setColor(DyeColor.getMixedColor(level, color, color2));
        }
        return sheep;
    }
    
    @Override
    public void ate() {
        if (!new SheepRegrowWoolEvent((org.bukkit.entity.Sheep)this.getBukkitEntity()).callEvent()) {
            return;
        }
        super.ate();
        this.setSheared(false);
        if (this.isBaby()) {
            this.ageUp(60);
        }
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        this.setColor(getRandomSheepColor(level, this.blockPosition()));
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    static {
        DATA_WOOL_ID = SynchedEntityData.defineId(Sheep.class, EntityDataSerializers.BYTE);
        DEFAULT_COLOR = DyeColor.WHITE;
    }
}
