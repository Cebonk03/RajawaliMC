package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

// $VF: synthetic class
final class LegacySinglePoolElement$$Lambda implements Function4 {
   private LegacySinglePoolElement$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new LegacySinglePoolElement(
         (Either<Identifier, StructureTemplate>)var1,
         (Holder<StructureProcessorList>)var2,
         (StructureTemplatePool.Projection)var3,
         (Optional<LiquidSettings>)var4
      );
   }
}
