// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.advancement;

import org.jetbrains.annotations.NotNull;
import org.bukkit.advancement.AdvancementRequirement;
import java.util.List;
import org.bukkit.advancement.AdvancementRequirements;

public class CraftAdvancementRequirements implements AdvancementRequirements
{
    private final net.minecraft.advancements.AdvancementRequirements requirements;
    
    public CraftAdvancementRequirements(final net.minecraft.advancements.AdvancementRequirements requirements) {
        this.requirements = requirements;
    }
    
    @NotNull
    @Override
    public List<AdvancementRequirement> getRequirements() {
        return this.requirements.requirements().stream().map(requirement -> new CraftAdvancementRequirement(requirement)).toList();
    }
}
