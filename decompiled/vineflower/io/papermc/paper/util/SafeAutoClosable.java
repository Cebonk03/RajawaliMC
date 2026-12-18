package io.papermc.paper.util;

public interface SafeAutoClosable extends AutoCloseable {
   @Override
   void close();
}
