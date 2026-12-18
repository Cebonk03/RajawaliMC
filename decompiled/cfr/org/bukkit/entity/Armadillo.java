/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Animals;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Armadillo
extends Animals {
    public State getState();

    public void rollUp();

    public void rollOut();

    public static enum State {
        IDLE,
        ROLLING,
        SCARED,
        UNROLLING;

    }
}

