/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.attribute;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Attributable {
    @Nullable
    public AttributeInstance getAttribute(@NotNull Attribute var1);

    public void registerAttribute(@NotNull Attribute var1);
}

