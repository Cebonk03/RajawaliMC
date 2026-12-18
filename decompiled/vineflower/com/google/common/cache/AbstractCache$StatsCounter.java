package com.google.common.cache;

public interface AbstractCache$StatsCounter {
   void recordHits(int count);

   void recordMisses(int count);

   void recordLoadSuccess(long loadTime);

   void recordLoadException(long loadTime);

   void recordEviction();

   CacheStats snapshot();
}
