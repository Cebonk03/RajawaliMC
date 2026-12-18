package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Map;

// $VF: synthetic class
final class ScoreboardSaveData$Packed$$Lambda implements Function4 {
   private ScoreboardSaveData$Packed$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new ScoreboardSaveData.Packed(
         (List<Objective.Packed>)var1, (List<Scoreboard.PackedScore>)var2, (Map<DisplaySlot, String>)var3, (List<PlayerTeam.Packed>)var4
      );
   }
}
