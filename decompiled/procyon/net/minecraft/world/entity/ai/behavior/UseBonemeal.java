// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.core.Position;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import net.minecraft.world.entity.npc.villager.Villager;

public class UseBonemeal extends Behavior<Villager>
{
    private static final int BONEMEALING_DURATION = 80;
    private long nextWorkCycleTime;
    private long lastBonemealingSession;
    private int timeWorkedSoFar;
    private Optional<BlockPos> cropPos;
    
    public UseBonemeal() {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.cropPos = Optional.empty();
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Villager owner) {
        if (owner.tickCount % 10 != 0 || (this.lastBonemealingSession != 0L && this.lastBonemealingSession + 160L > owner.tickCount)) {
            return false;
        }
        if (owner.getInventory().countItem(Items.BONE_MEAL) <= 0) {
            return false;
        }
        this.cropPos = this.pickNextTarget(level, owner);
        return this.cropPos.isPresent();
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Villager entity, final long gameTime) {
        return this.timeWorkedSoFar < 80 && this.cropPos.isPresent();
    }
    
    private Optional<BlockPos> pickNextTarget(final ServerLevel level, final Villager villager) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Optional<BlockPos> optional = Optional.empty();
        int i = 0;
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                for (int i4 = -1; i4 <= 1; ++i4) {
                    mutableBlockPos.setWithOffset(villager.blockPosition(), i2, i3, i4);
                    if (this.validPos(mutableBlockPos, level) && level.random.nextInt(++i) == 0) {
                        optional = Optional.of(mutableBlockPos.immutable());
                    }
                }
            }
        }
        return optional;
    }
    
    private boolean validPos(final BlockPos pos, final ServerLevel level) {
        final BlockState blockState = level.getBlockState(pos);
        final Block block = blockState.getBlock();
        return block instanceof CropBlock && !((CropBlock)block).isMaxAge(blockState);
    }
    
    @Override
    protected void start(final ServerLevel level, final Villager entity, final long gameTime) {
        this.setCurrentCropAsTarget(entity);
        entity.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BONE_MEAL));
        this.nextWorkCycleTime = gameTime;
        this.timeWorkedSoFar = 0;
    }
    
    private void setCurrentCropAsTarget(final Villager villager) {
        this.cropPos.ifPresent(pos -> {
            final BlockPosTracker blockPosTracker = new BlockPosTracker(pos);
            villager.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, blockPosTracker);
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(blockPosTracker, 0.5f, 1));
        });
    }
    
    @Override
    protected void stop(final ServerLevel level, final Villager entity, final long gameTime) {
        entity.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.lastBonemealingSession = entity.tickCount;
    }
    
    @Override
    protected void tick(final ServerLevel level, final Villager owner, final long gameTime) {
        final BlockPos blockPos = this.cropPos.get();
        if (gameTime >= this.nextWorkCycleTime && blockPos.closerToCenterThan(owner.position(), 1.0)) {
            ItemStack itemStack = ItemStack.EMPTY;
            final SimpleContainer inventory = owner.getInventory();
            for (int containerSize = inventory.getContainerSize(), i = 0; i < containerSize; ++i) {
                final ItemStack item = inventory.getItem(i);
                if (item.is(Items.BONE_MEAL)) {
                    itemStack = item;
                    break;
                }
            }
            if (!itemStack.isEmpty() && BoneMealItem.growCrop(itemStack, level, blockPos)) {
                level.levelEvent(1505, blockPos, 15);
                this.cropPos = this.pickNextTarget(level, owner);
                this.setCurrentCropAsTarget(owner);
                this.nextWorkCycleTime = gameTime + 40L;
            }
            ++this.timeWorkedSoFar;
        }
    }
}
