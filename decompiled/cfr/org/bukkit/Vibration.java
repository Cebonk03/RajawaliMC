/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public class Vibration {
    private final Location origin;
    private final Destination destination;
    private final int arrivalTime;
    private static transient /* synthetic */ String lzeFAmCBtr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Vibration(@NotNull Destination destination, @NotNull int arrivalTime) {
        this.destination = destination;
        this.arrivalTime = arrivalTime;
        this.origin = new Location(null, 0.0, 0.0, 0.0);
    }

    @Deprecated(forRemoval=true)
    public Vibration(@NotNull Location origin, @NotNull Destination destination, int arrivalTime) {
        this.origin = origin;
        this.destination = destination;
        this.arrivalTime = arrivalTime;
    }

    @Deprecated(forRemoval=true)
    @NotNull
    public Location getOrigin() {
        return this.origin;
    }

    @NotNull
    public Destination getDestination() {
        return this.destination;
    }

    public int getArrivalTime() {
        return this.arrivalTime;
    }

    public static interface Destination {

        public static class BlockDestination
        implements Destination {
            private final Location block;
            private static transient /* synthetic */ String YRQwaigHUk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            public BlockDestination(@NotNull Location block) {
                this.block = block.clone();
            }

            public BlockDestination(@NotNull Block block) {
                this(block.getLocation());
            }

            @NotNull
            public Location getLocation() {
                return this.block.clone();
            }

            @NotNull
            public Block getBlock() {
                return this.block.getBlock();
            }
        }

        public static class EntityDestination
        implements Destination {
            private final Entity entity;
            private static transient /* synthetic */ String ratzmxkLQY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            public EntityDestination(@NotNull Entity entity) {
                this.entity = entity;
            }

            @NotNull
            public Entity getEntity() {
                return this.entity;
            }
        }
    }
}

