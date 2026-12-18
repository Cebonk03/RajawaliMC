package net.minecraft.core.component.predicates;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.JukeboxSong;

// $VF: synthetic class
final class JukeboxPlayablePredicate$$Lambda implements Function {
   private JukeboxPlayablePredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new JukeboxPlayablePredicate((Optional<HolderSet<JukeboxSong>>)var1);
   }
}
