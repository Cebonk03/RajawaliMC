// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.advancements;

import net.minecraft.resources.Identifier;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import java.util.function.Consumer;
import net.minecraft.core.HolderLookup;

public interface AdvancementSubProvider
{
    void generate(final HolderLookup.Provider p0, final Consumer<AdvancementHolder> p1);
    
    default AdvancementHolder createPlaceholder(final String location) {
        return Advancement.Builder.advancement().build(Identifier.parse(location));
    }
}
