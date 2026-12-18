/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Powerable;

public interface Lectern
extends Directional,
Powerable {
    public boolean hasBook();

    public void setHasBook(boolean var1);
}

