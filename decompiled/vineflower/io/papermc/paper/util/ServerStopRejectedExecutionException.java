package io.papermc.paper.util;

import java.util.concurrent.RejectedExecutionException;

public class ServerStopRejectedExecutionException extends RejectedExecutionException {
   public ServerStopRejectedExecutionException() {
   }

   public ServerStopRejectedExecutionException(String message) {
      super(message);
   }

   public ServerStopRejectedExecutionException(String message, Throwable cause) {
      super(message, cause);
   }

   public ServerStopRejectedExecutionException(Throwable cause) {
      super(cause);
   }
}
