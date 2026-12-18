// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.Collections;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import java.util.Iterator;
import net.minecraft.util.Mth;
import net.minecraft.core.Vec3i;
import java.util.ArrayList;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerLevel;
import com.google.common.collect.Lists;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.core.BlockPos;
import java.util.function.BiPredicate;
import net.minecraft.sounds.SoundEvent;
import java.util.function.Function;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import net.minecraft.util.valueproviders.UniformInt;
import java.util.List;
import net.minecraft.world.entity.Mob;

public class LongJumpToRandomPos<E extends Mob> extends Behavior<E>
{
    protected static final int FIND_JUMP_TRIES = 20;
    private static final int PREPARE_JUMP_DURATION = 40;
    protected static final int MIN_PATHFIND_DISTANCE_TO_VALID_JUMP = 8;
    private static final int TIME_OUT_DURATION = 200;
    private static final List<Integer> ALLOWED_ANGLES;
    private final UniformInt timeBetweenLongJumps;
    protected final int maxLongJumpHeight;
    protected final int maxLongJumpWidth;
    protected final float maxJumpVelocityMultiplier;
    protected List<PossibleJump> jumpCandidates;
    protected Optional<Vec3> initialPosition;
    protected Vec3 chosenJump;
    protected int findJumpTries;
    protected long prepareJumpStart;
    private final Function<E, SoundEvent> getJumpSound;
    private final BiPredicate<E, BlockPos> acceptableLandingSpot;
    
    public LongJumpToRandomPos(final UniformInt timeBetweenLongJumps, final int maxLongJumpHeight, final int maxLongJumpWidth, final float maxJumpVelocity, final Function<E, SoundEvent> getJumpSound) {
        this(timeBetweenLongJumps, maxLongJumpHeight, maxLongJumpWidth, maxJumpVelocity, (Function<Mob, SoundEvent>)getJumpSound, LongJumpToRandomPos::defaultAcceptableLandingSpot);
    }
    
    public static <E extends Mob> boolean defaultAcceptableLandingSpot(final E mob, final BlockPos pos) {
        final Level level = mob.level();
        final BlockPos blockPos = pos.below();
        return level.getBlockState(blockPos).isSolidRender() && mob.getPathfindingMalus(WalkNodeEvaluator.getPathTypeStatic(mob, pos)) == 0.0f;
    }
    
    public LongJumpToRandomPos(final UniformInt timeBetweenLongJumps, final int maxLongJumpHeight, final int maxLongJumpWidth, final float maxJumpVelocityMultiplier, final Function<E, SoundEvent> getJumpSound, final BiPredicate<E, BlockPos> acceptableLandingSpot) {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<PositionTracker>)MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<PositionTracker>)MemoryModuleType.LONG_JUMP_MID_JUMP, MemoryStatus.VALUE_ABSENT), 200);
        this.jumpCandidates = (List<PossibleJump>)Lists.newArrayList();
        this.initialPosition = Optional.empty();
        this.timeBetweenLongJumps = timeBetweenLongJumps;
        this.maxLongJumpHeight = maxLongJumpHeight;
        this.maxLongJumpWidth = maxLongJumpWidth;
        this.maxJumpVelocityMultiplier = maxJumpVelocityMultiplier;
        this.getJumpSound = getJumpSound;
        this.acceptableLandingSpot = acceptableLandingSpot;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Mob owner) {
        final boolean flag = owner.onGround() && !owner.isInWater() && !owner.isInLava() && !level.getBlockState(owner.blockPosition()).is(Blocks.HONEY_BLOCK);
        if (!flag) {
            owner.getBrain().setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, this.timeBetweenLongJumps.sample(level.random) / 2);
        }
        return flag;
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Mob entity, final long gameTime) {
        final boolean flag = this.initialPosition.isPresent() && this.initialPosition.get().equals(entity.position()) && this.findJumpTries > 0 && !entity.isInWater() && (this.chosenJump != null || !this.jumpCandidates.isEmpty());
        if (!flag && entity.getBrain().getMemory(MemoryModuleType.LONG_JUMP_MID_JUMP).isEmpty()) {
            entity.getBrain().setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, this.timeBetweenLongJumps.sample(level.random) / 2);
            entity.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        }
        return flag;
    }
    
    @Override
    protected void start(final ServerLevel level, final E entity, final long gameTime) {
        this.chosenJump = null;
        this.findJumpTries = 20;
        this.initialPosition = Optional.of(entity.position());
        final BlockPos blockPos = entity.blockPosition();
        final int x = blockPos.getX();
        final int y = blockPos.getY();
        final int z = blockPos.getZ();
        this.jumpCandidates = new ArrayList<PossibleJump>();
        final Iterable<BlockPos> positions = BlockPos.betweenClosed(x - this.maxLongJumpWidth, y - this.maxLongJumpHeight, z - this.maxLongJumpWidth, x + this.maxLongJumpWidth, y + this.maxLongJumpHeight, z + this.maxLongJumpWidth);
        for (final BlockPos pos : positions) {
            if (!pos.equals(blockPos)) {
                this.jumpCandidates.add(new PossibleJump(pos.immutable(), Mth.ceil(blockPos.distSqr(pos))));
            }
        }
    }
    
    @Override
    protected void tick(final ServerLevel level, final E owner, final long gameTime) {
        if (this.chosenJump != null) {
            if (gameTime - this.prepareJumpStart >= 40L) {
                owner.setYRot(owner.yBodyRot);
                owner.setDiscardFriction(true);
                final double len = this.chosenJump.length();
                final double d = len + owner.getJumpBoostPower();
                owner.setDeltaMovement(this.chosenJump.scale(d / len));
                owner.getBrain().setMemory(MemoryModuleType.LONG_JUMP_MID_JUMP, true);
                level.playSound(null, owner, this.getJumpSound.apply(owner), SoundSource.NEUTRAL, 1.0f, 1.0f);
            }
        }
        else {
            --this.findJumpTries;
            this.pickCandidate(level, owner, gameTime);
        }
    }
    
    protected void pickCandidate(final ServerLevel level, final E entity, final long prepareJumpStart) {
        while (!this.jumpCandidates.isEmpty()) {
            final Optional<PossibleJump> jumpCandidate = this.getJumpCandidate(level);
            if (!jumpCandidate.isEmpty()) {
                final PossibleJump possibleJump = jumpCandidate.get();
                final BlockPos blockPos = possibleJump.targetPos();
                if (!this.isAcceptableLandingPosition(level, entity, blockPos)) {
                    continue;
                }
                final Vec3 vec3 = Vec3.atCenterOf(blockPos);
                final Vec3 vec4 = this.calculateOptimalJumpVector(entity, vec3);
                if (vec4 == null) {
                    continue;
                }
                entity.getBrain().setMemory((MemoryModuleType<BlockPosTracker>)MemoryModuleType.LOOK_TARGET, new BlockPosTracker(blockPos));
                final PathNavigation navigation = entity.getNavigation();
                final Path path = navigation.createPath(blockPos, 0, 8);
                if (path == null || !path.canReach()) {
                    this.chosenJump = vec4;
                    this.prepareJumpStart = prepareJumpStart;
                    return;
                }
                continue;
            }
        }
    }
    
    protected Optional<PossibleJump> getJumpCandidate(final ServerLevel level) {
        final Optional<PossibleJump> randomItem2;
        final Optional<PossibleJump> randomItem = randomItem2 = WeightedRandom.getRandomItem(level.random, this.jumpCandidates, PossibleJump::weight);
        final List<PossibleJump> jumpCandidates = this.jumpCandidates;
        Objects.requireNonNull(jumpCandidates);
        randomItem2.ifPresent(jumpCandidates::remove);
        return randomItem;
    }
    
    private boolean isAcceptableLandingPosition(final ServerLevel level, final E entity, final BlockPos pos) {
        final BlockPos blockPos = entity.blockPosition();
        final int x = blockPos.getX();
        final int z = blockPos.getZ();
        return (x != pos.getX() || z != pos.getZ()) && this.acceptableLandingSpot.test(entity, pos);
    }
    
    protected Vec3 calculateOptimalJumpVector(final Mob mob, final Vec3 target) {
        final List<Integer> list = (List<Integer>)Lists.newArrayList((Iterable<?>)LongJumpToRandomPos.ALLOWED_ANGLES);
        Collections.shuffle(list);
        final float f = (float)(mob.getAttributeValue(Attributes.JUMP_STRENGTH) * this.maxJumpVelocityMultiplier);
        for (final int i : list) {
            final Optional<Vec3> optional = LongJumpUtil.calculateJumpVectorForAngle(mob, target, f, i, true);
            if (optional.isPresent()) {
                return optional.get();
            }
        }
        return null;
    }
    
    static {
        ALLOWED_ANGLES = Lists.newArrayList(65, 70, 75, 80);
    }
    
    record PossibleJump(BlockPos targetPos, int weight) {}
}
