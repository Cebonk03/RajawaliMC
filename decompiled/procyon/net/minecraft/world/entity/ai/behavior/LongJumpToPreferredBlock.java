// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import java.util.function.BiPredicate;
import net.minecraft.sounds.SoundEvent;
import java.util.function.Function;
import net.minecraft.util.valueproviders.UniformInt;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;

public class LongJumpToPreferredBlock<E extends Mob> extends LongJumpToRandomPos<E>
{
    private final TagKey<Block> preferredBlockTag;
    private final float preferredBlocksChance;
    private final List<PossibleJump> notPrefferedJumpCandidates;
    private boolean currentlyWantingPreferredOnes;
    
    public LongJumpToPreferredBlock(final UniformInt timeBetweenLongJumps, final int maxLongJumpHeight, final int maxLongJumpWidth, final float maxJumpVelocity, final Function<E, SoundEvent> getJumpSound, final TagKey<Block> preferredBlockTag, final float preferredBlocksChance, final BiPredicate<E, BlockPos> acceptableLandingSpot) {
        super(timeBetweenLongJumps, maxLongJumpHeight, maxLongJumpWidth, maxJumpVelocity, getJumpSound, acceptableLandingSpot);
        this.notPrefferedJumpCandidates = new ArrayList<PossibleJump>();
        this.preferredBlockTag = preferredBlockTag;
        this.preferredBlocksChance = preferredBlocksChance;
    }
    
    @Override
    protected void start(final ServerLevel level, final E entity, final long gameTime) {
        super.start(level, entity, gameTime);
        this.notPrefferedJumpCandidates.clear();
        this.currentlyWantingPreferredOnes = (entity.getRandom().nextFloat() < this.preferredBlocksChance);
    }
    
    @Override
    protected Optional<PossibleJump> getJumpCandidate(final ServerLevel level) {
        if (!this.currentlyWantingPreferredOnes) {
            return super.getJumpCandidate(level);
        }
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        while (!super.jumpCandidates.isEmpty()) {
            final Optional<PossibleJump> optional = super.getJumpCandidate(level);
            if (optional.isPresent()) {
                final PossibleJump possibleJump = optional.get();
                if (level.getBlockState(mutableBlockPos.setWithOffset(possibleJump.targetPos(), Direction.DOWN)).is(this.preferredBlockTag)) {
                    return optional;
                }
                this.notPrefferedJumpCandidates.add(possibleJump);
            }
        }
        return this.notPrefferedJumpCandidates.isEmpty() ? Optional.empty() : Optional.of(this.notPrefferedJumpCandidates.remove(0));
    }
}
