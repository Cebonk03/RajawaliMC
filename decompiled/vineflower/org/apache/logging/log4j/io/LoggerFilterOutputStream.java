package org.apache.logging.log4j.io;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.io.internal.InternalFilterOutputStream;
import org.apache.logging.log4j.spi.ExtendedLogger;

public class LoggerFilterOutputStream extends FilterOutputStream {
   private static final String FQCN = LoggerFilterOutputStream.class.getName();
   private final InternalFilterOutputStream logger;

   protected LoggerFilterOutputStream(
      final OutputStream out, final Charset charset, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker
   ) {
      super(out);
      this.logger = new InternalFilterOutputStream(out, charset, logger, fqcn == null ? FQCN : fqcn, level, marker);
   }

   @Override
   public void close() throws IOException {
      this.logger.close();
   }

   @Override
   public void flush() throws IOException {
      this.logger.flush();
   }

   @Override
   public String toString() {
      return LoggerFilterOutputStream.class.getSimpleName() + this.logger.toString();
   }

   @Override
   public void write(final byte[] b) throws IOException {
      this.logger.write(b);
   }

   @Override
   public void write(final byte[] b, final int off, final int len) throws IOException {
      this.logger.write(b, off, len);
   }

   @Override
   public void write(final int b) throws IOException {
      this.logger.write(b);
   }
}
