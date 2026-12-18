/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.server.level.Ticket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;

final class TicketStorage$$Lambda
implements BiConsumer {
    private final List arg$1;
    private static transient /* synthetic */ String MMlKigGSNA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TicketStorage$$Lambda(List list) {
        this.arg$1 = list;
    }

    public void accept(Object object, Object object2) {
        TicketStorage.lambda$packTickets$2(this.arg$1, (ChunkPos)object, (Ticket)object2);
    }
}

