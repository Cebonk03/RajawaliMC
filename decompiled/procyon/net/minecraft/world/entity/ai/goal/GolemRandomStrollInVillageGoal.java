// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.Holder;
import java.util.function.Function;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;

public class GolemRandomStrollInVillageGoal extends RandomStrollGoal
{
    private static final int POI_SECTION_SCAN_RADIUS = 2;
    private static final int VILLAGER_SCAN_RADIUS = 32;
    private static final int RANDOM_POS_XY_DISTANCE = 10;
    private static final int RANDOM_POS_Y_DISTANCE = 7;
    
    public GolemRandomStrollInVillageGoal(final PathfinderMob mob, final double speedModifier) {
        super(mob, speedModifier, 240, false);
    }
    
    @Override
    protected Vec3 getPosition() {
        final float randomFloat = super.mob.level().random.nextFloat();
        if (super.mob.level().random.nextFloat() < 0.3f) {
            return this.getPositionTowardsAnywhere();
        }
        Vec3 positionTowardsVillagerWhoWantsGolem;
        if (randomFloat < 0.7f) {
            positionTowardsVillagerWhoWantsGolem = this.getPositionTowardsVillagerWhoWantsGolem();
            if (positionTowardsVillagerWhoWantsGolem == null) {
                positionTowardsVillagerWhoWantsGolem = this.getPositionTowardsPoi();
            }
        }
        else {
            positionTowardsVillagerWhoWantsGolem = this.getPositionTowardsPoi();
            if (positionTowardsVillagerWhoWantsGolem == null) {
                positionTowardsVillagerWhoWantsGolem = this.getPositionTowardsVillagerWhoWantsGolem();
            }
        }
        return (positionTowardsVillagerWhoWantsGolem == null) ? this.getPositionTowardsAnywhere() : positionTowardsVillagerWhoWantsGolem;
    }
    
    private Vec3 getPositionTowardsAnywhere() {
        return LandRandomPos.getPos(super.mob, 10, 7);
    }
    
    private Vec3 getPositionTowardsVillagerWhoWantsGolem() {
        final ServerLevel serverLevel = (ServerLevel)super.mob.level();
        final List<Villager> entities = serverLevel.getEntities((EntityTypeTest<Entity, Villager>)EntityType.VILLAGER, super.mob.getBoundingBox().inflate(32.0), this::doesVillagerWantGolem);
        if (entities.isEmpty()) {
            return null;
        }
        final Villager villager = entities.get(super.mob.level().random.nextInt(entities.size()));
        final Vec3 vec3 = villager.position();
        return LandRandomPos.getPosTowards(super.mob, 10, 7, vec3);
    }
    
    private Vec3 getPositionTowardsPoi() {
        final SectionPos randomVillageSection = this.getRandomVillageSection();
        if (randomVillageSection == null) {
            return null;
        }
        final BlockPos randomPoiWithinSection = this.getRandomPoiWithinSection(randomVillageSection);
        return (randomPoiWithinSection == null) ? null : LandRandomPos.getPosTowards(super.mob, 10, 7, Vec3.atBottomCenterOf(randomPoiWithinSection));
    }
    
    private SectionPos getRandomVillageSection() {
        final ServerLevel serverLevel = (ServerLevel)super.mob.level();
        final List<SectionPos> list = SectionPos.cube(SectionPos.of(super.mob), 2).filter(pos -> serverLevel.sectionsToVillage(pos) == 0).collect((Collector<? super SectionPos, ?, List<SectionPos>>)Collectors.toList());
        return list.isEmpty() ? null : list.get(serverLevel.random.nextInt(list.size()));
    }
    
    private BlockPos getRandomPoiWithinSection(final SectionPos sectionPos) {
        final ServerLevel serverLevel = (ServerLevel)super.mob.level();
        final PoiManager poiManager = serverLevel.getPoiManager();
        final List<BlockPos> list = poiManager.getInRange(holder -> true, sectionPos.center(), 8, PoiManager.Occupancy.IS_OCCUPIED).map((Function<? super PoiRecord, ?>)PoiRecord::getPos).collect((Collector<? super Object, ?, List<BlockPos>>)Collectors.toList());
        return list.isEmpty() ? null : list.get(serverLevel.random.nextInt(list.size()));
    }
    
    private boolean doesVillagerWantGolem(final Villager villager) {
        return villager.wantsToSpawnGolem(super.mob.level().getGameTime());
    }
}
