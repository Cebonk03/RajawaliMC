package io.netty.channel.unix;

import java.io.IOException;

public final class Errors$NativeIoException extends IOException {
   private static final long serialVersionUID = 8222160204268655526L;
   private final int expectedErr;
   private final boolean fillInStackTrace;

   public Errors$NativeIoException(String method, int expectedErr) {
      this(method, expectedErr, true);
   }

   public Errors$NativeIoException(String method, int expectedErr, boolean fillInStackTrace) {
      super(method + "(..) failed with error(" + expectedErr + "): " + Errors.access$000(-expectedErr));
      this.expectedErr = expectedErr;
      this.fillInStackTrace = fillInStackTrace;
   }

   public int expectedErr() {
      return this.expectedErr;
   }

   @Override
   public synchronized Throwable fillInStackTrace() {
      return this.fillInStackTrace ? super.fillInStackTrace() : this;
   }
}
