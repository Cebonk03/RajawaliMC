/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

public enum PistonMoveReaction {
    MOVE(0),
    BREAK(1),
    BLOCK(2),
    IGNORE(3),
    PUSH_ONLY(4);

    private int id;
    private static Map<Integer, PistonMoveReaction> byId;

    private PistonMoveReaction(int id) {
        this.id = id;
    }

    @ApiStatus.Internal
    public int getId() {
        return this.id;
    }

    @ApiStatus.Internal
    @Nullable
    public static PistonMoveReaction getById(int id) {
        return byId.get(id);
    }

    static {
        byId = new HashMap<Integer, PistonMoveReaction>();
        for (PistonMoveReaction reaction : PistonMoveReaction.values()) {
            byId.put(reaction.id, reaction);
        }
    }
}

