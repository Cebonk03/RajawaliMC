// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.cow;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.level.block.state.BlockState;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import org.bukkit.event.player.PlayerShearEntityEvent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import java.util.List;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import java.util.UUID;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Shearable;

public class MushroomCow extends AbstractCow implements Shearable
{
    public static final EntityDataAccessor<Integer> DATA_TYPE;
    private static final int MUTATE_CHANCE = 1024;
    private static final String TAG_STEW_EFFECTS = "stew_effects";
    public SuspiciousStewEffects stewEffects;
    private UUID lastLightningBoltUUID;
    
    public MushroomCow(final EntityType<? extends MushroomCow> type, final Level level) {
        super(type, level);
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return level.getBlockState(pos.below()).is(Blocks.MYCELIUM) ? 10.0f : level.getPathfindingCostFromLightLevels(pos);
    }
    
    public static boolean checkMushroomSpawnRules(final EntityType<MushroomCow> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.MOOSHROOMS_SPAWNABLE_ON) && Animal.isBrightEnoughToSpawn(level, pos);
    }
    
    @Override
    public void thunderHit(final ServerLevel level, final LightningBolt lightning) {
        final UUID uuid = lightning.getUUID();
        if (!uuid.equals(this.lastLightningBoltUUID)) {
            this.setVariant((this.getVariant() == Variant.RED) ? Variant.BROWN : Variant.RED);
            this.lastLightningBoltUUID = uuid;
            this.playSound(SoundEvents.MOOSHROOM_CONVERT, 2.0f, 1.0f);
        }
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MushroomCow.DATA_TYPE, Variant.DEFAULT.id);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(Items.BOWL) && !this.isBaby()) {
            boolean flag = false;
            ItemStack itemStack;
            if (this.stewEffects != null) {
                flag = true;
                itemStack = new ItemStack(Items.SUSPICIOUS_STEW);
                itemStack.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, this.stewEffects);
                this.stewEffects = null;
            }
            else {
                itemStack = new ItemStack(Items.MUSHROOM_STEW);
            }
            final ItemStack itemStack2 = ItemUtils.createFilledResult(itemInHand, player, itemStack, false);
            player.setItemInHand(hand, itemStack2);
            SoundEvent soundEvent;
            if (flag) {
                soundEvent = SoundEvents.MOOSHROOM_MILK_SUSPICIOUSLY;
            }
            else {
                soundEvent = SoundEvents.MOOSHROOM_MILK;
            }
            this.playSound(soundEvent, 1.0f, 1.0f);
            return InteractionResult.SUCCESS;
        }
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
        if (this.getVariant() != Variant.BROWN) {
            return super.mobInteract(player, hand);
        }
        final Optional<SuspiciousStewEffects> effectsFromItemStack = this.getEffectsFromItemStack(itemInHand);
        if (effectsFromItemStack.isEmpty()) {
            return super.mobInteract(player, hand);
        }
        if (this.stewEffects != null) {
            for (int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.SMOKE, this.getX() + super.random.nextDouble() / 2.0, this.getY(0.5), this.getZ() + super.random.nextDouble() / 2.0, 0.0, super.random.nextDouble() / 5.0, 0.0);
            }
        }
        else {
            itemInHand.consume(1, player);
            final SpellParticleOption spellParticleOption = SpellParticleOption.create(ParticleTypes.EFFECT, -1, 1.0f);
            for (int i2 = 0; i2 < 4; ++i2) {
                this.level().addParticle(spellParticleOption, this.getX() + super.random.nextDouble() / 2.0, this.getY(0.5), this.getZ() + super.random.nextDouble() / 2.0, 0.0, super.random.nextDouble() / 5.0, 0.0);
            }
            this.stewEffects = effectsFromItemStack.get();
            this.playSound(SoundEvents.MOOSHROOM_EAT, 2.0f, 1.0f);
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public void shear(final ServerLevel level, final SoundSource source, final ItemStack shears) {
        this.shear(level, source, shears, this.generateDefaultDrops(level, shears));
    }
    
    @Override
    public List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack shears) {
        final List<ItemStack> drops = new ObjectArrayList<ItemStack>();
        this.dropFromShearingLootTable(level, BuiltInLootTables.SHEAR_MOOSHROOM, shears, (ignored, stack) -> {
            for (int i = 0; i < stack.getCount(); ++i) {
                drops.add(stack.copyWithCount(1));
            }
            return;
        });
        return drops;
    }
    
    @Override
    public void shear(final ServerLevel level, final SoundSource source, final ItemStack shears, final List<ItemStack> drops) {
        level.playSound(null, this, SoundEvents.MOOSHROOM_SHEAR, source, 1.0f, 1.0f);
        this.convertTo(EntityType.COW, ConversionParams.single(this, false, false), cow -> {
            level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(0.5), this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            drops.forEach(drop -> this.spawnAtLocation(level, new ItemEntity(this.level(), this.getX(), this.getY(1.0), this.getZ(), drop)));
        }, EntityTransformEvent.TransformReason.SHEARED, CreatureSpawnEvent.SpawnReason.SHEARED);
    }
    
    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isBaby();
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Type", Variant.CODEC, this.getVariant());
        output.storeNullable("stew_effects", SuspiciousStewEffects.CODEC, this.stewEffects);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setVariant(input.read("Type", Variant.CODEC).orElse(Variant.DEFAULT));
        this.stewEffects = input.read("stew_effects", SuspiciousStewEffects.CODEC).orElse(null);
    }
    
    private Optional<SuspiciousStewEffects> getEffectsFromItemStack(final ItemStack stack) {
        final SuspiciousEffectHolder suspiciousEffectHolder = SuspiciousEffectHolder.tryGet(stack.getItem());
        return (suspiciousEffectHolder != null) ? Optional.of(suspiciousEffectHolder.getSuspiciousEffects()) : Optional.empty();
    }
    
    public void setVariant(final Variant variant) {
        super.entityData.set(MushroomCow.DATA_TYPE, variant.id);
    }
    
    public Variant getVariant() {
        return Variant.byId(super.entityData.get(MushroomCow.DATA_TYPE));
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.MOOSHROOM_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.MOOSHROOM_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.MOOSHROOM_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.MOOSHROOM_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    @Override
    public MushroomCow getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final MushroomCow mushroomCow = EntityType.MOOSHROOM.create(level, EntitySpawnReason.BREEDING);
        if (mushroomCow != null) {
            mushroomCow.setVariant(this.getOffspringVariant((MushroomCow)partner));
        }
        return mushroomCow;
    }
    
    private Variant getOffspringVariant(final MushroomCow partner) {
        final Variant variant = this.getVariant();
        final Variant variant2 = partner.getVariant();
        Variant variant3;
        if (variant == variant2 && super.random.nextInt(1024) == 0) {
            variant3 = ((variant == Variant.BROWN) ? Variant.RED : Variant.BROWN);
        }
        else {
            variant3 = (super.random.nextBoolean() ? variant : variant2);
        }
        return variant3;
    }
    
    static {
        DATA_TYPE = SynchedEntityData.defineId(MushroomCow.class, EntityDataSerializers.INT);
    }
    
    public enum Variant implements StringRepresentable
    {
        RED("red", 0, Blocks.RED_MUSHROOM.defaultBlockState()), 
        BROWN("brown", 1, Blocks.BROWN_MUSHROOM.defaultBlockState());
        
        public static final Variant DEFAULT;
        public static final Codec<Variant> CODEC;
        private static final IntFunction<Variant> BY_ID;
        public static final StreamCodec<ByteBuf, Variant> STREAM_CODEC;
        private final String type;
        final int id;
        private final BlockState blockState;
        
        private Variant(final String type, final int id, final BlockState blockState) {
            this.type = type;
            this.id = id;
            this.blockState = blockState;
        }
        
        public BlockState getBlockState() {
            return this.blockState;
        }
        
        @Override
        public String getSerializedName() {
            return this.type;
        }
        
        private int id() {
            return this.id;
        }
        
        static Variant byId(final int id) {
            return Variant.BY_ID.apply(id);
        }
        
        static {
            DEFAULT = Variant.RED;
            CODEC = StringRepresentable.fromEnum(Variant::values);
            BY_ID = ByIdMap.continuous(Variant::id, values(), ByIdMap.OutOfBoundsStrategy.CLAMP);
            STREAM_CODEC = ByteBufCodecs.idMapper(Variant.BY_ID, Variant::id);
        }
    }
}
