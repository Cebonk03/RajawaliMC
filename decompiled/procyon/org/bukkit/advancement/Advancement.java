// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.advancement;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import io.papermc.paper.advancement.AdvancementDisplay;
import org.jetbrains.annotations.NotNull;
import java.util.Collection;
import org.bukkit.Keyed;

public interface Advancement extends Keyed
{
    @NotNull
    Collection<String> getCriteria();
    
    @NotNull
    AdvancementRequirements getRequirements();
    
    @Nullable
    AdvancementDisplay getDisplay();
    
    @NotNull
    Component displayName();
    
    @Nullable
    Advancement getParent();
    
    @NotNull
    Collection<Advancement> getChildren();
    
    @NotNull
    Advancement getRoot();
}
