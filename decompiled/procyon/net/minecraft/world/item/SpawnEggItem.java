// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import com.google.common.collect.Maps;
import net.minecraft.server.permissions.Permissions;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Mob;
import java.util.function.Supplier;
import java.util.function.Function;
import java.util.Optional;
import net.minecraft.world.flag.FeatureFlagSet;
import com.google.common.collect.Iterables;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Direction;
import java.util.Objects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Spawner;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.entity.EntityType;
import java.util.Map;

public class SpawnEggItem extends Item
{
    private static final Map<EntityType<?>, SpawnEggItem> BY_ID;
    
    public SpawnEggItem(final Properties properties) {
        super(properties);
        final TypedEntityData<EntityType<?>> typedEntityData = this.components().get((DataComponentType<? extends TypedEntityData<EntityType<?>>>)DataComponents.ENTITY_DATA);
        if (typedEntityData != null) {
            SpawnEggItem.BY_ID.put(typedEntityData.type(), this);
        }
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        }
        final ServerLevel serverLevel = (ServerLevel)level;
        final ItemStack itemInHand = context.getItemInHand();
        final BlockPos clickedPos = context.getClickedPos();
        final Direction clickedFace = context.getClickedFace();
        final BlockState blockState = level.getBlockState(clickedPos);
        final BlockEntity blockEntity = level.getBlockEntity(clickedPos);
        if (!(blockEntity instanceof Spawner)) {
            BlockPos blockPos;
            if (blockState.getCollisionShape(level, clickedPos).isEmpty()) {
                blockPos = clickedPos;
            }
            else {
                blockPos = clickedPos.relative(clickedFace);
            }
            return this.spawnMob(context.getPlayer(), itemInHand, level, blockPos, true, !Objects.equals(clickedPos, blockPos) && clickedFace == Direction.UP);
        }
        final Spawner spawner = (Spawner)blockEntity;
        final EntityType<?> type = this.getType(itemInHand);
        if (type == null) {
            return InteractionResult.FAIL;
        }
        if (!serverLevel.isSpawnerBlockEnabled()) {
            final Player player = context.getPlayer();
            if (player instanceof final ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.translatable("advMode.notEnabled.spawner"));
            }
            return InteractionResult.FAIL;
        }
        if (level.paperConfig().entities.spawning.disableMobSpawnerSpawnEggTransformation) {
            return InteractionResult.FAIL;
        }
        spawner.setEntityId(type, level.getRandom());
        level.sendBlockUpdated(clickedPos, blockState, blockState, 3);
        level.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, clickedPos);
        itemInHand.shrink(1);
        return InteractionResult.SUCCESS;
    }
    
    private InteractionResult spawnMob(final LivingEntity owner, final ItemStack stack, final Level level, final BlockPos pos, final boolean shouldOffsetY, final boolean shouldOffsetYMore) {
        final EntityType<?> type = this.getType(stack);
        if (type == null) {
            return InteractionResult.FAIL;
        }
        if (!type.isAllowedInPeaceful(stack.get((DataComponentType<? extends TypedEntityData>)DataComponents.ENTITY_DATA).getUnsafe()) && level.getDifficulty() == Difficulty.PEACEFUL) {
            return InteractionResult.FAIL;
        }
        if (type.spawn((ServerLevel)level, stack, owner, pos, EntitySpawnReason.SPAWN_ITEM_USE, shouldOffsetY, shouldOffsetYMore) != null) {
            stack.consume(1, owner);
            level.gameEvent(owner, GameEvent.ENTITY_PLACE, pos);
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final BlockHitResult playerPovHitResult = Item.getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (playerPovHitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        }
        final ServerLevel serverLevel = (ServerLevel)level;
        final BlockPos blockPos = playerPovHitResult.getBlockPos();
        if (!(level.getBlockState(blockPos).getBlock() instanceof LiquidBlock)) {
            return InteractionResult.PASS;
        }
        if (level.mayInteract(player, blockPos) && player.mayUseItemAt(blockPos, playerPovHitResult.getDirection(), itemInHand)) {
            final InteractionResult interactionResult = this.spawnMob(player, itemInHand, level, blockPos, false, false);
            if (interactionResult == InteractionResult.SUCCESS) {
                player.awardStat(Stats.ITEM_USED.get(this));
            }
            return interactionResult;
        }
        return InteractionResult.FAIL;
    }
    
    public boolean spawnsEntity(final ItemStack stack, final EntityType<?> entityType) {
        return Objects.equals(this.getType(stack), entityType);
    }
    
    public static SpawnEggItem byId(final EntityType<?> type) {
        return SpawnEggItem.BY_ID.get(type);
    }
    
    public static Iterable<SpawnEggItem> eggs() {
        return Iterables.unmodifiableIterable((Iterable<? extends SpawnEggItem>)SpawnEggItem.BY_ID.values());
    }
    
    public EntityType<?> getType(final ItemStack stack) {
        final TypedEntityData<EntityType<?>> typedEntityData = stack.get((DataComponentType<? extends TypedEntityData<EntityType<?>>>)DataComponents.ENTITY_DATA);
        return (typedEntityData != null) ? typedEntityData.type() : null;
    }
    
    @Override
    public FeatureFlagSet requiredFeatures() {
        return Optional.ofNullable((Object)this.components().get((DataComponentType<? extends T>)DataComponents.ENTITY_DATA)).map((Function<? super Object, ?>)TypedEntityData::type).map((Function<? super Object, ? extends FeatureFlagSet>)EntityType::requiredFeatures).orElseGet(FeatureFlagSet::of);
    }
    
    public Optional<Mob> spawnOffspringFromSpawnEgg(final Player player, final Mob mob, final EntityType<? extends Mob> entityType, final ServerLevel level, final Vec3 pos, final ItemStack stack) {
        if (!this.spawnsEntity(stack, entityType)) {
            return Optional.empty();
        }
        Mob breedOffspring;
        if (mob instanceof final AgeableMob ageableMob) {
            breedOffspring = ageableMob.getBreedOffspring(level, ageableMob);
        }
        else {
            breedOffspring = (Mob)entityType.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        }
        if (breedOffspring == null) {
            return Optional.empty();
        }
        breedOffspring.setBaby(true);
        if (!breedOffspring.isBaby()) {
            return Optional.empty();
        }
        breedOffspring.snapTo(pos.x(), pos.y(), pos.z(), 0.0f, 0.0f);
        breedOffspring.applyComponentsFromItemStack(stack);
        level.addFreshEntityWithPassengers(breedOffspring, CreatureSpawnEvent.SpawnReason.SPAWNER_EGG);
        stack.consume(1, player);
        return Optional.of(breedOffspring);
    }
    
    @Override
    public boolean shouldPrintOpWarning(final ItemStack stack, final Player player) {
        if (player != null && player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            final TypedEntityData<EntityType<?>> typedEntityData = stack.get((DataComponentType<? extends TypedEntityData<EntityType<?>>>)DataComponents.ENTITY_DATA);
            if (typedEntityData != null) {
                return typedEntityData.type().onlyOpCanSetNbt();
            }
        }
        return false;
    }
    
    static {
        BY_ID = Maps.newIdentityHashMap();
    }
}
