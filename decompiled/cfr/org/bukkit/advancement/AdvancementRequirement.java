/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.advancement;

import java.util.List;
import org.jetbrains.annotations.NotNull;

public interface AdvancementRequirement {
    @NotNull
    public List<String> getRequiredCriteria();

    public boolean isStrict();
}

