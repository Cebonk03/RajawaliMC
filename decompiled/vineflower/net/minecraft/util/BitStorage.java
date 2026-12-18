package net.minecraft.util;

import ca.spottedleaf.moonrise.patches.block_counting.BlockCountingBitStorage;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import java.util.function.IntConsumer;

public interface BitStorage extends BlockCountingBitStorage {
   int getAndSet(int var1, int var2);

   void set(int var1, int var2);

   int get(int var1);

   long[] getRaw();

   int getSize();

   int getBits();

   void getAll(IntConsumer var1);

   void unpack(int[] var1);

   BitStorage copy();

   @Override
   default Int2ObjectOpenHashMap<ShortArrayList> moonrise$countEntries() {
      Int2ObjectOpenHashMap<ShortArrayList> ret = new Int2ObjectOpenHashMap<>();
      int size = this.getSize();

      for (int index = 0; index < size; index++) {
         int paletteIdx = this.get(index);
         ret.computeIfAbsent(paletteIdx, key -> new ShortArrayList()).add((short)index);
      }

      return ret;
   }
}
