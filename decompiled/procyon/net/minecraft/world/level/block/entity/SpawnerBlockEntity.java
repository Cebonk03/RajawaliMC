// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Spawner;

public class SpawnerBlockEntity extends BlockEntity implements Spawner
{
    private final BaseSpawner spawner;
    
    public SpawnerBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.MOB_SPAWNER, pos, blockState);
        this.spawner = new BaseSpawner() {
            @Override
            public void broadcastEvent(final Level level, final BlockPos pos, final int eventId) {
                level.blockEvent(pos, Blocks.SPAWNER, eventId, 0);
            }
            
            @Override
            public void setNextSpawnData(final Level level, final BlockPos pos, final SpawnData nextSpawnData) {
                super.setNextSpawnData(level, pos, nextSpawnData);
                if (level != null) {
                    final BlockState blockState = level.getBlockState(pos);
                    level.sendBlockUpdated(pos, blockState, blockState, 260);
                }
            }
        };
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.spawner.load(super.level, super.worldPosition, input);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        this.spawner.save(output);
    }
    
    public static void clientTick(final Level level, final BlockPos pos, final BlockState state, final SpawnerBlockEntity blockEntity) {
        blockEntity.spawner.clientTick(level, pos);
    }
    
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final SpawnerBlockEntity blockEntity) {
        blockEntity.spawner.serverTick((ServerLevel)level, pos);
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        final CompoundTag compoundTag = this.saveCustomOnly(registries);
        compoundTag.remove("SpawnPotentials");
        return compoundTag;
    }
    
    @Override
    public boolean triggerEvent(final int id, final int type) {
        return this.spawner.onEventTriggered(super.level, id) || super.triggerEvent(id, type);
    }
    
    @Override
    public void setEntityId(final EntityType<?> type, final RandomSource random) {
        this.spawner.setEntityId(type, super.level, random, super.worldPosition);
        this.setChanged();
    }
    
    public BaseSpawner getSpawner() {
        return this.spawner;
    }
}
