// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.advancement;

import org.jetbrains.annotations.NotNull;
import java.util.List;

public interface AdvancementRequirement
{
    @NotNull
    List<String> getRequiredCriteria();
    
    boolean isStrict();
}
