// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.equine;

import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;

public enum Markings
{
    NONE(0), 
    WHITE(1), 
    WHITE_FIELD(2), 
    WHITE_DOTS(3), 
    BLACK_DOTS(4);
    
    private static final IntFunction<Markings> BY_ID;
    private final int id;
    
    private Markings(final int id) {
        this.id = id;
    }
    
    public int getId() {
        return this.id;
    }
    
    public static Markings byId(final int id) {
        return Markings.BY_ID.apply(id);
    }
    
    static {
        BY_ID = ByIdMap.continuous(Markings::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    }
}
