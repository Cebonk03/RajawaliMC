/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datapack;

import io.papermc.paper.datapack.Datapack;
import java.util.Collection;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface DatapackManager {
    public void refreshPacks();

    public @Nullable Datapack getPack(String var1);

    public @Unmodifiable Collection<Datapack> getPacks();

    public @Unmodifiable Collection<Datapack> getEnabledPacks();
}

