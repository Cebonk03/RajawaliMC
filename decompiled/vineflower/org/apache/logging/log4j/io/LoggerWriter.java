package org.apache.logging.log4j.io;

import java.io.IOException;
import java.io.Writer;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.io.internal.InternalWriter;
import org.apache.logging.log4j.spi.ExtendedLogger;

public class LoggerWriter extends Writer {
   private static final String FQCN = LoggerWriter.class.getName();
   private final InternalWriter writer;

   protected LoggerWriter(final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) {
      this.writer = new InternalWriter(logger, fqcn == null ? FQCN : fqcn, level, marker);
   }

   @Override
   public void close() throws IOException {
      this.writer.close();
   }

   @Override
   public void flush() throws IOException {
   }

   @Override
   public String toString() {
      return this.getClass().getSimpleName() + "[fqcn=" + this.writer.toString();
   }

   @Override
   public void write(final char[] cbuf) throws IOException {
      this.writer.write(cbuf);
   }

   @Override
   public void write(final char[] cbuf, final int off, final int len) throws IOException {
      this.writer.write(cbuf, off, len);
   }

   @Override
   public void write(final int c) throws IOException {
      this.writer.write(c);
   }

   @Override
   public void write(final String str) throws IOException {
      this.writer.write(str);
   }

   @Override
   public void write(final String str, final int off, final int len) throws IOException {
      this.writer.write(str, off, len);
   }
}
