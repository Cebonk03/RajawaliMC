// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

public sealed interface TeleportFlag permits EntityState, Relative
{
    public enum Relative implements TeleportFlag
    {
        VELOCITY_X, 
        VELOCITY_Y, 
        VELOCITY_Z, 
        VELOCITY_ROTATION;
        
        @Deprecated(since = "1.21.3", forRemoval = true)
        public static final Relative X;
        @Deprecated(since = "1.21.3", forRemoval = true)
        public static final Relative Y;
        @Deprecated(since = "1.21.3", forRemoval = true)
        public static final Relative Z;
        @Deprecated(since = "1.21.3", forRemoval = true)
        public static final Relative YAW;
        @Deprecated(since = "1.21.3", forRemoval = true)
        public static final Relative PITCH;
        
        static {
            X = Relative.VELOCITY_X;
            Y = Relative.VELOCITY_Y;
            Z = Relative.VELOCITY_Z;
            YAW = Relative.VELOCITY_ROTATION;
            PITCH = Relative.VELOCITY_ROTATION;
        }
    }
    
    @Deprecated(since = "1.21.10", forRemoval = true)
    public enum EntityState implements TeleportFlag
    {
        @Deprecated(since = "1.21.10", forRemoval = true)
        RETAIN_PASSENGERS, 
        @Deprecated(since = "1.21.10", forRemoval = true)
        RETAIN_VEHICLE, 
        @Deprecated(since = "1.21.10", forRemoval = true)
        RETAIN_OPEN_INVENTORY;
    }
}
