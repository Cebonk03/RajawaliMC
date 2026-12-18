// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Iterator;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.schemas.Schema;
import java.util.List;

public class AttributeIdPrefixFix extends AttributesRenameFix
{
    private static final List<String> PREFIXES;
    
    public AttributeIdPrefixFix(final Schema outputSchema) {
        super(outputSchema, "AttributeIdPrefixFix", AttributeIdPrefixFix::replaceId);
    }
    
    private static String replaceId(final String id) {
        final String string = NamespacedSchema.ensureNamespaced(id);
        for (final String string2 : AttributeIdPrefixFix.PREFIXES) {
            final String string3 = NamespacedSchema.ensureNamespaced(string2);
            if (string.startsWith(string3)) {
                return "minecraft:" + string.substring(string3.length());
            }
        }
        return id;
    }
    
    static {
        PREFIXES = List.of("generic.", "horse.", "player.", "zombie.");
    }
}
