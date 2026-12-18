/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.advancement;

import java.util.List;
import net.minecraft.advancements.AdvancementRequirements;
import org.bukkit.advancement.AdvancementRequirement;
import org.bukkit.craftbukkit.advancement.CraftAdvancementRequirement;
import org.jetbrains.annotations.NotNull;

public class CraftAdvancementRequirements
implements org.bukkit.advancement.AdvancementRequirements {
    private final AdvancementRequirements requirements;
    private static transient /* synthetic */ String gmgOHvdlOa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftAdvancementRequirements(AdvancementRequirements requirements) {
        this.requirements = requirements;
    }

    @Override
    @NotNull
    public List<AdvancementRequirement> getRequirements() {
        return this.requirements.requirements().stream().map(requirement -> new CraftAdvancementRequirement((List<String>)requirement)).toList();
    }
}

