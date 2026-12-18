/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Animals;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Ocelot
extends Animals {
    public boolean isTrusting();

    public void setTrusting(boolean var1);

    @Deprecated(since="1.19.4")
    @NotNull
    public Type getCatType();

    @Deprecated(since="1.19.4")
    public void setCatType(@NotNull Type var1);

    @Deprecated(since="1.14")
    public static enum Type {
        WILD_OCELOT(0),
        BLACK_CAT(1),
        RED_CAT(2),
        SIAMESE_CAT(3);

        private static final Type[] types;
        private final int id;

        private Type(int id) {
            this.id = id;
        }

        @Deprecated(since="1.6.2", forRemoval=true)
        public int getId() {
            return this.id;
        }

        @Deprecated(since="1.6.2", forRemoval=true)
        @Nullable
        public static Type getType(int id) {
            return id >= types.length ? null : types[id];
        }

        static {
            types = new Type[Type.values().length];
            Type[] typeArray = Type.values();
            int n = typeArray.length;
            for (int i = 0; i < n; ++i) {
                Type type;
                Type.types[type.getId()] = type = typeArray[i];
            }
        }
    }
}

