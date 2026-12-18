/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.damagesource;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public record FallLocation(String id) {
    public static final FallLocation GENERIC = new FallLocation("generic");
    public static final FallLocation LADDER = new FallLocation("ladder");
    public static final FallLocation VINES = new FallLocation("vines");
    public static final FallLocation WEEPING_VINES = new FallLocation("weeping_vines");
    public static final FallLocation TWISTING_VINES = new FallLocation("twisting_vines");
    public static final FallLocation SCAFFOLDING = new FallLocation("scaffolding");
    public static final FallLocation OTHER_CLIMBABLE = new FallLocation("other_climbable");
    public static final FallLocation WATER = new FallLocation("water");
    private static transient /* synthetic */ String xQuFveNpWB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static FallLocation blockToFallLocation(BlockState state) {
        if (state.is(Blocks.LADDER) || state.is(BlockTags.TRAPDOORS)) {
            return LADDER;
        }
        if (state.is(Blocks.VINE)) {
            return VINES;
        }
        if (state.is(Blocks.WEEPING_VINES) || state.is(Blocks.WEEPING_VINES_PLANT)) {
            return WEEPING_VINES;
        }
        if (state.is(Blocks.TWISTING_VINES) || state.is(Blocks.TWISTING_VINES_PLANT)) {
            return TWISTING_VINES;
        }
        return state.is(Blocks.SCAFFOLDING) ? SCAFFOLDING : OTHER_CLIMBABLE;
    }

    public static @Nullable FallLocation getCurrentFallLocation(LivingEntity entity) {
        Optional<BlockPos> lastClimbablePos = entity.getLastClimbablePos();
        if (lastClimbablePos.isPresent()) {
            BlockState blockState = entity.level().getBlockState(lastClimbablePos.get());
            return FallLocation.blockToFallLocation(blockState);
        }
        return entity.isInWater() ? WATER : null;
    }

    public String languageKey() {
        return "death.fell.accident." + this.id;
    }
}

