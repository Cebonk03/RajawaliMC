// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface Ocelot extends Animals
{
    boolean isTrusting();
    
    void setTrusting(final boolean p0);
    
    @Deprecated(since = "1.19.4")
    @NotNull
    Type getCatType();
    
    @Deprecated(since = "1.19.4")
    void setCatType(@NotNull final Type p0);
    
    @Deprecated(since = "1.14")
    public enum Type
    {
        WILD_OCELOT(0), 
        BLACK_CAT(1), 
        RED_CAT(2), 
        SIAMESE_CAT(3);
        
        private static final Type[] types;
        private final int id;
        
        private Type(final int id) {
            this.id = id;
        }
        
        @Deprecated(since = "1.6.2", forRemoval = true)
        public int getId() {
            return this.id;
        }
        
        @Deprecated(since = "1.6.2", forRemoval = true)
        @Nullable
        public static Type getType(final int id) {
            return (id >= Type.types.length) ? null : Type.types[id];
        }
        
        static {
            types = new Type[values().length];
            for (final Type type : values()) {
                Type.types[type.getId()] = type;
            }
        }
    }
}
