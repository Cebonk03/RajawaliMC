/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity;

import net.kyori.adventure.util.TriState;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Frictional {
    public TriState getFrictionState();

    public void setFrictionState(TriState var1);
}

