/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity;

public sealed interface TeleportFlag {

    @Deprecated(since="1.21.10", forRemoval=true)
    public static enum EntityState implements TeleportFlag
    {
        RETAIN_PASSENGERS,
        RETAIN_VEHICLE,
        RETAIN_OPEN_INVENTORY;

    }

    public static enum Relative implements TeleportFlag
    {
        VELOCITY_X,
        VELOCITY_Y,
        VELOCITY_Z,
        VELOCITY_ROTATION;

        @Deprecated(since="1.21.3", forRemoval=true)
        public static final Relative X;
        @Deprecated(since="1.21.3", forRemoval=true)
        public static final Relative Y;
        @Deprecated(since="1.21.3", forRemoval=true)
        public static final Relative Z;
        @Deprecated(since="1.21.3", forRemoval=true)
        public static final Relative YAW;
        @Deprecated(since="1.21.3", forRemoval=true)
        public static final Relative PITCH;

        static {
            X = VELOCITY_X;
            Y = VELOCITY_Y;
            Z = VELOCITY_Z;
            YAW = VELOCITY_ROTATION;
            PITCH = VELOCITY_ROTATION;
        }
    }
}

