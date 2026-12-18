// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents;

import java.util.Locale;

public class TranslatableFormatException extends IllegalArgumentException
{
    public TranslatableFormatException(final TranslatableContents contents, final String error) {
        super(String.format(Locale.ROOT, "Error parsing: %s: %s", contents, error));
    }
    
    public TranslatableFormatException(final TranslatableContents component, final int invalidIndex) {
        super(String.format(Locale.ROOT, "Invalid index %d requested for %s", invalidIndex, component));
    }
    
    public TranslatableFormatException(final TranslatableContents contents, final Throwable cause) {
        super(String.format(Locale.ROOT, "Error while parsing: %s", contents), cause);
    }
}
