// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.io;

import java.util.Iterator;
import java.util.function.Consumer;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;
import com.google.common.collect.ImmutableList;
import java.io.Writer;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.base.Preconditions;
import com.google.common.base.Optional;
import java.io.UncheckedIOException;
import com.google.errorprone.annotations.MustBeClosed;
import java.io.Closeable;
import java.util.stream.Stream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.Charset;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;

@J2ktIncompatible
@GwtIncompatible
public abstract class CharSource
{
    protected CharSource() {
    }
    
    public ByteSource asByteSource(final Charset charset) {
        return (ByteSource)new CharSource.AsByteSource(this, charset);
    }
    
    public abstract Reader openStream() throws IOException;
    
    public BufferedReader openBufferedStream() throws IOException {
        final Reader reader = this.openStream();
        return (BufferedReader)((reader instanceof BufferedReader) ? reader : new BufferedReader(reader));
    }
    
    @MustBeClosed
    public Stream<String> lines() throws IOException {
        final BufferedReader reader = this.openBufferedStream();
        return reader.lines().onClose(() -> closeUnchecked(reader));
    }
    
    @IgnoreJRERequirement
    private static void closeUnchecked(final Closeable closeable) {
        try {
            closeable.close();
        }
        catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
    
    public Optional<Long> lengthIfKnown() {
        return Optional.absent();
    }
    
    public long length() throws IOException {
        final Optional<Long> lengthIfKnown = this.lengthIfKnown();
        if (lengthIfKnown.isPresent()) {
            return lengthIfKnown.get();
        }
        final Closer closer = Closer.create();
        try {
            final Reader reader = closer.register(this.openStream());
            return countBySkipping(reader);
        }
        catch (final Throwable e) {
            throw closer.rethrow(e);
        }
        finally {
            closer.close();
        }
    }
    
    private static long countBySkipping(final Reader reader) throws IOException {
        long count = 0L;
        long read;
        while ((read = reader.skip(Long.MAX_VALUE)) != 0L) {
            count += read;
        }
        return count;
    }
    
    @CanIgnoreReturnValue
    public long copyTo(final Appendable appendable) throws IOException {
        Preconditions.checkNotNull(appendable);
        final Closer closer = Closer.create();
        try {
            final Reader reader = closer.register(this.openStream());
            return CharStreams.copy((Readable)reader, appendable);
        }
        catch (final Throwable e) {
            throw closer.rethrow(e);
        }
        finally {
            closer.close();
        }
    }
    
    @CanIgnoreReturnValue
    public long copyTo(final CharSink sink) throws IOException {
        Preconditions.checkNotNull(sink);
        final Closer closer = Closer.create();
        try {
            final Reader reader = closer.register(this.openStream());
            final Writer writer = closer.register(sink.openStream());
            return CharStreams.copy((Readable)reader, (Appendable)writer);
        }
        catch (final Throwable e) {
            throw closer.rethrow(e);
        }
        finally {
            closer.close();
        }
    }
    
    public String read() throws IOException {
        final Closer closer = Closer.create();
        try {
            final Reader reader = closer.register(this.openStream());
            return CharStreams.toString((Readable)reader);
        }
        catch (final Throwable e) {
            throw closer.rethrow(e);
        }
        finally {
            closer.close();
        }
    }
    
    public String readFirstLine() throws IOException {
        final Closer closer = Closer.create();
        try {
            final BufferedReader reader = closer.register(this.openBufferedStream());
            return reader.readLine();
        }
        catch (final Throwable e) {
            throw closer.rethrow(e);
        }
        finally {
            closer.close();
        }
    }
    
    public ImmutableList<String> readLines() throws IOException {
        final Closer closer = Closer.create();
        try {
            final BufferedReader reader = closer.register(this.openBufferedStream());
            final List<String> result = new ArrayList<String>();
            String line;
            while ((line = reader.readLine()) != null) {
                result.add(line);
            }
            return ImmutableList.copyOf((Collection<? extends String>)result);
        }
        catch (final Throwable e) {
            throw closer.rethrow(e);
        }
        finally {
            closer.close();
        }
    }
    
    @CanIgnoreReturnValue
    @ParametricNullness
    public <T> T readLines(final LineProcessor<T> processor) throws IOException {
        Preconditions.checkNotNull(processor);
        final Closer closer = Closer.create();
        try {
            final Reader reader = closer.register(this.openStream());
            return (T)CharStreams.readLines((Readable)reader, (LineProcessor)processor);
        }
        catch (final Throwable e) {
            throw closer.rethrow(e);
        }
        finally {
            closer.close();
        }
    }
    
    public void forEachLine(final Consumer<? super String> action) throws IOException {
        try (final Stream<String> lines = this.lines()) {
            lines.forEachOrdered(action);
        }
        catch (final UncheckedIOException e) {
            throw e.getCause();
        }
    }
    
    public boolean isEmpty() throws IOException {
        final Optional<Long> lengthIfKnown = this.lengthIfKnown();
        if (lengthIfKnown.isPresent()) {
            return lengthIfKnown.get() == 0L;
        }
        final Closer closer = Closer.create();
        try {
            final Reader reader = closer.register(this.openStream());
            return reader.read() == -1;
        }
        catch (final Throwable e) {
            throw closer.rethrow(e);
        }
        finally {
            closer.close();
        }
    }
    
    public static CharSource concat(final Iterable<? extends CharSource> sources) {
        return (CharSource)new CharSource.ConcatenatedCharSource((Iterable)sources);
    }
    
    public static CharSource concat(final Iterator<? extends CharSource> sources) {
        return concat((Iterable<? extends CharSource>)ImmutableList.copyOf((Iterator<?>)sources));
    }
    
    public static CharSource concat(final CharSource... sources) {
        return concat(ImmutableList.copyOf(sources));
    }
    
    public static CharSource wrap(final CharSequence charSequence) {
        return (CharSource)((charSequence instanceof String) ? new CharSource.StringCharSource((String)charSequence) : new CharSource.CharSequenceCharSource(charSequence));
    }
    
    public static CharSource empty() {
        return (CharSource)CharSource.EmptyCharSource.access$000();
    }
}
