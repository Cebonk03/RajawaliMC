// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import java.util.Iterator;
import java.util.Set;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import com.google.common.collect.Sets;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import java.util.function.ToIntFunction;

class WeavingMobEffect extends MobEffect
{
    private final ToIntFunction<RandomSource> maxCobwebs;
    
    protected WeavingMobEffect(final MobEffectCategory category, final int color, final ToIntFunction<RandomSource> maxCobwebs) {
        super(category, color, ParticleTypes.ITEM_COBWEB);
        this.maxCobwebs = maxCobwebs;
    }
    
    @Override
    public void onMobRemoved(final ServerLevel level, final LivingEntity entity, final int amplifier, final Entity.RemovalReason reason) {
        if (reason == Entity.RemovalReason.KILLED && (entity instanceof Player || level.getGameRules().get(GameRules.MOB_GRIEFING))) {
            this.spawnCobwebsRandomlyAround(level, entity.getRandom(), entity.blockPosition(), entity);
        }
    }
    
    private void spawnCobwebsRandomlyAround(final ServerLevel level, final RandomSource random, final BlockPos pos, final LivingEntity entity) {
        final Set<BlockPos> set = (Set<BlockPos>)Sets.newHashSet();
        final int i = this.maxCobwebs.applyAsInt(random);
        for (final BlockPos blockPos : BlockPos.randomInCube(random, 15, pos, 1)) {
            final BlockPos blockPos2 = blockPos.below();
            if (!set.contains(blockPos) && level.getBlockState(blockPos).canBeReplaced() && level.getBlockState(blockPos2).isFaceSturdy(level, blockPos2, Direction.UP)) {
                set.add(blockPos.immutable());
                if (set.size() >= i) {
                    break;
                }
                continue;
            }
        }
        for (final BlockPos blockPosx : set) {
            if (!CraftEventFactory.callEntityChangeBlockEvent(entity, blockPosx, Blocks.COBWEB.defaultBlockState())) {
                continue;
            }
            level.setBlock(blockPosx, Blocks.COBWEB.defaultBlockState(), 3);
            level.levelEvent(3018, blockPosx, 0);
        }
    }
}
