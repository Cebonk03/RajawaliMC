/*
 * Decompiled with CFR 0.152.
 */
package org.jline.reader;

import java.util.regex.Pattern;
import org.jline.reader.LineReader;
import org.jline.utils.AttributedString;

public interface Highlighter {
    public AttributedString highlight(LineReader var1, String var2);

    public void setErrorPattern(Pattern var1);

    public void setErrorIndex(int var1);
}

