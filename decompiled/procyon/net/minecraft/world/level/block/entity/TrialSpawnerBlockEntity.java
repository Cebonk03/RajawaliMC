// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.entity.trialspawner.PlayerDetector;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.Spawner;

public class TrialSpawnerBlockEntity extends BlockEntity implements Spawner, TrialSpawner.StateAccessor
{
    public final TrialSpawner trialSpawner;
    
    public TrialSpawnerBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.TRIAL_SPAWNER, pos, blockState);
        this.trialSpawner = this.createDefaultSpawner();
    }
    
    private TrialSpawner createDefaultSpawner() {
        final PlayerDetector playerDetector = SharedConstants.DEBUG_TRIAL_SPAWNER_DETECTS_SHEEP_AS_PLAYERS ? PlayerDetector.SHEEP : PlayerDetector.NO_CREATIVE_PLAYERS;
        final PlayerDetector.EntitySelector entitySelector = PlayerDetector.EntitySelector.SELECT_FROM_LEVEL;
        return new TrialSpawner(TrialSpawner.FullConfig.DEFAULT, this, playerDetector, entitySelector);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.trialSpawner.load(input);
        if (super.level != null) {
            this.markUpdated();
        }
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        this.trialSpawner.store(output);
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.trialSpawner.getStateData().getUpdateTag(this.getBlockState().getValue(TrialSpawnerBlock.STATE));
    }
    
    @Override
    public void setEntityId(final EntityType<?> entityType, final RandomSource random) {
        if (super.level == null) {
            Util.logAndPauseIfInIde("Expected non-null level");
        }
        else {
            this.trialSpawner.overrideEntityToSpawn(entityType, super.level);
            this.setChanged();
        }
    }
    
    public TrialSpawner getTrialSpawner() {
        return this.trialSpawner;
    }
    
    @Override
    public TrialSpawnerState getState() {
        return this.getBlockState().hasProperty(BlockStateProperties.TRIAL_SPAWNER_STATE) ? this.getBlockState().getValue(BlockStateProperties.TRIAL_SPAWNER_STATE) : TrialSpawnerState.INACTIVE;
    }
    
    @Override
    public void setState(final Level level, final TrialSpawnerState state) {
        this.setChanged();
        level.setBlockAndUpdate(super.worldPosition, ((StateHolder<O, BlockState>)this.getBlockState()).setValue(BlockStateProperties.TRIAL_SPAWNER_STATE, state));
    }
    
    @Override
    public void markUpdated() {
        this.setChanged();
        if (super.level != null) {
            super.level.sendBlockUpdated(super.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }
}
