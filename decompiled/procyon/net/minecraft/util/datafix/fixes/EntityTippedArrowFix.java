// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import com.mojang.datafixers.schemas.Schema;

public class EntityTippedArrowFix extends SimplestEntityRenameFix
{
    public EntityTippedArrowFix(final Schema outputSchema, final boolean changesType) {
        super("EntityTippedArrowFix", outputSchema, changesType);
    }
    
    @Override
    protected String rename(final String name) {
        return Objects.equals(name, "TippedArrow") ? "Arrow" : name;
    }
}
