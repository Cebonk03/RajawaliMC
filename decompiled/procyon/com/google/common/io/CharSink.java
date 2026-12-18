// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.io;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Iterator;
import com.google.common.base.StandardSystemProperty;
import java.util.stream.Stream;
import com.google.common.base.Preconditions;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;

@J2ktIncompatible
@GwtIncompatible
public abstract class CharSink
{
    protected CharSink() {
    }
    
    public abstract Writer openStream() throws IOException;
    
    public Writer openBufferedStream() throws IOException {
        final Writer writer = this.openStream();
        return (writer instanceof BufferedWriter) ? writer : new BufferedWriter(writer);
    }
    
    public void write(final CharSequence charSequence) throws IOException {
        Preconditions.checkNotNull(charSequence);
        try (final Writer out = this.openStream()) {
            out.append(charSequence);
        }
    }
    
    public void writeLines(final Iterable<? extends CharSequence> lines) throws IOException {
        this.writeLines(lines, System.getProperty("line.separator"));
    }
    
    public void writeLines(final Iterable<? extends CharSequence> lines, final String lineSeparator) throws IOException {
        this.writeLines(lines.iterator(), lineSeparator);
    }
    
    public void writeLines(final Stream<? extends CharSequence> lines) throws IOException {
        this.writeLines(lines, StandardSystemProperty.LINE_SEPARATOR.value());
    }
    
    public void writeLines(final Stream<? extends CharSequence> lines, final String lineSeparator) throws IOException {
        this.writeLines(lines.iterator(), lineSeparator);
    }
    
    private void writeLines(final Iterator<? extends CharSequence> lines, final String lineSeparator) throws IOException {
        Preconditions.checkNotNull(lineSeparator);
        try (final Writer out = this.openBufferedStream()) {
            while (lines.hasNext()) {
                out.append((CharSequence)lines.next()).append((CharSequence)lineSeparator);
            }
        }
    }
    
    @CanIgnoreReturnValue
    public long writeFrom(final Readable readable) throws IOException {
        Preconditions.checkNotNull(readable);
        try (final Writer out = this.openStream()) {
            return CharStreams.copy(readable, (Appendable)out);
        }
    }
}
