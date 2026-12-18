package me.lucko.spark.paper.common.sampler.async;

public class JfrParsingException extends RuntimeException {
   public JfrParsingException(String message, Throwable cause) {
      super(message, cause);
   }
}
