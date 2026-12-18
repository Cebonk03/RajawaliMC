package net.minecraft.server.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.sounds.SoundSource;

// $VF: synthetic class
final class PlaySoundCommand$$Lambda implements Command {
   private final SoundSource arg$1;

   private PlaySoundCommand$$Lambda(SoundSource var1) {
      this.arg$1 = var1;
   }

   @Override
   public int run(CommandContext var1) {
      return PlaySoundCommand.lambda$source$6(this.arg$1, var1);
   }
}
