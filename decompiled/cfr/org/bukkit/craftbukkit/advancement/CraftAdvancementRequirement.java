/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.advancement;

import java.util.Collections;
import java.util.List;
import org.bukkit.advancement.AdvancementRequirement;
import org.jetbrains.annotations.NotNull;

public class CraftAdvancementRequirement
implements AdvancementRequirement {
    private final List<String> requirements;
    private static transient /* synthetic */ String oxjEpglFiw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftAdvancementRequirement(List<String> list) {
        this.requirements = list;
    }

    @Override
    @NotNull
    public List<String> getRequiredCriteria() {
        return Collections.unmodifiableList(this.requirements);
    }

    @Override
    public boolean isStrict() {
        return this.requirements.size() == 1;
    }
}

