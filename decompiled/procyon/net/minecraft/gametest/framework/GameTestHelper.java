// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.resources.ResourceKey;
import java.util.function.Consumer;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.block.Mirror;
import java.util.stream.LongStream;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import java.util.Objects;
import java.util.Iterator;
import net.minecraft.world.level.BlockGetter;
import java.util.function.IntPredicate;
import java.util.function.Supplier;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.Blocks;
import io.netty.channel.ChannelHandler;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Direction;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.Position;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.ArrayList;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Item;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class GameTestHelper
{
    private final GameTestInfo testInfo;
    private boolean finalCheckAdded;
    
    public GameTestHelper(final GameTestInfo testInfo) {
        this.testInfo = testInfo;
    }
    
    public GameTestAssertException assertionException(final Component message) {
        return new GameTestAssertException(message, this.testInfo.getTick());
    }
    
    public GameTestAssertException assertionException(final String messageKey, final Object... args) {
        return this.assertionException(Component.translatableEscape(messageKey, args));
    }
    
    public GameTestAssertPosException assertionException(final BlockPos pos, final Component message) {
        return new GameTestAssertPosException(message, this.absolutePos(pos), pos, this.testInfo.getTick());
    }
    
    public GameTestAssertPosException assertionException(final BlockPos pos, final String messageKey, final Object... args) {
        return this.assertionException(pos, Component.translatableEscape(messageKey, args));
    }
    
    public ServerLevel getLevel() {
        return this.testInfo.getLevel();
    }
    
    public BlockState getBlockState(final BlockPos pos) {
        return this.getLevel().getBlockState(this.absolutePos(pos));
    }
    
    public <T extends BlockEntity> T getBlockEntity(final BlockPos pos, final Class<T> clazz) {
        final BlockEntity blockEntity = this.getLevel().getBlockEntity(this.absolutePos(pos));
        if (blockEntity == null) {
            throw this.assertionException(pos, "test.error.missing_block_entity", new Object[0]);
        }
        if (clazz.isInstance(blockEntity)) {
            return clazz.cast(blockEntity);
        }
        throw this.assertionException(pos, "test.error.wrong_block_entity", blockEntity.getType().builtInRegistryHolder().getRegisteredName());
    }
    
    public void killAllEntities() {
        this.killAllEntitiesOfClass(Entity.class);
    }
    
    public void killAllEntitiesOfClass(final Class<? extends Entity> entityClass) {
        final AABB bounds = this.getBounds();
        final List<? extends Entity> entitiesOfClass = this.getLevel().getEntitiesOfClass(entityClass, bounds.inflate(1.0), entity -> !(entity instanceof Player));
        entitiesOfClass.forEach(entity -> entity.kill(this.getLevel()));
    }
    
    public ItemEntity spawnItem(final Item item, final Vec3 pos) {
        final ServerLevel level = this.getLevel();
        final Vec3 vec3 = this.absoluteVec(pos);
        final ItemEntity itemEntity = new ItemEntity(level, vec3.x, vec3.y, vec3.z, new ItemStack(item, 1));
        itemEntity.setDeltaMovement(0.0, 0.0, 0.0);
        level.addFreshEntity(itemEntity);
        return itemEntity;
    }
    
    public ItemEntity spawnItem(final Item item, final float x, final float y, final float z) {
        return this.spawnItem(item, new Vec3(x, y, z));
    }
    
    public ItemEntity spawnItem(final Item item, final BlockPos pos) {
        return this.spawnItem(item, (float)pos.getX(), (float)pos.getY(), (float)pos.getZ());
    }
    
    public <E extends Entity> E spawn(final EntityType<E> type, final BlockPos pos) {
        return this.spawn(type, Vec3.atBottomCenterOf(pos));
    }
    
    public <E extends Entity> List<E> spawn(final EntityType<E> type, final BlockPos pos, final int count) {
        return this.spawn(type, Vec3.atBottomCenterOf(pos), count);
    }
    
    public <E extends Entity> List<E> spawn(final EntityType<E> type, final Vec3 pos, final int count) {
        final List<E> list = new ArrayList<E>();
        for (int i = 0; i < count; ++i) {
            list.add(this.spawn(type, pos));
        }
        return list;
    }
    
    public <E extends Entity> E spawn(final EntityType<E> type, final Vec3 pos) {
        return this.spawn(type, pos, null);
    }
    
    public <E extends Entity> E spawn(final EntityType<E> type, final Vec3 pos, final EntitySpawnReason spawnReason) {
        final ServerLevel level = this.getLevel();
        final E entity = type.create(level, EntitySpawnReason.STRUCTURE);
        if (entity == null) {
            throw this.assertionException(BlockPos.containing(pos), "test.error.spawn_failure", type.builtInRegistryHolder().getRegisteredName());
        }
        if (entity instanceof final Mob mob) {
            mob.setPersistenceRequired();
        }
        final Vec3 vec3 = this.absoluteVec(pos);
        final float f = entity.rotate(this.getTestRotation());
        entity.snapTo(vec3.x, vec3.y, vec3.z, f, entity.getXRot());
        entity.setYBodyRot(f);
        entity.setYHeadRot(f);
        if (spawnReason != null && entity instanceof Mob) {
            final Mob mob2 = (Mob)entity;
            mob2.finalizeSpawn(this.getLevel(), this.getLevel().getCurrentDifficultyAt(mob2.blockPosition()), spawnReason, null);
        }
        level.addFreshEntityWithPassengers(entity);
        return entity;
    }
    
    public <E extends Mob> E spawn(final EntityType<E> type, final int x, final int y, final int z, final EntitySpawnReason spawnReason) {
        return this.spawn(type, new Vec3(x, y, z), spawnReason);
    }
    
    public void hurt(final Entity entity, final DamageSource damageSource, final float amount) {
        entity.hurtServer(this.getLevel(), damageSource, amount);
    }
    
    public void kill(final Entity entity) {
        entity.kill(this.getLevel());
    }
    
    public <E extends Entity> E findOneEntity(final EntityType<E> type) {
        return this.findClosestEntity(type, 0, 0, 0, 2.147483647E9);
    }
    
    public <E extends Entity> E findClosestEntity(final EntityType<E> type, final int x, final int y, final int z, final double radius) {
        final List<E> list = this.findEntities(type, x, y, z, radius);
        if (list.isEmpty()) {
            throw this.assertionException("test.error.expected_entity_around", type.getDescription(), x, y, z);
        }
        if (list.size() > 1) {
            throw this.assertionException("test.error.too_many_entities", type.toShortString(), x, y, z, list.size());
        }
        final Vec3 vec3 = this.absoluteVec(new Vec3(x, y, z));
        list.sort((first, second) -> {
            final double d = first.position().distanceTo(vec3);
            final double d2 = second.position().distanceTo(vec3);
            return Double.compare(d, d2);
        });
        return list.get(0);
    }
    
    public <E extends Entity> List<E> findEntities(final EntityType<E> type, final int x, final int y, final int z, final double radius) {
        return this.findEntities(type, Vec3.atBottomCenterOf(new BlockPos(x, y, z)), radius);
    }
    
    public <E extends Entity> List<E> findEntities(final EntityType<E> type, final Vec3 pos, final double radius) {
        final ServerLevel level = this.getLevel();
        final Vec3 vec3 = this.absoluteVec(pos);
        final AABB structureBounds = this.testInfo.getStructureBounds();
        final AABB aabb = new AABB(vec3.add(-radius, -radius, -radius), vec3.add(radius, radius, radius));
        return level.getEntities((EntityTypeTest<Entity, E>)type, structureBounds, entity -> entity.getBoundingBox().intersects(aabb) && entity.isAlive());
    }
    
    public <E extends Entity> E spawn(final EntityType<E> type, final int x, final int y, final int z) {
        return this.spawn(type, new BlockPos(x, y, z));
    }
    
    public <E extends Entity> E spawn(final EntityType<E> type, final float x, final float y, final float z) {
        return this.spawn(type, new Vec3(x, y, z));
    }
    
    public <E extends Mob> E spawnWithNoFreeWill(final EntityType<E> type, final BlockPos pos) {
        final E mob = this.spawn(type, pos);
        mob.removeFreeWill();
        return mob;
    }
    
    public <E extends Mob> E spawnWithNoFreeWill(final EntityType<E> type, final int x, final int y, final int z) {
        return this.spawnWithNoFreeWill(type, new BlockPos(x, y, z));
    }
    
    public <E extends Mob> E spawnWithNoFreeWill(final EntityType<E> type, final Vec3 pos) {
        final E mob = this.spawn(type, pos);
        mob.removeFreeWill();
        return mob;
    }
    
    public <E extends Mob> E spawnWithNoFreeWill(final EntityType<E> type, final float x, final float y, final float z) {
        return this.spawnWithNoFreeWill(type, new Vec3(x, y, z));
    }
    
    public void moveTo(final Mob mob, final float x, final float y, final float z) {
        final Vec3 vec3 = this.absoluteVec(new Vec3(x, y, z));
        mob.snapTo(vec3.x, vec3.y, vec3.z, mob.getYRot(), mob.getXRot());
    }
    
    public GameTestSequence walkTo(final Mob mob, final BlockPos pos, final float speed) {
        return this.startSequence().thenExecuteAfter(2, () -> {
            final Path path = mob.getNavigation().createPath(this.absolutePos(pos), 0);
            mob.getNavigation().moveTo(path, speed);
        });
    }
    
    public void pressButton(final int x, final int y, final int z) {
        this.pressButton(new BlockPos(x, y, z));
    }
    
    public void pressButton(final BlockPos pos) {
        this.assertBlockTag(BlockTags.BUTTONS, pos);
        final BlockPos blockPos = this.absolutePos(pos);
        final BlockState blockState = this.getLevel().getBlockState(blockPos);
        final ButtonBlock buttonBlock = (ButtonBlock)blockState.getBlock();
        buttonBlock.press(blockState, this.getLevel(), blockPos, null);
    }
    
    public void useBlock(final BlockPos pos) {
        this.useBlock(pos, this.makeMockPlayer(GameType.CREATIVE));
    }
    
    public void useBlock(final BlockPos pos, final Player player) {
        final BlockPos blockPos = this.absolutePos(pos);
        this.useBlock(pos, player, new BlockHitResult(Vec3.atCenterOf(blockPos), Direction.NORTH, blockPos, true));
    }
    
    public void useBlock(final BlockPos pos, final Player player, final BlockHitResult result) {
        final BlockPos blockPos = this.absolutePos(pos);
        final BlockState blockState = this.getLevel().getBlockState(blockPos);
        final InteractionHand interactionHand = InteractionHand.MAIN_HAND;
        final InteractionResult interactionResult = blockState.useItemOn(player.getItemInHand(interactionHand), this.getLevel(), player, interactionHand, result);
        if (!interactionResult.consumesAction() && (!(interactionResult instanceof InteractionResult.TryEmptyHandInteraction) || !blockState.useWithoutItem(this.getLevel(), player, result).consumesAction())) {
            final UseOnContext useOnContext = new UseOnContext(player, interactionHand, result);
            player.getItemInHand(interactionHand).useOn(useOnContext);
        }
    }
    
    public LivingEntity makeAboutToDrown(final LivingEntity entity) {
        entity.setAirSupply(0);
        entity.setHealth(0.25f);
        return entity;
    }
    
    public LivingEntity withLowHealth(final LivingEntity entity) {
        entity.setHealth(0.25f);
        return entity;
    }
    
    public Player makeMockPlayer(final GameType gameType) {
        return new Player(this, this.getLevel(), new GameProfile(UUID.randomUUID(), "test-mock-player")) {
            @Override
            public GameType gameMode() {
                return gameType;
            }
            
            @Override
            public boolean isClientAuthoritative() {
                return false;
            }
        };
    }
    
    @Deprecated(forRemoval = true)
    public ServerPlayer makeMockServerPlayerInLevel() {
        final CommonListenerCookie commonListenerCookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-mock-player"), false);
        final ServerPlayer serverPlayer = new ServerPlayer(this, this.getLevel().getServer(), this.getLevel(), commonListenerCookie.gameProfile(), commonListenerCookie.clientInformation()) {
            @Override
            public GameType gameMode() {
                return GameType.CREATIVE;
            }
        };
        final Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(new ChannelHandler[] { connection });
        this.getLevel().getServer().getPlayerList().placeNewPlayer(connection, serverPlayer, commonListenerCookie);
        return serverPlayer;
    }
    
    public void pullLever(final int x, final int y, final int z) {
        this.pullLever(new BlockPos(x, y, z));
    }
    
    public void pullLever(final BlockPos pos) {
        this.assertBlockPresent(Blocks.LEVER, pos);
        final BlockPos blockPos = this.absolutePos(pos);
        final BlockState blockState = this.getLevel().getBlockState(blockPos);
        final LeverBlock leverBlock = (LeverBlock)blockState.getBlock();
        leverBlock.pull(blockState, this.getLevel(), blockPos, null);
    }
    
    public void pulseRedstone(final BlockPos pos, final long delay) {
        this.setBlock(pos, Blocks.REDSTONE_BLOCK);
        this.runAfterDelay(delay, () -> this.setBlock(pos, Blocks.AIR));
    }
    
    public void destroyBlock(final BlockPos pos) {
        this.getLevel().destroyBlock(this.absolutePos(pos), false, null);
    }
    
    public void setBlock(final int x, final int y, final int z, final Block block) {
        this.setBlock(new BlockPos(x, y, z), block);
    }
    
    public void setBlock(final int x, final int y, final int z, final BlockState state) {
        this.setBlock(new BlockPos(x, y, z), state);
    }
    
    public void setBlock(final BlockPos pos, final Block block) {
        this.setBlock(pos, block.defaultBlockState());
    }
    
    public void setBlock(final BlockPos pos, final BlockState state) {
        this.getLevel().setBlock(this.absolutePos(pos), state, 3);
    }
    
    public void setBlock(final BlockPos pos, final Block block, final Direction facing) {
        this.setBlock(pos, block.defaultBlockState(), facing);
    }
    
    public void setBlock(final BlockPos pos, final BlockState state, final Direction facing) {
        BlockState blockState = state;
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            blockState = ((StateHolder<O, BlockState>)state).setValue(HorizontalDirectionalBlock.FACING, facing);
        }
        if (state.hasProperty(BlockStateProperties.FACING)) {
            blockState = ((StateHolder<O, BlockState>)state).setValue(BlockStateProperties.FACING, facing);
        }
        this.getLevel().setBlock(this.absolutePos(pos), blockState, 3);
    }
    
    public void assertBlockPresent(final Block block, final int x, final int y, final int z) {
        this.assertBlockPresent(block, new BlockPos(x, y, z));
    }
    
    public void assertBlockPresent(final Block block, final BlockPos pos) {
        final BlockState blockState = this.getBlockState(pos);
        this.assertBlock(pos, actualBlock -> blockState.is(block), actualBlock -> Component.translatable("test.error.expected_block", block.getName(), actualBlock.getName()));
    }
    
    public void assertBlockNotPresent(final Block block, final int x, final int y, final int z) {
        this.assertBlockNotPresent(block, new BlockPos(x, y, z));
    }
    
    public void assertBlockNotPresent(final Block block, final BlockPos pos) {
        this.assertBlock(pos, actualBlock -> !this.getBlockState(pos).is(block), actualBlock -> Component.translatable("test.error.unexpected_block", block.getName()));
    }
    
    public void assertBlockTag(final TagKey<Block> tag, final BlockPos pos) {
        this.assertBlockState(pos, state -> state.is(tag), state -> Component.translatable("test.error.expected_block_tag", Component.translationArg(tag.location()), state.getBlock().getName()));
    }
    
    public void succeedWhenBlockPresent(final Block block, final int x, final int y, final int z) {
        this.succeedWhenBlockPresent(block, new BlockPos(x, y, z));
    }
    
    public void succeedWhenBlockPresent(final Block block, final BlockPos pos) {
        this.succeedWhen(() -> this.assertBlockPresent(block, pos));
    }
    
    public void assertBlock(final BlockPos pos, final Predicate<Block> predicate, final Function<Block, Component> message) {
        this.assertBlockState(pos, state -> predicate.test(state.getBlock()), state -> message.apply(state.getBlock()));
    }
    
    public <T extends Comparable<T>> void assertBlockProperty(final BlockPos pos, final Property<T> property, final T value) {
        final BlockState blockState = this.getBlockState(pos);
        final boolean hasProperty = blockState.hasProperty(property);
        if (!hasProperty) {
            throw this.assertionException(pos, "test.error.block_property_missing", property.getName(), value);
        }
        if (!blockState.getValue(property).equals(value)) {
            throw this.assertionException(pos, "test.error.block_property_mismatch", property.getName(), value, blockState.getValue(property));
        }
    }
    
    public <T extends Comparable<T>> void assertBlockProperty(final BlockPos pos, final Property<T> property, final Predicate<T> predicate, final Component message) {
        this.assertBlockState(pos, state -> {
            if (!state.hasProperty(property)) {
                return false;
            }
            else {
                final Comparable value = state.getValue((Property<Comparable>)property);
                return predicate.test(value);
            }
        }, state -> message);
    }
    
    public void assertBlockState(final BlockPos pos, final BlockState state) {
        final BlockState blockState = this.getBlockState(pos);
        if (!blockState.equals(state)) {
            throw this.assertionException(pos, "test.error.state_not_equal", state, blockState);
        }
    }
    
    public void assertBlockState(final BlockPos pos, final Predicate<BlockState> predicate, final Function<BlockState, Component> message) {
        final BlockState blockState = this.getBlockState(pos);
        if (!predicate.test(blockState)) {
            throw this.assertionException(pos, message.apply(blockState));
        }
    }
    
    public <T extends BlockEntity> void assertBlockEntityData(final BlockPos pos, final Class<T> blockEntityClass, final Predicate<T> predicate, final Supplier<Component> message) {
        final T blockEntity = this.getBlockEntity(pos, blockEntityClass);
        if (!predicate.test(blockEntity)) {
            throw this.assertionException(pos, message.get());
        }
    }
    
    public void assertRedstoneSignal(final BlockPos pos, final Direction direction, final IntPredicate signalStrengthPredicate, final Supplier<Component> message) {
        final BlockPos blockPos = this.absolutePos(pos);
        final ServerLevel level = this.getLevel();
        final BlockState blockState = level.getBlockState(blockPos);
        final int signal = blockState.getSignal(level, blockPos, direction);
        if (!signalStrengthPredicate.test(signal)) {
            throw this.assertionException(pos, message.get());
        }
    }
    
    public void assertEntityPresent(final EntityType<?> type) {
        if (!this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)type, this.getBounds(), Entity::isAlive)) {
            throw this.assertionException("test.error.expected_entity_in_test", type.getDescription());
        }
    }
    
    public void assertEntityPresent(final EntityType<?> type, final int x, final int y, final int z) {
        this.assertEntityPresent(type, new BlockPos(x, y, z));
    }
    
    public void assertEntityPresent(final EntityType<?> type, final BlockPos pos) {
        final BlockPos blockPos = this.absolutePos(pos);
        if (!this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)type, new AABB(blockPos), Entity::isAlive)) {
            throw this.assertionException(pos, "test.error.expected_entity", type.getDescription());
        }
    }
    
    public void assertEntityPresent(final EntityType<?> type, final AABB box) {
        final AABB aabb = this.absoluteAABB(box);
        if (!this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)type, aabb, Entity::isAlive)) {
            throw this.assertionException(BlockPos.containing(box.getCenter()), "test.error.expected_entity", type.getDescription());
        }
    }
    
    public void assertEntityPresent(final EntityType<?> entityType, final AABB relativeAABB, final Component message) {
        final AABB aabb = this.absoluteAABB(relativeAABB);
        if (!this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)entityType, aabb, Entity::isAlive)) {
            throw this.assertionException(BlockPos.containing(relativeAABB.getCenter()), message);
        }
    }
    
    public void assertEntitiesPresent(final EntityType<?> entityType, final int count) {
        final List<? extends Entity> entities = this.getLevel().getEntities((EntityTypeTest<Entity, ? extends Entity>)entityType, this.getBounds(), Entity::isAlive);
        if (entities.size() != count) {
            throw this.assertionException("test.error.expected_entity_count", count, entityType.getDescription(), entities.size());
        }
    }
    
    public void assertEntitiesPresent(final EntityType<?> entityType, final BlockPos pos, final int count, final double radius) {
        final BlockPos blockPos = this.absolutePos(pos);
        final List<? extends Entity> entities = this.getEntities(entityType, pos, radius);
        if (entities.size() != count) {
            throw this.assertionException(pos, "test.error.expected_entity_count", count, entityType.getDescription(), entities.size());
        }
    }
    
    public void assertEntityPresent(final EntityType<?> type, final BlockPos pos, final double expansionAmount) {
        final List<? extends Entity> entities = this.getEntities(type, pos, expansionAmount);
        if (entities.isEmpty()) {
            final BlockPos blockPos = this.absolutePos(pos);
            throw this.assertionException(pos, "test.error.expected_entity", type.getDescription());
        }
    }
    
    public <T extends Entity> List<T> getEntities(final EntityType<T> entityType, final BlockPos pos, final double radius) {
        final BlockPos blockPos = this.absolutePos(pos);
        return this.getLevel().getEntities((EntityTypeTest<Entity, T>)entityType, new AABB(blockPos).inflate(radius), Entity::isAlive);
    }
    
    public <T extends Entity> List<T> getEntities(final EntityType<T> entityType) {
        return this.getLevel().getEntities((EntityTypeTest<Entity, T>)entityType, this.getBounds(), Entity::isAlive);
    }
    
    public void assertEntityInstancePresent(final Entity entity, final int x, final int y, final int z) {
        this.assertEntityInstancePresent(entity, new BlockPos(x, y, z));
    }
    
    public void assertEntityInstancePresent(final Entity entity, final BlockPos pos) {
        final BlockPos blockPos = this.absolutePos(pos);
        final List<? extends Entity> entities = this.getLevel().getEntities((EntityTypeTest<Entity, ? extends Entity>)entity.getType(), new AABB(blockPos), Entity::isAlive);
        entities.stream().filter(currentEntity -> currentEntity == entity).findFirst().orElseThrow(() -> this.assertionException(pos, "test.error.expected_entity", entity.getType().getDescription()));
    }
    
    public void assertItemEntityCountIs(final Item item, final BlockPos pos, final double expansionAmount, final int count) {
        final BlockPos blockPos = this.absolutePos(pos);
        final List<ItemEntity> entities = this.getLevel().getEntities((EntityTypeTest<Entity, ItemEntity>)EntityType.ITEM, new AABB(blockPos).inflate(expansionAmount), Entity::isAlive);
        int i = 0;
        for (final ItemEntity itemEntity : entities) {
            final ItemStack item2 = itemEntity.getItem();
            if (item2.is(item)) {
                i += item2.getCount();
            }
        }
        if (i != count) {
            throw this.assertionException(pos, "test.error.expected_items_count", count, item.getName(), i);
        }
    }
    
    public void assertItemEntityPresent(final Item item, final BlockPos pos, final double expansionAmount) {
        final BlockPos blockPos = this.absolutePos(pos);
        final Predicate<ItemEntity> predicate = itemEntity -> itemEntity.isAlive() && itemEntity.getItem().is(item);
        if (!this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)EntityType.ITEM, new AABB(blockPos).inflate(expansionAmount), (Predicate<? super Entity>)predicate)) {
            throw this.assertionException(pos, "test.error.expected_item", item.getName());
        }
    }
    
    public void assertItemEntityNotPresent(final Item item, final BlockPos pos, final double radius) {
        final BlockPos blockPos = this.absolutePos(pos);
        final Predicate<ItemEntity> predicate = itemEntity -> itemEntity.isAlive() && itemEntity.getItem().is(item);
        if (this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)EntityType.ITEM, new AABB(blockPos).inflate(radius), (Predicate<? super Entity>)predicate)) {
            throw this.assertionException(pos, "test.error.unexpected_item", item.getName());
        }
    }
    
    public void assertItemEntityPresent(final Item item) {
        final Predicate<ItemEntity> predicate = itemEntity -> itemEntity.isAlive() && itemEntity.getItem().is(item);
        if (!this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)EntityType.ITEM, this.getBounds(), (Predicate<? super Entity>)predicate)) {
            throw this.assertionException("test.error.expected_item", item.getName());
        }
    }
    
    public void assertItemEntityNotPresent(final Item item) {
        final Predicate<ItemEntity> predicate = itemEntity -> itemEntity.isAlive() && itemEntity.getItem().is(item);
        if (this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)EntityType.ITEM, this.getBounds(), (Predicate<? super Entity>)predicate)) {
            throw this.assertionException("test.error.unexpected_item", item.getName());
        }
    }
    
    public void assertEntityNotPresent(final EntityType<?> type) {
        final List<? extends Entity> entities = this.getLevel().getEntities((EntityTypeTest<Entity, ? extends Entity>)type, this.getBounds(), Entity::isAlive);
        if (!entities.isEmpty()) {
            throw this.assertionException(((Entity)entities.getFirst()).blockPosition(), "test.error.unexpected_entity", type.getDescription());
        }
    }
    
    public void assertEntityNotPresent(final EntityType<?> type, final int x, final int y, final int z) {
        this.assertEntityNotPresent(type, new BlockPos(x, y, z));
    }
    
    public void assertEntityNotPresent(final EntityType<?> type, final BlockPos pos) {
        final BlockPos blockPos = this.absolutePos(pos);
        if (this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)type, new AABB(blockPos), Entity::isAlive)) {
            throw this.assertionException(pos, "test.error.unexpected_entity", type.getDescription());
        }
    }
    
    public void assertEntityNotPresent(final EntityType<?> type, final AABB box) {
        final AABB aabb = this.absoluteAABB(box);
        final List<? extends Entity> entities = this.getLevel().getEntities((EntityTypeTest<Entity, ? extends Entity>)type, aabb, Entity::isAlive);
        if (!entities.isEmpty()) {
            throw this.assertionException(((Entity)entities.getFirst()).blockPosition(), "test.error.unexpected_entity", type.getDescription());
        }
    }
    
    public void assertEntityTouching(final EntityType<?> type, final double x, final double y, final double z) {
        final Vec3 vec3 = new Vec3(x, y, z);
        final Vec3 vec4 = this.absoluteVec(vec3);
        final Predicate<? super Entity> predicate = entity -> entity.getBoundingBox().intersects(vec31, vec31);
        if (!this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)type, this.getBounds(), predicate)) {
            throw this.assertionException("test.error.expected_entity_touching", type.getDescription(), vec4.x(), vec4.y(), vec4.z(), x, y, z);
        }
    }
    
    public void assertEntityNotTouching(final EntityType<?> type, final double x, final double y, final double z) {
        final Vec3 vec3 = new Vec3(x, y, z);
        final Vec3 vec4 = this.absoluteVec(vec3);
        final Predicate<? super Entity> predicate = entity -> !entity.getBoundingBox().intersects(vec31, vec31);
        if (!this.getLevel().hasEntities((EntityTypeTest<Entity, Entity>)type, this.getBounds(), predicate)) {
            throw this.assertionException("test.error.expected_entity_not_touching", type.getDescription(), vec4.x(), vec4.y(), vec4.z(), x, y, z);
        }
    }
    
    public <E extends Entity, T> void assertEntityData(final BlockPos pos, final EntityType<E> type, final Predicate<E> predicate) {
        final BlockPos blockPos = this.absolutePos(pos);
        final List<E> entities = this.getLevel().getEntities((EntityTypeTest<Entity, E>)type, new AABB(blockPos), Entity::isAlive);
        if (entities.isEmpty()) {
            throw this.assertionException(pos, "test.error.expected_entity", type.getDescription());
        }
        for (final E entity : entities) {
            if (!predicate.test(entity)) {
                throw this.assertionException(entity.blockPosition(), "test.error.expected_entity_data_predicate", entity.getName());
            }
        }
    }
    
    public <E extends Entity, T> void assertEntityData(final BlockPos pos, final EntityType<E> type, final Function<? super E, T> entityDataGetter, final T testEntityData) {
        this.assertEntityData(new AABB(pos), type, entityDataGetter, testEntityData);
    }
    
    public <E extends Entity, T> void assertEntityData(final AABB box, final EntityType<E> type, final Function<? super E, T> entityDataGetter, final T testEntityData) {
        final List<E> entities = this.getLevel().getEntities((EntityTypeTest<Entity, E>)type, this.absoluteAABB(box), Entity::isAlive);
        if (entities.isEmpty()) {
            throw this.assertionException(BlockPos.containing(box.getBottomCenter()), "test.error.expected_entity", type.getDescription());
        }
        for (final E entity : entities) {
            final T object = entityDataGetter.apply(entity);
            if (!Objects.equals(object, testEntityData)) {
                throw this.assertionException(BlockPos.containing(box.getBottomCenter()), "test.error.expected_entity_data", testEntityData, object);
            }
        }
    }
    
    public <E extends LivingEntity> void assertEntityIsHolding(final BlockPos pos, final EntityType<E> entityType, final Item item) {
        final BlockPos blockPos = this.absolutePos(pos);
        final List<E> entities = this.getLevel().getEntities((EntityTypeTest<Entity, E>)entityType, new AABB(blockPos), Entity::isAlive);
        if (entities.isEmpty()) {
            throw this.assertionException(pos, "test.error.expected_entity", entityType.getDescription());
        }
        for (final E livingEntity : entities) {
            if (livingEntity.isHolding(item)) {
                return;
            }
        }
        throw this.assertionException(pos, "test.error.expected_entity_holding", item.getName());
    }
    
    public <E extends Entity & InventoryCarrier> void assertEntityInventoryContains(final BlockPos pos, final EntityType<E> entityType, final Item item) {
        final BlockPos blockPos = this.absolutePos(pos);
        final List<E> entities = this.getLevel().getEntities((EntityTypeTest<Entity, E>)entityType, new AABB(blockPos), entity1 -> entity1.isAlive());
        if (entities.isEmpty()) {
            throw this.assertionException(pos, "test.error.expected_entity", entityType.getDescription());
        }
        for (final E entity : entities) {
            if (entity.getInventory().hasAnyMatching(stack -> stack.is(item))) {
                return;
            }
        }
        throw this.assertionException(pos, "test.error.expected_entity_having", item.getName());
    }
    
    public void assertContainerEmpty(final BlockPos pos) {
        final BaseContainerBlockEntity baseContainerBlockEntity = this.getBlockEntity(pos, BaseContainerBlockEntity.class);
        if (!baseContainerBlockEntity.isEmpty()) {
            throw this.assertionException(pos, "test.error.expected_empty_container", new Object[0]);
        }
    }
    
    public void assertContainerContainsSingle(final BlockPos pos, final Item item) {
        final BaseContainerBlockEntity baseContainerBlockEntity = this.getBlockEntity(pos, BaseContainerBlockEntity.class);
        if (baseContainerBlockEntity.countItem(item) != 1) {
            throw this.assertionException(pos, "test.error.expected_container_contents_single", item.getName());
        }
    }
    
    public void assertContainerContains(final BlockPos pos, final Item item) {
        final BaseContainerBlockEntity baseContainerBlockEntity = this.getBlockEntity(pos, BaseContainerBlockEntity.class);
        if (baseContainerBlockEntity.countItem(item) == 0) {
            throw this.assertionException(pos, "test.error.expected_container_contents", item.getName());
        }
    }
    
    public void assertSameBlockStates(final BoundingBox boundingBox, final BlockPos pos) {
        BlockPos.betweenClosedStream(boundingBox).forEach(blockPos -> {
            final BlockPos blockPos2 = pos.offset(blockPos.getX() - boundingBox.minX(), blockPos.getY() - boundingBox.minY(), blockPos.getZ() - boundingBox.minZ());
            this.assertSameBlockState(blockPos, blockPos2);
        });
    }
    
    public void assertSameBlockState(final BlockPos testPos, final BlockPos comparisonPos) {
        final BlockState blockState = this.getBlockState(testPos);
        final BlockState blockState2 = this.getBlockState(comparisonPos);
        if (blockState != blockState2) {
            throw this.assertionException(testPos, "test.error.state_not_equal", blockState2, blockState);
        }
    }
    
    public void assertAtTickTimeContainerContains(final long tickTime, final BlockPos pos, final Item item) {
        this.runAtTickTime(tickTime, () -> this.assertContainerContainsSingle(pos, item));
    }
    
    public void assertAtTickTimeContainerEmpty(final long tickTime, final BlockPos pos) {
        this.runAtTickTime(tickTime, () -> this.assertContainerEmpty(pos));
    }
    
    public <E extends Entity, T> void succeedWhenEntityData(final BlockPos pos, final EntityType<E> type, final Function<E, T> entityDataGetter, final T testEntityData) {
        this.succeedWhen(() -> this.assertEntityData(pos, (EntityType<Entity>)type, entityDataGetter, testEntityData));
    }
    
    public <E extends Entity> void assertEntityProperty(final E entity, final Predicate<E> predicate, final Component message) {
        if (!predicate.test(entity)) {
            throw this.assertionException(entity.blockPosition(), "test.error.entity_property", entity.getName(), message);
        }
    }
    
    public <E extends Entity, T> void assertEntityProperty(final E entity, final Function<E, T> valueGetter, final T expectedValue, final Component message) {
        final T object = valueGetter.apply(entity);
        if (!object.equals(expectedValue)) {
            throw this.assertionException(entity.blockPosition(), "test.error.entity_property_details", entity.getName(), message, object, expectedValue);
        }
    }
    
    public void assertLivingEntityHasMobEffect(final LivingEntity entity, final Holder<MobEffect> effect, final int amplifier) {
        final MobEffectInstance effect2 = entity.getEffect(effect);
        if (effect2 == null || effect2.getAmplifier() != amplifier) {
            throw this.assertionException("test.error.expected_entity_effect", entity.getName(), PotionContents.getPotionDescription(effect, amplifier));
        }
    }
    
    public void succeedWhenEntityPresent(final EntityType<?> type, final int x, final int y, final int z) {
        this.succeedWhenEntityPresent(type, new BlockPos(x, y, z));
    }
    
    public void succeedWhenEntityPresent(final EntityType<?> type, final BlockPos pos) {
        this.succeedWhen(() -> this.assertEntityPresent(type, pos));
    }
    
    public void succeedWhenEntityNotPresent(final EntityType<?> type, final int x, final int y, final int z) {
        this.succeedWhenEntityNotPresent(type, new BlockPos(x, y, z));
    }
    
    public void succeedWhenEntityNotPresent(final EntityType<?> type, final BlockPos pos) {
        this.succeedWhen(() -> this.assertEntityNotPresent(type, pos));
    }
    
    public void succeed() {
        this.testInfo.succeed();
    }
    
    private void ensureSingleFinalCheck() {
        if (this.finalCheckAdded) {
            throw new IllegalStateException("This test already has final clause");
        }
        this.finalCheckAdded = true;
    }
    
    public void succeedIf(final Runnable criterion) {
        this.ensureSingleFinalCheck();
        this.testInfo.createSequence().thenWaitUntil(0L, criterion).thenSucceed();
    }
    
    public void succeedWhen(final Runnable criterion) {
        this.ensureSingleFinalCheck();
        this.testInfo.createSequence().thenWaitUntil(criterion).thenSucceed();
    }
    
    public void succeedOnTickWhen(final int tick, final Runnable criterion) {
        this.ensureSingleFinalCheck();
        this.testInfo.createSequence().thenWaitUntil(tick, criterion).thenSucceed();
    }
    
    public void runAtTickTime(final long tickTime, final Runnable task) {
        this.testInfo.setRunAtTickTime(tickTime, task);
    }
    
    public void runAfterDelay(final long delay, final Runnable task) {
        this.runAtTickTime(this.testInfo.getTick() + delay, task);
    }
    
    public void randomTick(final BlockPos pos) {
        final BlockPos blockPos = this.absolutePos(pos);
        final ServerLevel level = this.getLevel();
        level.getBlockState(blockPos).randomTick(level, blockPos, level.random);
    }
    
    public void tickBlock(final BlockPos pos) {
        final BlockPos blockPos = this.absolutePos(pos);
        final ServerLevel level = this.getLevel();
        level.getBlockState(blockPos).tick(level, blockPos, level.random);
    }
    
    public void tickPrecipitation(final BlockPos pos) {
        final BlockPos blockPos = this.absolutePos(pos);
        final ServerLevel level = this.getLevel();
        level.tickPrecipitation(blockPos);
    }
    
    public void tickPrecipitation() {
        final AABB relativeBounds = this.getRelativeBounds();
        final int i = (int)Math.floor(relativeBounds.maxX);
        final int i2 = (int)Math.floor(relativeBounds.maxZ);
        final int i3 = (int)Math.floor(relativeBounds.maxY);
        for (int i4 = (int)Math.floor(relativeBounds.minX); i4 < i; ++i4) {
            for (int i5 = (int)Math.floor(relativeBounds.minZ); i5 < i2; ++i5) {
                this.tickPrecipitation(new BlockPos(i4, i3, i5));
            }
        }
    }
    
    public int getHeight(final Heightmap.Types heightmapType, final int x, final int z) {
        final BlockPos blockPos = this.absolutePos(new BlockPos(x, 0, z));
        return this.relativePos(this.getLevel().getHeightmapPos(heightmapType, blockPos)).getY();
    }
    
    public void fail(final Component message, final BlockPos pos) {
        throw this.assertionException(pos, message);
    }
    
    public void fail(final Component message, final Entity entity) {
        throw this.assertionException(entity.blockPosition(), message);
    }
    
    public void fail(final Component message) {
        throw this.assertionException(message);
    }
    
    public void fail(final String message) {
        throw this.assertionException(Component.literal(message));
    }
    
    public void failIf(final Runnable criterion) {
        this.testInfo.createSequence().thenWaitUntil(criterion).thenFail(() -> this.assertionException("test.error.fail", new Object[0]));
    }
    
    public void failIfEver(final Runnable criterion) {
        LongStream.range(this.testInfo.getTick(), this.testInfo.getTimeoutTicks()).forEach(l -> {
            final GameTestInfo testInfo = this.testInfo;
            Objects.requireNonNull(criterion);
            testInfo.setRunAtTickTime(l, criterion::run);
        });
    }
    
    public GameTestSequence startSequence() {
        return this.testInfo.createSequence();
    }
    
    public BlockPos absolutePos(final BlockPos pos) {
        final BlockPos testOrigin = this.testInfo.getTestOrigin();
        final BlockPos blockPos = testOrigin.offset(pos);
        return StructureTemplate.transform(blockPos, Mirror.NONE, this.testInfo.getRotation(), testOrigin);
    }
    
    public BlockPos relativePos(final BlockPos pos) {
        final BlockPos testOrigin = this.testInfo.getTestOrigin();
        final Rotation rotated = this.testInfo.getRotation().getRotated(Rotation.CLOCKWISE_180);
        final BlockPos blockPos = StructureTemplate.transform(pos, Mirror.NONE, rotated, testOrigin);
        return blockPos.subtract(testOrigin);
    }
    
    public AABB absoluteAABB(final AABB aabb) {
        final Vec3 vec3 = this.absoluteVec(aabb.getMinPosition());
        final Vec3 vec4 = this.absoluteVec(aabb.getMaxPosition());
        return new AABB(vec3, vec4);
    }
    
    public AABB relativeAABB(final AABB aabb) {
        final Vec3 vec3 = this.relativeVec(aabb.getMinPosition());
        final Vec3 vec4 = this.relativeVec(aabb.getMaxPosition());
        return new AABB(vec3, vec4);
    }
    
    public Vec3 absoluteVec(final Vec3 relativeVec3) {
        final Vec3 vec3 = Vec3.atLowerCornerOf(this.testInfo.getTestOrigin());
        return StructureTemplate.transform(vec3.add(relativeVec3), Mirror.NONE, this.testInfo.getRotation(), this.testInfo.getTestOrigin());
    }
    
    public Vec3 relativeVec(final Vec3 absoluteVec3) {
        final Vec3 vec3 = Vec3.atLowerCornerOf(this.testInfo.getTestOrigin());
        return StructureTemplate.transform(absoluteVec3.subtract(vec3), Mirror.NONE, this.testInfo.getRotation(), this.testInfo.getTestOrigin());
    }
    
    public Rotation getTestRotation() {
        return this.testInfo.getRotation();
    }
    
    public Direction getTestDirection() {
        return this.testInfo.getRotation().rotate(Direction.SOUTH);
    }
    
    public Direction getAbsoluteDirection(final Direction direction) {
        return this.getTestRotation().rotate(direction);
    }
    
    public void assertTrue(final boolean condition, final Component message) {
        if (!condition) {
            throw this.assertionException(message);
        }
    }
    
    public void assertTrue(final boolean condition, final String message) {
        this.assertTrue(condition, Component.literal(message));
    }
    
    public <N> void assertValueEqual(final N expected, final N actual, final String name) {
        this.assertValueEqual(expected, actual, Component.literal(name));
    }
    
    public <N> void assertValueEqual(final N expected, final N actual, final Component name) {
        if (!expected.equals(actual)) {
            throw this.assertionException("test.error.value_not_equal", name, expected, actual);
        }
    }
    
    public void assertFalse(final boolean condition, final Component message) {
        this.assertTrue(!condition, message);
    }
    
    public void assertFalse(final boolean condition, final String message) {
        this.assertFalse(condition, Component.literal(message));
    }
    
    public long getTick() {
        return this.testInfo.getTick();
    }
    
    public AABB getBounds() {
        return this.testInfo.getStructureBounds();
    }
    
    public AABB getRelativeBounds() {
        final AABB structureBounds = this.testInfo.getStructureBounds();
        final Rotation rotation = this.testInfo.getRotation();
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90: {
                return new AABB(0.0, 0.0, 0.0, structureBounds.getZsize(), structureBounds.getYsize(), structureBounds.getXsize());
            }
            default: {
                return new AABB(0.0, 0.0, 0.0, structureBounds.getXsize(), structureBounds.getYsize(), structureBounds.getZsize());
            }
        }
    }
    
    public void forEveryBlockInStructure(final Consumer<BlockPos> consumer) {
        final AABB aabb = this.getRelativeBounds().contract(1.0, 1.0, 1.0);
        BlockPos.betweenClosedStream(aabb).forEach(consumer);
    }
    
    public void onEachTick(final Runnable task) {
        LongStream.range(this.testInfo.getTick(), this.testInfo.getTimeoutTicks()).forEach(l -> {
            final GameTestInfo testInfo = this.testInfo;
            Objects.requireNonNull(task);
            testInfo.setRunAtTickTime(l, task::run);
        });
    }
    
    public void placeAt(final Player player, final ItemStack stack, final BlockPos pos, final Direction direction) {
        final BlockPos blockPos = this.absolutePos(pos.relative(direction));
        final BlockHitResult blockHitResult = new BlockHitResult(Vec3.atCenterOf(blockPos), direction, blockPos, false);
        final UseOnContext useOnContext = new UseOnContext(player, InteractionHand.MAIN_HAND, blockHitResult);
        stack.useOn(useOnContext);
    }
    
    public void setBiome(final ResourceKey<Biome> biome) {
        final AABB bounds = this.getBounds();
        final BlockPos blockPos = BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ);
        final BlockPos blockPos2 = BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ);
        final Either<Integer, CommandSyntaxException> either = FillBiomeCommand.fill(this.getLevel(), blockPos, blockPos2, this.getLevel().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BIOME).getOrThrow(biome));
        if (either.right().isPresent()) {
            throw this.assertionException("test.error.set_biome", new Object[0]);
        }
    }
}
