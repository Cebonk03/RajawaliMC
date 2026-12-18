/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datapack;

import io.papermc.paper.datapack.DiscoveredDatapack;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface Datapack
extends DiscoveredDatapack {
    public boolean isEnabled();

    public void setEnabled(boolean var1);

    @Contract(pure=true, value="-> new")
    public Component computeDisplayName();

    public static enum Position {
        TOP,
        BOTTOM;

    }

    public static enum Compatibility {
        TOO_OLD,
        TOO_NEW,
        COMPATIBLE;

    }
}

