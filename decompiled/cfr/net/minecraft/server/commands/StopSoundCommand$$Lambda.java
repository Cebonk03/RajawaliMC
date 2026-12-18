/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.commands.StopSoundCommand;
import net.minecraft.sounds.SoundSource;

final class StopSoundCommand$$Lambda
implements Command {
    private final SoundSource arg$1;
    private static transient /* synthetic */ String jZDrzVKeYi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StopSoundCommand$$Lambda(SoundSource soundSource) {
        this.arg$1 = soundSource;
    }

    public int run(CommandContext commandContext) {
        return StopSoundCommand.lambda$register$3(this.arg$1, commandContext);
    }
}

