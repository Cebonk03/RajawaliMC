// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.block.Block;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.TestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.TestBlockMode;
import org.slf4j.Logger;

public class TestBlockEntity extends BlockEntity
{
    private static final Logger LOGGER;
    private static final String DEFAULT_MESSAGE = "";
    private static final boolean DEFAULT_POWERED = false;
    private TestBlockMode mode;
    private String message;
    private boolean powered;
    private boolean triggered;
    
    public TestBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.TEST_BLOCK, pos, blockState);
        this.message = "";
        this.powered = false;
        this.mode = blockState.getValue(TestBlock.MODE);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        output.store("mode", TestBlockMode.CODEC, this.mode);
        output.putString("message", this.message);
        output.putBoolean("powered", this.powered);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.mode = input.read("mode", TestBlockMode.CODEC).orElse(TestBlockMode.FAIL);
        this.message = input.getStringOr("message", "");
        this.powered = input.getBooleanOr("powered", false);
    }
    
    private void updateBlockState() {
        if (super.level != null) {
            final BlockPos blockPos = this.getBlockPos();
            final BlockState blockState = super.level.getBlockState(blockPos);
            if (blockState.is(Blocks.TEST_BLOCK)) {
                super.level.setBlock(blockPos, ((StateHolder<O, BlockState>)blockState).setValue(TestBlock.MODE, this.mode), 2);
            }
        }
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    
    public boolean isPowered() {
        return this.powered;
    }
    
    public void setPowered(final boolean powered) {
        this.powered = powered;
    }
    
    public TestBlockMode getMode() {
        return this.mode;
    }
    
    public void setMode(final TestBlockMode mode) {
        this.mode = mode;
        this.updateBlockState();
    }
    
    private Block getBlockType() {
        return this.getBlockState().getBlock();
    }
    
    public void reset() {
        this.triggered = false;
        if (this.mode == TestBlockMode.START && super.level != null) {
            this.setPowered(false);
            super.level.updateNeighborsAt(this.getBlockPos(), this.getBlockType());
        }
    }
    
    public void trigger() {
        if (this.mode == TestBlockMode.START && super.level != null) {
            this.setPowered(true);
            final BlockPos blockPos = this.getBlockPos();
            super.level.updateNeighborsAt(blockPos, this.getBlockType());
            super.level.getBlockTicks().willTickThisTick(blockPos, this.getBlockType());
            this.log();
        }
        else {
            if (this.mode == TestBlockMode.LOG) {
                this.log();
            }
            this.triggered = true;
        }
    }
    
    public void log() {
        if (!this.message.isBlank()) {
            TestBlockEntity.LOGGER.info("Test {} (at {}): {}", this.mode.getSerializedName(), this.getBlockPos(), this.message);
        }
    }
    
    public boolean hasTriggered() {
        return this.triggered;
    }
    
    public String getMessage() {
        return this.message;
    }
    
    public void setMessage(final String message) {
        this.message = message;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
