// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util;

import java.util.Iterator;
import com.google.common.base.Preconditions;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;

public class StringUtil
{
    @NotNull
    public static <T extends Collection<? super String>> T copyPartialMatches(@NotNull final String token, @NotNull final Iterable<String> originals, @NotNull final T collection) throws UnsupportedOperationException, IllegalArgumentException {
        Preconditions.checkArgument(token != null, (Object)"Search token cannot be null");
        Preconditions.checkArgument(collection != null, (Object)"Collection cannot be null");
        Preconditions.checkArgument(originals != null, (Object)"Originals cannot be null");
        for (final String string : originals) {
            if (startsWithIgnoreCase(string, token)) {
                ((Collection<String>)collection).add(string);
            }
        }
        return collection;
    }
    
    public static boolean startsWithIgnoreCase(@NotNull final String string, @NotNull final String prefix) throws IllegalArgumentException, NullPointerException {
        Preconditions.checkArgument(string != null, (Object)"Cannot check a null string for a match");
        return string.length() >= prefix.length() && string.regionMatches(true, 0, prefix, 0, prefix.length());
    }
}
