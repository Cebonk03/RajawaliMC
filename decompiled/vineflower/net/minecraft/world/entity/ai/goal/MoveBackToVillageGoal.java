package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class MoveBackToVillageGoal extends RandomStrollGoal {
   private static final int MAX_XZ_DIST = 10;
   private static final int MAX_Y_DIST = 7;

   public MoveBackToVillageGoal(PathfinderMob mob, double speedModifier, boolean checkNoActionTime) {
      super(mob, speedModifier, 10, checkNoActionTime);
   }

   @Override
   public boolean canUse() {
      ServerLevel serverLevel = (ServerLevel)super.mob.level();
      BlockPos blockPos = super.mob.blockPosition();
      return !serverLevel.isVillage(blockPos) && super.canUse();
   }

   @Override
   protected @Nullable Vec3 getPosition() {
      ServerLevel serverLevel = (ServerLevel)super.mob.level();
      BlockPos blockPos = super.mob.blockPosition();
      SectionPos sectionPos = SectionPos.of(blockPos);
      SectionPos sectionPos1 = BehaviorUtils.findSectionClosestToVillage(serverLevel, sectionPos, 2);
      return sectionPos1 != sectionPos
         ? DefaultRandomPos.getPosTowards(super.mob, 10, 7, Vec3.atBottomCenterOf(sectionPos1.center()), (float) (Math.PI / 2))
         : null;
   }
}
