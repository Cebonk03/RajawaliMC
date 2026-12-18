// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.List;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.Objects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.Block;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

public class BrushableBlockEntity extends BlockEntity
{
    private static final Logger LOGGER;
    private static final String LOOT_TABLE_TAG = "LootTable";
    private static final String LOOT_TABLE_SEED_TAG = "LootTableSeed";
    private static final String HIT_DIRECTION_TAG = "hit_direction";
    private static final String ITEM_TAG = "item";
    private static final int BRUSH_COOLDOWN_TICKS = 10;
    private static final int BRUSH_RESET_TICKS = 40;
    private static final int REQUIRED_BRUSHES_TO_BREAK = 10;
    private int brushCount;
    private long brushCountResetsAtTick;
    private long coolDownEndsAtTick;
    public ItemStack item;
    private Direction hitDirection;
    public ResourceKey<LootTable> lootTable;
    public long lootTableSeed;
    
    public BrushableBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.BRUSHABLE_BLOCK, pos, blockState);
        this.item = ItemStack.EMPTY;
    }
    
    public boolean brush(final long startTick, final ServerLevel level, final LivingEntity brusher, final Direction hitDirection, final ItemStack stack) {
        if (this.hitDirection == null) {
            this.hitDirection = hitDirection;
        }
        this.brushCountResetsAtTick = startTick + 40L;
        if (startTick < this.coolDownEndsAtTick) {
            return false;
        }
        this.coolDownEndsAtTick = startTick + 10L;
        final int currentCompletionStage = this.getCompletionState();
        final boolean enoughBrushesToBreak = ++this.brushCount >= 10;
        final int nextCompletionStage = this.getCompletionState();
        final boolean differentCompletionStages = currentCompletionStage != nextCompletionStage;
        final BlockState nextBrokenBlockState = ((StateHolder<O, BlockState>)this.getBlockState()).setValue((Property<Comparable>)BlockStateProperties.DUSTED, nextCompletionStage);
        if ((enoughBrushesToBreak || differentCompletionStages) && !CraftEventFactory.callEntityChangeBlockEvent(brusher, super.worldPosition, enoughBrushesToBreak ? this.computeTurnsTo().defaultBlockState() : nextBrokenBlockState)) {
            --this.brushCount;
            return false;
        }
        this.unpackLootTable(level, brusher, stack);
        final int completionState = currentCompletionStage;
        if (enoughBrushesToBreak) {
            this.brushingCompleted(level, brusher, stack);
            return true;
        }
        level.scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), 2);
        final int completionState2 = this.getCompletionState();
        if (completionState != completionState2) {
            final BlockState blockState = this.getBlockState();
            final BlockState blockState2 = nextBrokenBlockState;
            level.setBlock(this.getBlockPos(), blockState2, 3);
        }
        return false;
    }
    
    private void unpackLootTable(final ServerLevel level, final LivingEntity brusher, final ItemStack stack) {
        if (this.lootTable != null) {
            final LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(this.lootTable);
            if (brusher instanceof final ServerPlayer serverPlayer) {
                CriteriaTriggers.GENERATE_LOOT.trigger(serverPlayer, this.lootTable);
            }
            final LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(super.worldPosition)).withLuck(brusher.getLuck()).withParameter(LootContextParams.THIS_ENTITY, brusher).withParameter(LootContextParams.TOOL, stack).create(LootContextParamSets.ARCHAEOLOGY);
            final ObjectArrayList<ItemStack> randomItems = lootTable.getRandomItems(lootParams, this.lootTableSeed);
            this.item = switch (randomItems.size()) {
                case 0 -> ItemStack.EMPTY;
                case 1 -> randomItems.getFirst();
                default -> {
                    BrushableBlockEntity.LOGGER.warn("Expected max 1 loot from loot table {}, but got {}", this.lootTable.identifier(), randomItems.size());
                    yield randomItems.getFirst();
                }
            };
            this.lootTable = null;
            this.setChanged();
        }
    }
    
    private void brushingCompleted(final ServerLevel level, final LivingEntity brusher, final ItemStack stack) {
        this.dropContent(level, brusher, stack);
        final BlockState blockState = this.getBlockState();
        level.levelEvent(3008, this.getBlockPos(), Block.getId(blockState));
        this.brushingCompleteUpdateBlock(this.computeTurnsTo());
    }
    
    private Block computeTurnsTo() {
        final Block block = this.getBlockState().getBlock();
        Block turnsInto;
        if (block instanceof final BrushableBlock brushableBlock) {
            turnsInto = brushableBlock.getTurnsInto();
        }
        else {
            turnsInto = Blocks.AIR;
        }
        return turnsInto;
    }
    
    public void brushingCompleteUpdateBlock(final Block turnsInto) {
        super.level.setBlock(super.worldPosition, turnsInto.defaultBlockState(), 3);
    }
    
    private void dropContent(final ServerLevel level, final LivingEntity brusher, final ItemStack stack) {
        this.unpackLootTable(level, brusher, stack);
        if (!this.item.isEmpty()) {
            final double d = EntityType.ITEM.getWidth();
            final double d2 = 1.0 - d;
            final double d3 = d / 2.0;
            final Direction direction = Objects.requireNonNullElse(this.hitDirection, Direction.UP);
            final BlockPos blockPos = super.worldPosition.relative(direction, 1);
            final double d4 = blockPos.getX() + 0.5 * d2 + d3;
            final double d5 = blockPos.getY() + 0.5 + EntityType.ITEM.getHeight() / 2.0f;
            final double d6 = blockPos.getZ() + 0.5 * d2 + d3;
            final ItemEntity itemEntity = new ItemEntity(level, d4, d5, d6, this.item.split(level.random.nextInt(21) + 10));
            itemEntity.setDeltaMovement(Vec3.ZERO);
            if (brusher instanceof final ServerPlayer serverPlayer) {
                final org.bukkit.block.Block bblock = CraftBlock.at(super.level, super.worldPosition);
                CraftEventFactory.handleBlockDropItemEvent(bblock, bblock.getState(), serverPlayer, List.of(itemEntity));
            }
            this.item = ItemStack.EMPTY;
        }
    }
    
    public void checkReset(final ServerLevel level) {
        if (this.brushCount != 0 && level.getGameTime() >= this.brushCountResetsAtTick) {
            final int completionState = this.getCompletionState();
            this.brushCount = Math.max(0, this.brushCount - 2);
            final int completionState2 = this.getCompletionState();
            if (completionState != completionState2) {
                level.setBlock(this.getBlockPos(), ((StateHolder<O, BlockState>)this.getBlockState()).setValue((Property<Comparable>)BlockStateProperties.DUSTED, completionState2), 3);
            }
            final int i = 4;
            this.brushCountResetsAtTick = level.getGameTime() + 4L;
        }
        if (this.brushCount == 0) {
            this.hitDirection = null;
            this.brushCountResetsAtTick = 0L;
            this.coolDownEndsAtTick = 0L;
        }
        else {
            level.scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), 2);
        }
    }
    
    private boolean tryLoadLootTable(final ValueInput input) {
        this.lootTable = input.read("LootTable", LootTable.KEY_CODEC).orElse(null);
        this.lootTableSeed = input.getLongOr("LootTableSeed", 0L);
        return this.lootTable != null;
    }
    
    private boolean trySaveLootTable(final ValueOutput output) {
        if (this.lootTable == null) {
            return false;
        }
        output.store("LootTable", LootTable.KEY_CODEC, this.lootTable);
        if (this.lootTableSeed != 0L) {
            output.putLong("LootTableSeed", this.lootTableSeed);
        }
        return true;
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        final CompoundTag compoundTag = super.getUpdateTag(registries);
        compoundTag.storeNullable("hit_direction", Direction.LEGACY_ID_CODEC, this.hitDirection);
        if (!this.item.isEmpty()) {
            final RegistryOps<Tag> registryOps = registries.createSerializationContext((DynamicOps<Tag>)NbtOps.INSTANCE);
            compoundTag.store("item", ItemStack.CODEC, registryOps, this.item);
        }
        return compoundTag;
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        if (!this.tryLoadLootTable(input)) {
            this.item = input.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        }
        else {
            this.item = ItemStack.EMPTY;
        }
        this.hitDirection = input.read("hit_direction", Direction.LEGACY_ID_CODEC).orElse(null);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!this.trySaveLootTable(output) && !this.item.isEmpty()) {
            output.store("item", ItemStack.CODEC, this.item);
        }
    }
    
    public void setLootTable(final ResourceKey<LootTable> lootTable, final long seed) {
        this.lootTable = lootTable;
        this.lootTableSeed = seed;
    }
    
    private int getCompletionState() {
        if (this.brushCount == 0) {
            return 0;
        }
        if (this.brushCount < 3) {
            return 1;
        }
        return (this.brushCount < 6) ? 2 : 3;
    }
    
    public Direction getHitDirection() {
        return this.hitDirection;
    }
    
    public ItemStack getItem() {
        return this.item;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
