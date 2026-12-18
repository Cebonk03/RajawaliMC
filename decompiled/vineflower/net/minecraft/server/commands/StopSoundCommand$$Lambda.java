package net.minecraft.server.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.sounds.SoundSource;

// $VF: synthetic class
final class StopSoundCommand$$Lambda implements Command {
   private final SoundSource arg$1;

   private StopSoundCommand$$Lambda(SoundSource var1) {
      this.arg$1 = var1;
   }

   @Override
   public int run(CommandContext var1) {
      return StopSoundCommand.lambda$register$3(this.arg$1, var1);
   }
}
