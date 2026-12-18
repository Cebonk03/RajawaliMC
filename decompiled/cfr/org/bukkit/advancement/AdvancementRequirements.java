/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.advancement;

import java.util.List;
import org.bukkit.advancement.AdvancementRequirement;
import org.jetbrains.annotations.NotNull;

public interface AdvancementRequirements {
    @NotNull
    public List<AdvancementRequirement> getRequirements();
}

