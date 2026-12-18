// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class NamespaceChecker
{
    private static final String[] QUICK_INVALID_NAMESPACES;
    
    public static void validateNameSpaceForClassloading(@NotNull final String name) throws ClassNotFoundException {
        if (!isValidNameSpace(name)) {
            throw new ClassNotFoundException(name);
        }
    }
    
    public static boolean isValidNameSpace(@NotNull final String name) {
        for (final String string : NamespaceChecker.QUICK_INVALID_NAMESPACES) {
            if (name.startsWith(string)) {
                return false;
            }
        }
        return true;
    }
    
    static {
        QUICK_INVALID_NAMESPACES = new String[] { "net.minecraft.", "org.bukkit.", "io.papermc.paper.", "com.destroystokoyo.paper." };
    }
}
