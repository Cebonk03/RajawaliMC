// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AgeableMob;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.PathfinderMob;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import java.util.Optional;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import com.mojang.datafixers.util.Pair;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.core.Holder;

public class VillagerGoalPackages
{
    private static final float STROLL_SPEED_MODIFIER = 0.4f;
    public static final int INTERACT_DIST_SQR = 5;
    public static final int INTERACT_WALKUP_DIST = 2;
    public static final float INTERACT_SPEED_MODIFIER = 0.5f;
    
    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getCorePackage(final Holder<VillagerProfession> profession, final float speedModifier) {
        return (ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>)ImmutableList.of(Pair.of(0, new Swim(0.8f)), Pair.of(0, (Swim)InteractWithDoor.create()), (Pair<Integer, Swim>)Pair.of(0, new LookAtTargetSink(45, 90)), (Pair<Integer, Swim>)Pair.of(0, new VillagerPanicTrigger()), Pair.of(0, (Swim)WakeUp.create()), Pair.of(0, (Swim)ReactToBell.create()), Pair.of(0, (Swim)SetRaidStatus.create()), Pair.of(0, (Swim)ValidateNearbyPoi.create(profession.value().heldJobSite(), MemoryModuleType.JOB_SITE)), Pair.of(0, (Swim)ValidateNearbyPoi.create(profession.value().acquirableJobSite(), MemoryModuleType.POTENTIAL_JOB_SITE)), (Pair<Integer, Swim>)Pair.of(1, new MoveToTargetSink()), Pair.of(2, (Swim)PoiCompetitorScan.create()), (Pair<Integer, Swim>)Pair.of(3, new LookAndFollowTradingPlayerSink(speedModifier)), Pair.of(5, GoToWantedItem.create(villager -> !villager.isSleeping(), speedModifier, false, 4)), Pair.of(6, AcquirePoi.create(profession.value().acquirableJobSite(), MemoryModuleType.JOB_SITE, MemoryModuleType.POTENTIAL_JOB_SITE, true, Optional.empty(), (level, pos) -> true)), Pair.of(7, new GoToPotentialJobSite(speedModifier)), Pair.of(8, YieldJobSite.create(speedModifier)), Pair.of(10, AcquirePoi.create(poiType -> poiType.is(PoiTypes.HOME), MemoryModuleType.HOME, false, Optional.of((Byte)14), VillagerGoalPackages::validateBedPoi)), Pair.of(10, AcquirePoi.create(poiType -> poiType.is(PoiTypes.MEETING), MemoryModuleType.MEETING_POINT, true, Optional.of((Byte)14))), Pair.of(10, AssignProfessionFromJobSite.create()), Pair.of(10, ResetProfession.create()));
    }
    
    private static boolean validateBedPoi(final ServerLevel level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        return blockState.is(BlockTags.BEDS) && !blockState.getValue((Property<Boolean>)BedBlock.OCCUPIED);
    }
    
    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getWorkPackage(final Holder<VillagerProfession> profession, final float speedModifier) {
        WorkAtPoi workAtPoi;
        if (profession.is(VillagerProfession.FARMER)) {
            workAtPoi = new WorkAtComposter();
        }
        else {
            workAtPoi = new WorkAtPoi();
        }
        return (ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>)ImmutableList.of(getMinimalLookBehavior(), (Pair<Integer, BehaviorControl<LivingEntity>>)Pair.of(5, new RunOne(ImmutableList.of(Pair.of(workAtPoi, 7), (Pair<WorkAtPoi, Integer>)Pair.of(StrollAroundPoi.create(MemoryModuleType.JOB_SITE, 0.4f, 4), 2), (Pair<WorkAtPoi, Integer>)Pair.of(StrollToPoi.create(MemoryModuleType.JOB_SITE, 0.4f, 1, 10), 5), Pair.of(StrollToPoiList.create(MemoryModuleType.SECONDARY_JOB_SITE, speedModifier, 1, 6, MemoryModuleType.JOB_SITE), 5), (Pair<WorkAtPoi, Integer>)Pair.of(new HarvestFarmland(), profession.is(VillagerProfession.FARMER) ? 2 : 5), Pair.of((WorkAtPoi)new UseBonemeal(), profession.is(VillagerProfession.FARMER) ? 4 : 7)))), (Pair<Integer, BehaviorControl<LivingEntity>>)Pair.of(10, new ShowTradesToPlayer(400, 1600)), Pair.of(10, SetLookAndInteract.create(EntityType.PLAYER, 4)), (Pair<Integer, BehaviorControl<LivingEntity>>)Pair.of(2, SetWalkTargetFromBlockMemory.create(MemoryModuleType.JOB_SITE, speedModifier, 9, 100, 1200)), Pair.of(3, (BehaviorControl<LivingEntity>)new GiveGiftToHero(100)), Pair.of(99, UpdateActivityFromSchedule.create()));
    }
    
    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getPlayPackage(final float speedModifier) {
        return (ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>)ImmutableList.of(Pair.of(0, new MoveToTargetSink(80, 120)), (Pair<Integer, MoveToTargetSink>)getFullLookBehavior(), (Pair<Integer, MoveToTargetSink>)Pair.of(5, PlayTagWithOtherKids.create()), (Pair<Integer, MoveToTargetSink>)Pair.of(5, new RunOne(ImmutableMap.of(MemoryModuleType.VISIBLE_VILLAGER_BABIES, MemoryStatus.VALUE_ABSENT), ImmutableList.of(Pair.of(InteractWith.of(EntityType.VILLAGER, 8, MemoryModuleType.INTERACTION_TARGET, speedModifier, 2), 2), Pair.of(InteractWith.of(EntityType.CAT, 8, MemoryModuleType.INTERACTION_TARGET, speedModifier, 2), 1), (Pair<BehaviorControl<LivingEntity>, Integer>)Pair.of(VillageBoundRandomStroll.create(speedModifier), 1), (Pair<BehaviorControl<LivingEntity>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(speedModifier, 2), 1), (Pair<BehaviorControl<LivingEntity>, Integer>)Pair.of(new JumpOnBed(speedModifier), 2), (Pair<BehaviorControl<LivingEntity>, Integer>)Pair.of(new DoNothing(20, 40), 2)))), (Pair<Integer, MoveToTargetSink>)Pair.of(99, UpdateActivityFromSchedule.create()));
    }
    
    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getRestPackage(final Holder<VillagerProfession> profession, final float speedModifier) {
        return (ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>)ImmutableList.of(Pair.of(2, SetWalkTargetFromBlockMemory.create(MemoryModuleType.HOME, speedModifier, 1, 150, 1200)), (Pair<Integer, OneShot<Villager>>)Pair.of(3, ValidateNearbyPoi.create(poiType -> poiType.is(PoiTypes.HOME), MemoryModuleType.HOME)), (Pair<Integer, OneShot<Villager>>)Pair.of(3, new SleepInBed()), (Pair<Integer, OneShot<Villager>>)Pair.of(5, new RunOne(ImmutableMap.of(MemoryModuleType.HOME, MemoryStatus.VALUE_ABSENT), ImmutableList.of(Pair.of(SetClosestHomeAsWalkTarget.create(speedModifier), 1), Pair.of(InsideBrownianWalk.create(speedModifier), 4), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(GoToClosestVillage.create(speedModifier, 4), 2), (Pair<BehaviorControl<PathfinderMob>, Integer>)Pair.of(new DoNothing(20, 40), 2)))), (Pair<Integer, OneShot<Villager>>)getMinimalLookBehavior(), (Pair<Integer, OneShot<Villager>>)Pair.of(99, UpdateActivityFromSchedule.create()));
    }
    
    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getMeetPackage(final Holder<VillagerProfession> profession, final float speedModifier) {
        return (ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>)ImmutableList.of(Pair.of(2, TriggerGate.triggerOneShuffled((List<Pair<? extends Trigger<? super LivingEntity>, Integer>>)ImmutableList.of(Pair.of(StrollAroundPoi.create(MemoryModuleType.MEETING_POINT, 0.4f, 40), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(SocializeAtBell.create(), 2)))), (Pair<Integer, OneShot<LivingEntity>>)Pair.of(10, new ShowTradesToPlayer(400, 1600)), Pair.of(10, SetLookAndInteract.create(EntityType.PLAYER, 4)), (Pair<Integer, OneShot<LivingEntity>>)Pair.of(2, SetWalkTargetFromBlockMemory.create(MemoryModuleType.MEETING_POINT, speedModifier, 6, 100, 200)), (Pair<Integer, OneShot<LivingEntity>>)Pair.of(3, new GiveGiftToHero(100)), Pair.of(3, ValidateNearbyPoi.create(poiType -> poiType.is(PoiTypes.MEETING), MemoryModuleType.MEETING_POINT)), (Pair<Integer, OneShot<LivingEntity>>)Pair.of(3, new GateBehavior(ImmutableMap.of(), ImmutableSet.of(MemoryModuleType.INTERACTION_TARGET), GateBehavior.OrderPolicy.ORDERED, GateBehavior.RunningPolicy.RUN_ONE, ImmutableList.of(Pair.of(new TradeWithVillager(), 1)))), (Pair<Integer, OneShot<LivingEntity>>)getFullLookBehavior(), Pair.of(99, UpdateActivityFromSchedule.create()));
    }
    
    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getIdlePackage(final Holder<VillagerProfession> profession, final float speedModifier) {
        return (ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>)ImmutableList.of(Pair.of(2, new RunOne(ImmutableList.of(Pair.of(InteractWith.of(EntityType.VILLAGER, 8, MemoryModuleType.INTERACTION_TARGET, speedModifier, 2), 2), Pair.of(InteractWith.of(EntityType.VILLAGER, 8, AgeableMob::canBreed, AgeableMob::canBreed, MemoryModuleType.BREED_TARGET, speedModifier, 2), 1), Pair.of(InteractWith.of(EntityType.CAT, 8, MemoryModuleType.INTERACTION_TARGET, speedModifier, 2), 1), (Pair<BehaviorControl<LivingEntity>, Integer>)Pair.of(VillageBoundRandomStroll.create(speedModifier), 1), (Pair<BehaviorControl<LivingEntity>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(speedModifier, 2), 1), (Pair<BehaviorControl<LivingEntity>, Integer>)Pair.of(new JumpOnBed(speedModifier), 1), (Pair<BehaviorControl<LivingEntity>, Integer>)Pair.of(new DoNothing(30, 60), 1)))), (Pair<Integer, RunOne>)Pair.of(3, new GiveGiftToHero(100)), Pair.of(3, (RunOne)SetLookAndInteract.create(EntityType.PLAYER, 4)), (Pair<Integer, RunOne>)Pair.of(3, new ShowTradesToPlayer(400, 1600)), Pair.of(3, new GateBehavior((Map<MemoryModuleType<?>, MemoryStatus>)ImmutableMap.of(), (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.INTERACTION_TARGET), GateBehavior.OrderPolicy.ORDERED, GateBehavior.RunningPolicy.RUN_ONE, (List<Pair<? extends BehaviorControl<? super LivingEntity>, Integer>>)ImmutableList.of(Pair.of(new TradeWithVillager(), 1)))), Pair.of(3, new GateBehavior((Map<MemoryModuleType<?>, MemoryStatus>)ImmutableMap.of(), (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.BREED_TARGET), GateBehavior.OrderPolicy.ORDERED, GateBehavior.RunningPolicy.RUN_ONE, (List<Pair<? extends BehaviorControl<? super LivingEntity>, Integer>>)ImmutableList.of(Pair.of(new VillagerMakeLove(), 1)))), (Pair<Integer, RunOne>)getFullLookBehavior(), Pair.of(99, (RunOne)UpdateActivityFromSchedule.create()));
    }
    
    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getPanicPackage(final Holder<VillagerProfession> profession, final float speedModifier) {
        final float f = speedModifier * 1.5f;
        return (ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>)ImmutableList.of(Pair.of(0, VillagerCalmDown.create()), (Pair<Integer, BehaviorControl<LivingEntity>>)Pair.of(1, SetWalkTargetAwayFrom.entity(MemoryModuleType.NEAREST_HOSTILE, f, 6, false)), (Pair<Integer, BehaviorControl<LivingEntity>>)Pair.of(1, SetWalkTargetAwayFrom.entity(MemoryModuleType.HURT_BY_ENTITY, f, 6, false)), (Pair<Integer, BehaviorControl<LivingEntity>>)Pair.of(3, VillageBoundRandomStroll.create(f, 2, 2)), getMinimalLookBehavior());
    }
    
    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getPreRaidPackage(final Holder<VillagerProfession> profession, final float speedModifier) {
        return (ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>)ImmutableList.of(Pair.of(0, RingBell.create()), (Pair<Integer, BehaviorControl<LivingEntity>>)Pair.of(0, TriggerGate.triggerOneShuffled((List<Pair<? extends Trigger<? super LivingEntity>, Integer>>)ImmutableList.of(Pair.of(SetWalkTargetFromBlockMemory.create(MemoryModuleType.MEETING_POINT, speedModifier * 1.5f, 2, 150, 200), 6), (Pair<OneShot<Villager>, Integer>)Pair.of(VillageBoundRandomStroll.create(speedModifier * 1.5f), 2)))), getMinimalLookBehavior(), Pair.of(99, ResetRaidStatus.create()));
    }
    
    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getRaidPackage(final Holder<VillagerProfession> profession, final float speedModifier) {
        return (ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>)ImmutableList.of(Pair.of(0, BehaviorBuilder.sequence(BehaviorBuilder.triggerIf(VillagerGoalPackages::raidExistsAndNotVictory), TriggerGate.triggerOneShuffled((List<Pair<? extends Trigger<? super LivingEntity>, Integer>>)ImmutableList.of(Pair.of(MoveToSkySeeingSpot.create(speedModifier), 5), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(VillageBoundRandomStroll.create(speedModifier * 1.1f), 2))))), (Pair<Integer, OneShot<LivingEntity>>)Pair.of(0, new CelebrateVillagersSurvivedRaid(600, 600)), Pair.of(2, BehaviorBuilder.sequence(BehaviorBuilder.triggerIf(VillagerGoalPackages::raidExistsAndActive), LocateHidingPlace.create(24, speedModifier * 1.4f, 1))), (Pair<Integer, OneShot<LivingEntity>>)getMinimalLookBehavior(), Pair.of(99, ResetRaidStatus.create()));
    }
    
    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getHidePackage(final Holder<VillagerProfession> profession, final float speedModifier) {
        final int i = 2;
        return (ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>)ImmutableList.of(Pair.of(0, SetHiddenState.create(15, 3)), (Pair<Integer, BehaviorControl<LivingEntity>>)Pair.of(1, LocateHidingPlace.create(32, speedModifier * 1.25f, 2)), getMinimalLookBehavior());
    }
    
    private static Pair<Integer, BehaviorControl<LivingEntity>> getFullLookBehavior() {
        return (Pair<Integer, BehaviorControl<LivingEntity>>)Pair.of(5, new RunOne(ImmutableList.of(Pair.of(SetEntityLookTarget.create(EntityType.CAT, 8.0f), 8), Pair.of(SetEntityLookTarget.create(EntityType.VILLAGER, 8.0f), 2), Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 8.0f), 2), Pair.of(SetEntityLookTarget.create(MobCategory.CREATURE, 8.0f), 1), Pair.of(SetEntityLookTarget.create(MobCategory.WATER_CREATURE, 8.0f), 1), Pair.of(SetEntityLookTarget.create(MobCategory.AXOLOTLS, 8.0f), 1), Pair.of(SetEntityLookTarget.create(MobCategory.UNDERGROUND_WATER_CREATURE, 8.0f), 1), Pair.of(SetEntityLookTarget.create(MobCategory.WATER_AMBIENT, 8.0f), 1), Pair.of(SetEntityLookTarget.create(MobCategory.MONSTER, 8.0f), 1), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(new DoNothing(30, 60), 2))));
    }
    
    private static Pair<Integer, BehaviorControl<LivingEntity>> getMinimalLookBehavior() {
        return (Pair<Integer, BehaviorControl<LivingEntity>>)Pair.of(5, new RunOne(ImmutableList.of(Pair.of(SetEntityLookTarget.create(EntityType.VILLAGER, 8.0f), 2), Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 8.0f), 2), (Pair<OneShot<LivingEntity>, Integer>)Pair.of(new DoNothing(30, 60), 8))));
    }
    
    private static boolean raidExistsAndActive(final ServerLevel level, final LivingEntity entity) {
        final Raid raidAt = level.getRaidAt(entity.blockPosition());
        return raidAt != null && raidAt.isActive() && !raidAt.isVictory() && !raidAt.isLoss();
    }
    
    private static boolean raidExistsAndNotVictory(final ServerLevel level, final LivingEntity entity) {
        final Raid raidAt = level.getRaidAt(entity.blockPosition());
        return raidAt != null && raidAt.isVictory();
    }
}
