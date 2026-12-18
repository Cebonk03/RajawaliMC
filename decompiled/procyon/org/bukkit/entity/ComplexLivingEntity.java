// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import java.util.Set;

public interface ComplexLivingEntity extends LivingEntity
{
    @NotNull
    Set<ComplexEntityPart> getParts();
}
