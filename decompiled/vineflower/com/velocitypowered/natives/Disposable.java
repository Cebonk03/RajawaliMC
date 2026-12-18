package com.velocitypowered.natives;

import java.io.Closeable;

public interface Disposable extends Closeable {
   @Override
   void close();
}
