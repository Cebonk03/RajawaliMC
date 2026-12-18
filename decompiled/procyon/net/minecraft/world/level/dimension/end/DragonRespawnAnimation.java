// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.dimension.end;

import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.SpikeConfiguration;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import java.util.List;
import net.minecraft.server.level.ServerLevel;

public enum DragonRespawnAnimation permits DragonRespawnAnimation$1, DragonRespawnAnimation$2, DragonRespawnAnimation$3, DragonRespawnAnimation$4, DragonRespawnAnimation$5
{
    START {
        @Override
        public void tick(final ServerLevel level, final EndDragonFight manager, final List<EndCrystal> crystals, final int ticks, final BlockPos pos) {
            final BlockPos blockPos = new BlockPos(0, 128, 0);
            for (final EndCrystal endCrystal : crystals) {
                endCrystal.setBeamTarget(blockPos);
            }
            manager.setRespawnStage(DragonRespawnAnimation.PREPARING_TO_SUMMON_PILLARS);
        }
    }, 
    PREPARING_TO_SUMMON_PILLARS {
        @Override
        public void tick(final ServerLevel level, final EndDragonFight manager, final List<EndCrystal> crystals, final int ticks, final BlockPos pos) {
            if (ticks < 100) {
                if (ticks == 0 || ticks == 50 || ticks == 51 || ticks == 52 || ticks >= 95) {
                    level.levelEvent(3001, new BlockPos(0, 128, 0), 0);
                }
            }
            else {
                manager.setRespawnStage(DragonRespawnAnimation.SUMMONING_PILLARS);
            }
        }
    }, 
    SUMMONING_PILLARS {
        @Override
        public void tick(final ServerLevel level, final EndDragonFight manager, final List<EndCrystal> crystals, final int ticks, final BlockPos pos) {
            final int i = 40;
            final boolean flag = ticks % 40 == 0;
            final boolean flag2 = ticks % 40 == 39;
            if (flag || flag2) {
                final List<SpikeFeature.EndSpike> spikesForLevel = SpikeFeature.getSpikesForLevel(level);
                final int i2 = ticks / 40;
                if (i2 < spikesForLevel.size()) {
                    final SpikeFeature.EndSpike endSpike = spikesForLevel.get(i2);
                    if (flag) {
                        for (final EndCrystal endCrystal : crystals) {
                            endCrystal.setBeamTarget(new BlockPos(endSpike.getCenterX(), endSpike.getHeight() + 1, endSpike.getCenterZ()));
                        }
                    }
                    else {
                        final int i3 = 10;
                        for (final BlockPos blockPos : BlockPos.betweenClosed(new BlockPos(endSpike.getCenterX() - 10, endSpike.getHeight() - 10, endSpike.getCenterZ() - 10), new BlockPos(endSpike.getCenterX() + 10, endSpike.getHeight() + 10, endSpike.getCenterZ() + 10))) {
                            level.removeBlock(blockPos, false);
                        }
                        level.explode(null, endSpike.getCenterX() + 0.5f, endSpike.getHeight(), endSpike.getCenterZ() + 0.5f, 5.0f, Level.ExplosionInteraction.BLOCK);
                        final SpikeConfiguration spikeConfiguration = new SpikeConfiguration(true, ImmutableList.of(endSpike), new BlockPos(0, 128, 0));
                        Feature.END_SPIKE.place(spikeConfiguration, level, level.getChunkSource().getGenerator(), RandomSource.create(), new BlockPos(endSpike.getCenterX(), 45, endSpike.getCenterZ()));
                    }
                }
                else if (flag) {
                    manager.setRespawnStage(DragonRespawnAnimation.SUMMONING_DRAGON);
                }
            }
        }
    }, 
    SUMMONING_DRAGON {
        @Override
        public void tick(final ServerLevel level, final EndDragonFight manager, final List<EndCrystal> crystals, final int ticks, final BlockPos pos) {
            if (ticks >= 100) {
                manager.setRespawnStage(DragonRespawnAnimation.END);
                manager.resetSpikeCrystals();
                for (final EndCrystal endCrystal : crystals) {
                    endCrystal.setBeamTarget(null);
                    level.explode(endCrystal, endCrystal.getX(), endCrystal.getY(), endCrystal.getZ(), 6.0f, Level.ExplosionInteraction.NONE);
                    endCrystal.discard(EntityRemoveEvent.Cause.EXPLODE);
                }
            }
            else if (ticks >= 80) {
                level.levelEvent(3001, new BlockPos(0, 128, 0), 0);
            }
            else if (ticks == 0) {
                for (final EndCrystal endCrystal : crystals) {
                    endCrystal.setBeamTarget(new BlockPos(0, 128, 0));
                }
            }
            else if (ticks < 5) {
                level.levelEvent(3001, new BlockPos(0, 128, 0), 0);
            }
        }
    }, 
    END {
        @Override
        public void tick(final ServerLevel level, final EndDragonFight manager, final List<EndCrystal> crystals, final int ticks, final BlockPos pos) {
        }
    };
    
    public abstract void tick(final ServerLevel p0, final EndDragonFight p1, final List<EndCrystal> p2, final int p3, final BlockPos p4);
}
