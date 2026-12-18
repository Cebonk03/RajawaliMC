// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class EntityCatSplitFix extends SimpleEntityRenameFix
{
    public EntityCatSplitFix(final Schema outputSchema, final boolean changesType) {
        super("EntityCatSplitFix", outputSchema, changesType);
    }
    
    @Override
    protected Pair<String, Dynamic<?>> getNewNameAndTag(final String name, Dynamic<?> tag) {
        if (Objects.equals("minecraft:ocelot", name)) {
            final int _int = tag.get("CatType").asInt(0);
            if (_int == 0) {
                final String string = tag.get("Owner").asString("");
                final String string2 = tag.get("OwnerUUID").asString("");
                if (!string.isEmpty() || !string2.isEmpty()) {
                    tag.set("Trusting", tag.createBoolean(true));
                }
            }
            else if (_int > 0 && _int < 4) {
                tag = tag.set("CatType", tag.createInt(_int));
                tag = tag.set("OwnerUUID", tag.createString(tag.get("OwnerUUID").asString("")));
                return Pair.of("minecraft:cat", tag);
            }
        }
        return Pair.of(name, tag);
    }
}
