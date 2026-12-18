// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Position;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import com.google.common.collect.Lists;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.npc.villager.Villager;

public class HarvestFarmland extends Behavior<Villager>
{
    private static final int HARVEST_DURATION = 200;
    public static final float SPEED_MODIFIER = 0.5f;
    private BlockPos aboveFarmlandPos;
    private long nextOkStartTime;
    private int timeWorkedSoFar;
    private final List<BlockPos> validFarmlandAroundVillager;
    
    public HarvestFarmland() {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<PositionTracker>)MemoryModuleType.SECONDARY_JOB_SITE, MemoryStatus.VALUE_PRESENT));
        this.validFarmlandAroundVillager = (List<BlockPos>)Lists.newArrayList();
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Villager owner) {
        if (!level.getGameRules().get(GameRules.MOB_GRIEFING)) {
            return false;
        }
        if (!owner.getVillagerData().profession().is(VillagerProfession.FARMER)) {
            return false;
        }
        final BlockPos.MutableBlockPos mutableBlockPos = owner.blockPosition().mutable();
        this.validFarmlandAroundVillager.clear();
        for (int i = -1; i <= 1; ++i) {
            for (int i2 = -1; i2 <= 1; ++i2) {
                for (int i3 = -1; i3 <= 1; ++i3) {
                    mutableBlockPos.set(owner.getX() + i, owner.getY() + i2, owner.getZ() + i3);
                    if (this.validPos(mutableBlockPos, level)) {
                        this.validFarmlandAroundVillager.add(new BlockPos(mutableBlockPos));
                    }
                }
            }
        }
        this.aboveFarmlandPos = this.getValidFarmland(level);
        return this.aboveFarmlandPos != null;
    }
    
    private BlockPos getValidFarmland(final ServerLevel level) {
        return this.validFarmlandAroundVillager.isEmpty() ? null : this.validFarmlandAroundVillager.get(level.getRandom().nextInt(this.validFarmlandAroundVillager.size()));
    }
    
    private boolean validPos(final BlockPos pos, final ServerLevel level) {
        final BlockState blockState = level.getBlockState(pos);
        final Block block = blockState.getBlock();
        final Block block2 = level.getBlockState(pos.below()).getBlock();
        return (block instanceof CropBlock && ((CropBlock)block).isMaxAge(blockState)) || (blockState.isAir() && block2 instanceof FarmBlock);
    }
    
    @Override
    protected void start(final ServerLevel level, final Villager entity, final long gameTime) {
        if (gameTime > this.nextOkStartTime && this.aboveFarmlandPos != null) {
            entity.getBrain().setMemory((MemoryModuleType<BlockPosTracker>)MemoryModuleType.LOOK_TARGET, new BlockPosTracker(this.aboveFarmlandPos));
            entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new BlockPosTracker(this.aboveFarmlandPos), 0.5f, 1));
        }
    }
    
    @Override
    protected void stop(final ServerLevel level, final Villager entity, final long gameTime) {
        entity.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.timeWorkedSoFar = 0;
        this.nextOkStartTime = gameTime + 40L;
    }
    
    @Override
    protected void tick(final ServerLevel level, final Villager owner, final long gameTime) {
        if (this.aboveFarmlandPos == null || this.aboveFarmlandPos.closerToCenterThan(owner.position(), 1.0)) {
            if (this.aboveFarmlandPos != null && gameTime > this.nextOkStartTime) {
                final BlockState blockState = level.getBlockState(this.aboveFarmlandPos);
                final Block block = blockState.getBlock();
                final Block block2 = level.getBlockState(this.aboveFarmlandPos.below()).getBlock();
                if (block instanceof CropBlock && ((CropBlock)block).isMaxAge(blockState) && CraftEventFactory.callEntityChangeBlockEvent(owner, this.aboveFarmlandPos, blockState.getFluidState().createLegacyBlock())) {
                    level.destroyBlock(this.aboveFarmlandPos, true, owner);
                }
                if (blockState.isAir() && block2 instanceof FarmBlock && owner.hasFarmSeeds()) {
                    final SimpleContainer inventory = owner.getInventory();
                    int i = 0;
                    while (i < inventory.getContainerSize()) {
                        final ItemStack item = inventory.getItem(i);
                        boolean flag = false;
                        if (!item.isEmpty() && item.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)) {
                            final Item item2 = item.getItem();
                            if (item2 instanceof final BlockItem blockItem) {
                                final BlockState blockState2 = blockItem.getBlock().defaultBlockState();
                                if (CraftEventFactory.callEntityChangeBlockEvent(owner, this.aboveFarmlandPos, blockState2)) {
                                    level.setBlockAndUpdate(this.aboveFarmlandPos, blockState2);
                                    level.gameEvent(GameEvent.BLOCK_PLACE, this.aboveFarmlandPos, GameEvent.Context.of(owner, blockState2));
                                    flag = true;
                                }
                            }
                        }
                        if (flag) {
                            level.playSound(null, this.aboveFarmlandPos.getX(), this.aboveFarmlandPos.getY(), this.aboveFarmlandPos.getZ(), SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0f, 1.0f);
                            item.shrink(1);
                            if (item.isEmpty()) {
                                inventory.setItem(i, ItemStack.EMPTY);
                                break;
                            }
                            break;
                        }
                        else {
                            ++i;
                        }
                    }
                }
                if (block instanceof CropBlock && !((CropBlock)block).isMaxAge(blockState)) {
                    this.validFarmlandAroundVillager.remove(this.aboveFarmlandPos);
                    this.aboveFarmlandPos = this.getValidFarmland(level);
                    if (this.aboveFarmlandPos != null) {
                        this.nextOkStartTime = gameTime + 20L;
                        owner.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new BlockPosTracker(this.aboveFarmlandPos), 0.5f, 1));
                        owner.getBrain().setMemory((MemoryModuleType<BlockPosTracker>)MemoryModuleType.LOOK_TARGET, new BlockPosTracker(this.aboveFarmlandPos));
                    }
                }
            }
            ++this.timeWorkedSoFar;
        }
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Villager entity, final long gameTime) {
        return this.timeWorkedSoFar < 200;
    }
}
