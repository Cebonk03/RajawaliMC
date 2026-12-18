/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server;

import java.util.function.Consumer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.world.scores.PlayerTeam;

final class ServerScoreboard$$Lambda
implements Consumer {
    private final ServerScoreboard arg$1;
    private static transient /* synthetic */ String qlFQLGwfWY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerScoreboard$$Lambda(ServerScoreboard serverScoreboard) {
        this.arg$1 = serverScoreboard;
    }

    public void accept(Object object) {
        this.arg$1.lambda$load$3((PlayerTeam.Packed)object);
    }
}

