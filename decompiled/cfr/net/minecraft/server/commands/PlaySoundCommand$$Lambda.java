/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.commands.PlaySoundCommand;
import net.minecraft.sounds.SoundSource;

final class PlaySoundCommand$$Lambda
implements Command {
    private final SoundSource arg$1;
    private static transient /* synthetic */ String OITtSMIEfk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlaySoundCommand$$Lambda(SoundSource soundSource) {
        this.arg$1 = soundSource;
    }

    public int run(CommandContext commandContext) {
        return PlaySoundCommand.lambda$source$6(this.arg$1, commandContext);
    }
}

