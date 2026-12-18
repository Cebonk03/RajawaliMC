// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.attributes.ConverterAbstractAttributesRename;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;

public final class V4055
{
    private static final int VERSION = 4055;
    private static final Prefix[] PREFIXES_TO_REMOVE;
    
    public static void register() {
        ConverterAbstractAttributesRename.register(4055, input -> {
            final String namespacedInput = NamespaceUtil.correctNamespace(input);
            final Prefix[] prefixes_TO_REMOVE = V4055.PREFIXES_TO_REMOVE;
            final int length = prefixes_TO_REMOVE.length;
            int i = 0;
            while (i < length) {
                final Prefix prefix = prefixes_TO_REMOVE[i];
                if (!namespacedInput.startsWith(prefix.namespaced())) {
                    ++i;
                }
                else {
                    return "minecraft:".concat(namespacedInput.substring(prefix.namespaced().length()));
                }
            }
            return null;
        });
    }
    
    private V4055() {
    }
    
    static {
        PREFIXES_TO_REMOVE = new Prefix[] { new Prefix("generic."), new Prefix("horse."), new Prefix("player."), new Prefix("zombie.") };
    }
    
    record Prefix(String raw, String namespaced) {
        public Prefix(final String raw) {
            this(raw, NamespaceUtil.correctNamespace(raw));
        }
    }
}
