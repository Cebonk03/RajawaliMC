// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import java.util.HashMap;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import java.util.Map;

public enum PistonMoveReaction
{
    MOVE(0), 
    BREAK(1), 
    BLOCK(2), 
    IGNORE(3), 
    PUSH_ONLY(4);
    
    private int id;
    private static Map<Integer, PistonMoveReaction> byId;
    
    private PistonMoveReaction(final int id) {
        this.id = id;
    }
    
    @ApiStatus.Internal
    public int getId() {
        return this.id;
    }
    
    @ApiStatus.Internal
    @Nullable
    public static PistonMoveReaction getById(final int id) {
        return PistonMoveReaction.byId.get(id);
    }
    
    static {
        PistonMoveReaction.byId = new HashMap<Integer, PistonMoveReaction>();
        for (final PistonMoveReaction reaction : values()) {
            PistonMoveReaction.byId.put(reaction.id, reaction);
        }
    }
}
