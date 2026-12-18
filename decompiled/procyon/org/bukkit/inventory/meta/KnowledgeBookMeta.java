// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import java.util.List;

public interface KnowledgeBookMeta extends ItemMeta
{
    boolean hasRecipes();
    
    @NotNull
    List<NamespacedKey> getRecipes();
    
    void setRecipes(@NotNull final List<NamespacedKey> p0);
    
    void addRecipe(@NotNull final NamespacedKey... p0);
    
    @NotNull
    KnowledgeBookMeta clone();
}
