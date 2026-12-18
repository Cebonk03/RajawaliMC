// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.advancement;

import org.jetbrains.annotations.NotNull;
import java.util.Collections;
import java.util.List;
import org.bukkit.advancement.AdvancementRequirement;

public class CraftAdvancementRequirement implements AdvancementRequirement
{
    private final List<String> requirements;
    
    public CraftAdvancementRequirement(final List<String> list) {
        this.requirements = list;
    }
    
    @NotNull
    @Override
    public List<String> getRequiredCriteria() {
        return Collections.unmodifiableList((List<? extends String>)this.requirements);
    }
    
    @Override
    public boolean isStrict() {
        return this.requirements.size() == 1;
    }
}
