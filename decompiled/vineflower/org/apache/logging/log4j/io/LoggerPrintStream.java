package org.apache.logging.log4j.io;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.util.Locale;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.io.internal.InternalPrintStream;
import org.apache.logging.log4j.spi.ExtendedLogger;

public class LoggerPrintStream extends PrintStream {
   private static final String FQCN = LoggerPrintStream.class.getName();
   private final InternalPrintStream psLogger;

   protected LoggerPrintStream(
      final ExtendedLogger logger, final boolean autoFlush, final Charset charset, final String fqcn, final Level level, final Marker marker
   ) throws UnsupportedEncodingException {
      super(new PrintStream(new ByteArrayOutputStream()));
      this.psLogger = new InternalPrintStream(logger, autoFlush, charset, fqcn == null ? FQCN : fqcn, level, marker);
   }

   protected LoggerPrintStream(
      final OutputStream out,
      final boolean autoFlush,
      final Charset charset,
      final ExtendedLogger logger,
      final String fqcn,
      final Level level,
      final Marker marker
   ) throws UnsupportedEncodingException {
      super(new PrintStream(out));
      this.psLogger = new InternalPrintStream(out, autoFlush, charset, logger, fqcn == null ? FQCN : fqcn, level, marker);
   }

   private static Charset ensureNonNull(final Charset charset) {
      return charset == null ? Charset.defaultCharset() : charset;
   }

   public LoggerPrintStream append(final char c) {
      this.psLogger.append(c);
      return this;
   }

   public LoggerPrintStream append(final CharSequence csq) {
      this.psLogger.append(csq);
      return this;
   }

   public LoggerPrintStream append(final CharSequence csq, final int start, final int end) {
      this.psLogger.append(csq, start, end);
      return this;
   }

   @Override
   public boolean checkError() {
      return this.psLogger.checkError();
   }

   @Override
   public void close() {
      this.psLogger.close();
   }

   @Override
   public void flush() {
      this.psLogger.flush();
   }

   public LoggerPrintStream format(final Locale l, final String format, final Object... args) {
      this.psLogger.format(l, format, args);
      return this;
   }

   public LoggerPrintStream format(final String format, final Object... args) {
      this.psLogger.format(format, args);
      return this;
   }

   @Override
   public void print(final boolean b) {
      this.psLogger.print(b);
   }

   @Override
   public void print(final char c) {
      this.psLogger.print(c);
   }

   @Override
   public void print(final char[] s) {
      this.psLogger.print(s);
   }

   @Override
   public void print(final double d) {
      this.psLogger.print(d);
   }

   @Override
   public void print(final float f) {
      this.psLogger.print(f);
   }

   @Override
   public void print(final int i) {
      this.psLogger.print(i);
   }

   @Override
   public void print(final long l) {
      this.psLogger.print(l);
   }

   @Override
   public void print(final Object obj) {
      this.psLogger.print(obj);
   }

   @Override
   public void print(final String s) {
      this.psLogger.print(s);
   }

   public LoggerPrintStream printf(final Locale l, final String format, final Object... args) {
      this.psLogger.printf(l, format, args);
      return this;
   }

   public LoggerPrintStream printf(final String format, final Object... args) {
      this.psLogger.printf(format, args);
      return this;
   }

   @Override
   public void println() {
      this.psLogger.println();
   }

   @Override
   public void println(final boolean x) {
      this.psLogger.println(x);
   }

   @Override
   public void println(final char x) {
      this.psLogger.println(x);
   }

   @Override
   public void println(final char[] x) {
      this.psLogger.println(x);
   }

   @Override
   public void println(final double x) {
      this.psLogger.println(x);
   }

   @Override
   public void println(final float x) {
      this.psLogger.println(x);
   }

   @Override
   public void println(final int x) {
      this.psLogger.println(x);
   }

   @Override
   public void println(final long x) {
      this.psLogger.println(x);
   }

   @Override
   public void println(final Object x) {
      this.psLogger.println(x);
   }

   @Override
   public void println(final String x) {
      this.psLogger.println(x);
   }

   @Override
   public String toString() {
      return LoggerPrintStream.class.getSimpleName() + this.psLogger.toString();
   }

   @Override
   public void write(final byte[] b) throws IOException {
      this.psLogger.write(b);
   }

   @Override
   public void write(final byte[] b, final int off, final int len) {
      this.psLogger.write(b, off, len);
   }

   @Override
   public void write(final int b) {
      this.psLogger.write(b);
   }
}
