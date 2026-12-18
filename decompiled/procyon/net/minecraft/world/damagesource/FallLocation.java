// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.damagesource;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

record FallLocation(String id) {
    public static final FallLocation GENERIC;
    public static final FallLocation LADDER;
    public static final FallLocation VINES;
    public static final FallLocation WEEPING_VINES;
    public static final FallLocation TWISTING_VINES;
    public static final FallLocation SCAFFOLDING;
    public static final FallLocation OTHER_CLIMBABLE;
    public static final FallLocation WATER;
    
    public static FallLocation blockToFallLocation(final BlockState state) {
        if (state.is(Blocks.LADDER) || state.is(BlockTags.TRAPDOORS)) {
            return FallLocation.LADDER;
        }
        if (state.is(Blocks.VINE)) {
            return FallLocation.VINES;
        }
        if (state.is(Blocks.WEEPING_VINES) || state.is(Blocks.WEEPING_VINES_PLANT)) {
            return FallLocation.WEEPING_VINES;
        }
        if (state.is(Blocks.TWISTING_VINES) || state.is(Blocks.TWISTING_VINES_PLANT)) {
            return FallLocation.TWISTING_VINES;
        }
        return state.is(Blocks.SCAFFOLDING) ? FallLocation.SCAFFOLDING : FallLocation.OTHER_CLIMBABLE;
    }
    
    public static FallLocation getCurrentFallLocation(final LivingEntity entity) {
        final Optional<BlockPos> lastClimbablePos = entity.getLastClimbablePos();
        if (lastClimbablePos.isPresent()) {
            final BlockState blockState = entity.level().getBlockState(lastClimbablePos.get());
            return blockToFallLocation(blockState);
        }
        return entity.isInWater() ? FallLocation.WATER : null;
    }
    
    public String languageKey() {
        return "death.fell.accident." + this.id;
    }
    
    static {
        GENERIC = new FallLocation("generic");
        LADDER = new FallLocation("ladder");
        VINES = new FallLocation("vines");
        WEEPING_VINES = new FallLocation("weeping_vines");
        TWISTING_VINES = new FallLocation("twisting_vines");
        SCAFFOLDING = new FallLocation("scaffolding");
        OTHER_CLIMBABLE = new FallLocation("other_climbable");
        WATER = new FallLocation("water");
    }
}
