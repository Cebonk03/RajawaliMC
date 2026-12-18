// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public class ComparatorBlockEntity extends BlockEntity
{
    private static final int DEFAULT_OUTPUT = 0;
    private int output;
    
    public ComparatorBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.COMPARATOR, pos, blockState);
        this.output = 0;
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("OutputSignal", this.output);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.output = input.getIntOr("OutputSignal", 0);
    }
    
    public int getOutputSignal() {
        return this.output;
    }
    
    public void setOutputSignal(final int output) {
        this.output = output;
    }
}
