// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.village;

import com.mojang.logging.LogUtils;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import com.destroystokyo.paper.exception.ServerInternalException;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.server.level.ServerPlayer;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import net.minecraft.world.level.CustomSpawner;

public class VillageSiege implements CustomSpawner
{
    private static final Logger LOGGER;
    private boolean hasSetupSiege;
    private State siegeState;
    private int zombiesToSpawn;
    private int nextSpawnTime;
    private int spawnX;
    private int spawnY;
    private int spawnZ;
    
    public VillageSiege() {
        this.siegeState = State.SIEGE_DONE;
    }
    
    @Override
    public void tick(final ServerLevel level, final boolean spawnEnemies) {
        if (!level.isBrightOutside() && spawnEnemies) {
            final long l = level.getDayTime() % 24000L;
            if (l == 18000L) {
                this.siegeState = ((level.random.nextInt(10) == 0) ? State.SIEGE_TONIGHT : State.SIEGE_DONE);
            }
            if (this.siegeState != State.SIEGE_DONE) {
                if (!this.hasSetupSiege) {
                    if (!this.tryToSetupSiege(level)) {
                        return;
                    }
                    this.hasSetupSiege = true;
                }
                if (this.nextSpawnTime > 0) {
                    --this.nextSpawnTime;
                }
                else {
                    this.nextSpawnTime = 2;
                    if (this.zombiesToSpawn > 0) {
                        this.trySpawn(level);
                        --this.zombiesToSpawn;
                    }
                    else {
                        this.siegeState = State.SIEGE_DONE;
                    }
                }
            }
        }
        else {
            this.siegeState = State.SIEGE_DONE;
            this.hasSetupSiege = false;
        }
    }
    
    private boolean tryToSetupSiege(final ServerLevel level) {
        for (final Player player : level.players()) {
            if (!player.isSpectator()) {
                final BlockPos blockPos = player.blockPosition();
                if (level.isVillage(blockPos) && !level.getBiome(blockPos).is(BiomeTags.WITHOUT_ZOMBIE_SIEGES)) {
                    for (int i = 0; i < 10; ++i) {
                        final float f = level.random.nextFloat() * 6.2831855f;
                        this.spawnX = blockPos.getX() + Mth.floor(Mth.cos(f) * 32.0f);
                        this.spawnY = blockPos.getY();
                        this.spawnZ = blockPos.getZ() + Mth.floor(Mth.sin(f) * 32.0f);
                        if (this.findRandomSpawnPos(level, new BlockPos(this.spawnX, this.spawnY, this.spawnZ)) != null) {
                            this.nextSpawnTime = 0;
                            this.zombiesToSpawn = 20;
                            break;
                        }
                    }
                    return true;
                }
                continue;
            }
        }
        return false;
    }
    
    private void trySpawn(final ServerLevel level) {
        final Vec3 vec3 = this.findRandomSpawnPos(level, new BlockPos(this.spawnX, this.spawnY, this.spawnZ));
        if (vec3 != null) {
            Zombie zombie;
            try {
                zombie = new Zombie(level);
                zombie.finalizeSpawn(level, level.getCurrentDifficultyAt(zombie.blockPosition()), EntitySpawnReason.EVENT, null);
            }
            catch (final Exception var5) {
                VillageSiege.LOGGER.warn("Failed to create zombie for village siege at {}", vec3, var5);
                ServerInternalException.reportInternalException(var5);
                return;
            }
            zombie.snapTo(vec3.x, vec3.y, vec3.z, level.random.nextFloat() * 360.0f, 0.0f);
            level.addFreshEntityWithPassengers(zombie, CreatureSpawnEvent.SpawnReason.VILLAGE_INVASION);
        }
    }
    
    private Vec3 findRandomSpawnPos(final ServerLevel level, final BlockPos pos) {
        for (int i = 0; i < 10; ++i) {
            final int i2 = pos.getX() + level.random.nextInt(16) - 8;
            final int i3 = pos.getZ() + level.random.nextInt(16) - 8;
            final int height = level.getHeight(Heightmap.Types.WORLD_SURFACE, i2, i3);
            final BlockPos blockPos = new BlockPos(i2, height, i3);
            if (level.isVillage(blockPos) && Monster.checkMonsterSpawnRules(EntityType.ZOMBIE, level, EntitySpawnReason.EVENT, blockPos, level.random)) {
                return Vec3.atBottomCenterOf(blockPos);
            }
        }
        return null;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    enum State
    {
        SIEGE_CAN_ACTIVATE, 
        SIEGE_TONIGHT, 
        SIEGE_DONE;
    }
}
