// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.reader;

import java.util.regex.Pattern;
import org.jline.utils.AttributedString;

public interface Highlighter
{
    AttributedString highlight(final LineReader p0, final String p1);
    
    void setErrorPattern(final Pattern p0);
    
    void setErrorIndex(final int p0);
}
