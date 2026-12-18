// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class EntityElderGuardianSplitFix extends SimpleEntityRenameFix
{
    public EntityElderGuardianSplitFix(final Schema outputSchema, final boolean changesType) {
        super("EntityElderGuardianSplitFix", outputSchema, changesType);
    }
    
    @Override
    protected Pair<String, Dynamic<?>> getNewNameAndTag(final String name, final Dynamic<?> tag) {
        return Pair.of((Objects.equals(name, "Guardian") && tag.get("Elder").asBoolean(false)) ? "ElderGuardian" : name, tag);
    }
}
