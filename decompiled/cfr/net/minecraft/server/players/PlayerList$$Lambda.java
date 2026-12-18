/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.players;

import java.util.function.Supplier;
import net.minecraft.server.players.PlayerList;

final class PlayerList$$Lambda
implements Supplier {
    private final PlayerList arg$1;
    private final int arg$2;
    private static transient /* synthetic */ String rWLZHzPjVa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlayerList$$Lambda(PlayerList playerList, int n) {
        this.arg$1 = playerList;
        this.arg$2 = n;
    }

    public Object get() {
        return this.arg$1.lambda$saveAll$8(this.arg$2);
    }
}

