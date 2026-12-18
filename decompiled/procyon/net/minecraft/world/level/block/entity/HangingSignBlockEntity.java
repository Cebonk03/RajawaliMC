// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public class HangingSignBlockEntity extends SignBlockEntity
{
    private static final int MAX_TEXT_LINE_WIDTH = 60;
    private static final int TEXT_LINE_HEIGHT = 9;
    
    public HangingSignBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.HANGING_SIGN, pos, blockState);
    }
    
    @Override
    public int getTextLineHeight() {
        return 9;
    }
    
    @Override
    public int getMaxTextLineWidth() {
        return 60;
    }
    
    @Override
    public SoundEvent getSignInteractionFailedSoundEvent() {
        return SoundEvents.WAXED_HANGING_SIGN_INTERACT_FAIL;
    }
}
