package ca.spottedleaf.concurrentutil.map;

import ca.spottedleaf.concurrentutil.function.BiLong1Function;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import ca.spottedleaf.concurrentutil.util.HashUtil;
import ca.spottedleaf.concurrentutil.util.IntegerUtil;
import ca.spottedleaf.concurrentutil.util.ThrowUtil;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.PrimitiveIterator.OfLong;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.LongConsumer;
import java.util.function.LongFunction;
import java.util.function.Predicate;

public class ConcurrentLong2ReferenceChainedHashTable<V> implements Iterable<ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>> {
   private static final ConcurrentLong2ReferenceChainedHashTable.TableEntry<?> RESIZE_NODE = new ConcurrentLong2ReferenceChainedHashTable.TableEntry(0L, null);
   protected static final int DEFAULT_CAPACITY = 16;
   protected static final float DEFAULT_LOAD_FACTOR = 0.75F;
   protected static final int MAXIMUM_CAPACITY = 1073741824;
   protected final AtomicLong size = new AtomicLong();
   protected final float loadFactor;
   protected volatile ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table;
   protected volatile ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] nextTable;
   protected static final int THRESHOLD_NO_RESIZE = -1;
   protected static final int THRESHOLD_RESIZING = -2;
   protected volatile int threshold;
   protected static final VarHandle THRESHOLD_HANDLE = ConcurrentUtil.getVarHandle(ConcurrentLong2ReferenceChainedHashTable.class, "threshold", int.class);
   protected ConcurrentLong2ReferenceChainedHashTable.Values<V> values;
   protected ConcurrentLong2ReferenceChainedHashTable.EntrySet<V> entrySet;

   protected final int getThresholdAcquire() {
      return (int)THRESHOLD_HANDLE.getAcquire((ConcurrentLong2ReferenceChainedHashTable)this);
   }

   protected final int getThresholdVolatile() {
      return (int)THRESHOLD_HANDLE.getVolatile((ConcurrentLong2ReferenceChainedHashTable)this);
   }

   protected final void setThresholdPlain(final int threshold) {
      THRESHOLD_HANDLE.set((ConcurrentLong2ReferenceChainedHashTable)this, (int)threshold);
   }

   protected final void setThresholdRelease(final int threshold) {
      THRESHOLD_HANDLE.setRelease((ConcurrentLong2ReferenceChainedHashTable)this, (int)threshold);
   }

   protected final void setThresholdVolatile(final int threshold) {
      THRESHOLD_HANDLE.setVolatile((ConcurrentLong2ReferenceChainedHashTable)this, (int)threshold);
   }

   protected final int compareExchangeThresholdVolatile(final int expect, final int update) {
      return (int)THRESHOLD_HANDLE.compareAndExchange((ConcurrentLong2ReferenceChainedHashTable)this, (int)expect, (int)update);
   }

   public ConcurrentLong2ReferenceChainedHashTable() {
      this(16, 0.75F);
   }

   protected static int getTargetThreshold(final int capacity, final float loadFactor) {
      double ret = (double)capacity * loadFactor;
      return !Double.isInfinite(ret) && !(ret >= 2.147483646E9) ? (int)Math.ceil(ret) : -1;
   }

   protected static int getCapacityFor(final int capacity) {
      if (capacity <= 0) {
         throw new IllegalArgumentException("Invalid capacity: " + capacity);
      } else {
         return capacity >= 1073741824 ? 1073741824 : IntegerUtil.roundCeilLog2(capacity);
      }
   }

   protected ConcurrentLong2ReferenceChainedHashTable(final int capacity, final float loadFactor) {
      int tableSize = getCapacityFor(capacity);
      if (!(loadFactor <= 0.0) && Float.isFinite(loadFactor)) {
         if (tableSize == 1073741824) {
            this.setThresholdPlain(-1);
         } else {
            this.setThresholdPlain(getTargetThreshold(tableSize, loadFactor));
         }

         this.loadFactor = loadFactor;
         this.nextTable = this.table = new ConcurrentLong2ReferenceChainedHashTable.TableEntry[tableSize];
      } else {
         throw new IllegalArgumentException("Invalid load factor: " + loadFactor);
      }
   }

   public static <V> ConcurrentLong2ReferenceChainedHashTable<V> createWithCapacity(final int capacity) {
      return createWithCapacity(capacity, 0.75F);
   }

   public static <V> ConcurrentLong2ReferenceChainedHashTable<V> createWithCapacity(final int capacity, final float loadFactor) {
      return new ConcurrentLong2ReferenceChainedHashTable<>(capacity, loadFactor);
   }

   public static <V> ConcurrentLong2ReferenceChainedHashTable<V> createWithExpected(final int expected) {
      return createWithExpected(expected, 0.75F);
   }

   public static <V> ConcurrentLong2ReferenceChainedHashTable<V> createWithExpected(final int expected, final float loadFactor) {
      double capacity = Math.ceil((double)expected / loadFactor);
      if (!Double.isFinite(capacity)) {
         throw new IllegalArgumentException("Invalid load factor");
      }

      if (capacity > 2.147483647E9) {
         capacity = 2.147483647E9;
      }

      return createWithCapacity((int)capacity, loadFactor);
   }

   protected static int getHash(final long key) {
      return (int)HashUtil.mix(key);
   }

   public final float getLoadFactor() {
      return this.loadFactor;
   }

   protected static <V> ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> getAtIndexAcquire(
      final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table, final int index
   ) {
      return (ConcurrentLong2ReferenceChainedHashTable.TableEntry)ConcurrentLong2ReferenceChainedHashTable.TableEntry.TABLE_ENTRY_ARRAY_HANDLE
         .getAcquire((ConcurrentLong2ReferenceChainedHashTable.TableEntry[])table, (int)index);
   }

   protected static <V> void setAtIndexRelease(
      final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table, final int index, final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> value
   ) {
      ConcurrentLong2ReferenceChainedHashTable.TableEntry.TABLE_ENTRY_ARRAY_HANDLE
         .setRelease((ConcurrentLong2ReferenceChainedHashTable.TableEntry[])table, (int)index, (ConcurrentLong2ReferenceChainedHashTable.TableEntry)value);
   }

   protected static <V> void setAtIndexVolatile(
      final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table, final int index, final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> value
   ) {
      ConcurrentLong2ReferenceChainedHashTable.TableEntry.TABLE_ENTRY_ARRAY_HANDLE
         .setVolatile((ConcurrentLong2ReferenceChainedHashTable.TableEntry[])table, (int)index, (ConcurrentLong2ReferenceChainedHashTable.TableEntry)value);
   }

   protected static <V> ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> compareAndExchangeAtIndexVolatile(
      final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table,
      final int index,
      final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> expect,
      final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> update
   ) {
      return (ConcurrentLong2ReferenceChainedHashTable.TableEntry)ConcurrentLong2ReferenceChainedHashTable.TableEntry.TABLE_ENTRY_ARRAY_HANDLE
         .compareAndExchange(
            (ConcurrentLong2ReferenceChainedHashTable.TableEntry[])table,
            (int)index,
            (ConcurrentLong2ReferenceChainedHashTable.TableEntry)expect,
            (ConcurrentLong2ReferenceChainedHashTable.TableEntry)update
         );
   }

   protected ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] fetchNewTable(final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] expectedCurr) {
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] candidate = this.nextTable;
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] current = this.table;
      return expectedCurr == current ? candidate : current;
   }

   protected final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> getNode(final long key) {
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      while (true) {
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, hash & table.length - 1);
         if (node == null) {
            return node;
         }

         if (node != RESIZE_NODE) {
            while (node != null) {
               if (node.key == key) {
                  return node;
               }

               node = node.getNextVolatile();
            }

            return node;
         }

         table = this.fetchNewTable(table);
      }
   }

   public V get(final long key) {
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = this.getNode(key);
      return node == null ? null : node.getValueVolatile();
   }

   public V getOrDefault(final long key, final V defaultValue) {
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = this.getNode(key);
      if (node == null) {
         return defaultValue;
      }

      V ret = node.getValueVolatile();
      return ret == null ? defaultValue : ret;
   }

   public boolean containsKey(final long key) {
      return this.get(key) != null;
   }

   public boolean containsValue(final V value) {
      Objects.requireNonNull(value, "Value cannot be null");
      ConcurrentLong2ReferenceChainedHashTable.NodeIterator<V> iterator = new ConcurrentLong2ReferenceChainedHashTable.NodeIterator<>(this);

      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node;
      while ((node = iterator.findNext()) != null) {
         if (node.getValueAcquire() == value) {
            return true;
         }
      }

      return false;
   }

   public int size() {
      long ret = this.size.get();
      if (ret < 0L) {
         return 0;
      } else {
         return ret > 2147483647L ? Integer.MAX_VALUE : (int)ret;
      }
   }

   public boolean isEmpty() {
      return this.size.get() <= 0L;
   }

   protected final void addSize(final long count) {
      long sum = this.size.addAndGet(count);
      int threshold = this.getThresholdAcquire();
      if (threshold >= 0L) {
         if (sum >= threshold) {
            if (threshold == this.compareExchangeThresholdVolatile(threshold, -2)) {
               this.resize(sum);
            }
         }
      }
   }

   private void resize(final long sum) {
      double targetD = (double)sum / this.loadFactor + 1.0;
      int capacity;
      if (targetD >= 1.0737418E9F) {
         capacity = 1073741824;
      } else {
         capacity = (int)Math.ceil(targetD);
         capacity = IntegerUtil.roundCeilLog2(capacity);
         capacity = Math.min(capacity, 1073741824);
      }

      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] newTable = new ConcurrentLong2ReferenceChainedHashTable.TableEntry[capacity];
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] oldTable = this.table;
      this.nextTable = newTable;
      int capOldShift = IntegerUtil.floorLog2(oldTable.length);
      int capDiffShift = IntegerUtil.floorLog2(capacity) - capOldShift;
      if (capDiffShift == 0) {
         throw new IllegalStateException("Resizing to same size");
      }

      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] work = new ConcurrentLong2ReferenceChainedHashTable.TableEntry[1 << capDiffShift];
      int i = 0;

      for (int len = oldTable.length; i < len; i++) {
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> binNode = getAtIndexAcquire(oldTable, i);

         while (
            binNode != null
               || null != (binNode = compareAndExchangeAtIndexVolatile(oldTable, i, null, (ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>)RESIZE_NODE))
         ) {
            synchronized (binNode) {
               if (binNode == (binNode = getAtIndexAcquire(oldTable, i))) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> next = binNode.getNextPlain();
                  if (next == null) {
                     newTable[getHash(binNode.key) & capacity - 1] = binNode;
                  } else {
                     Arrays.fill(work, null);

                     for (ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> curr = binNode; curr != null; curr = curr.getNextPlain()) {
                        int newTableIdx = getHash(curr.key) & capacity - 1;
                        int workIdx = newTableIdx >>> capOldShift;
                        ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> replace = new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(
                           curr.key, curr.getValuePlain()
                        );
                        ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> workNode = work[workIdx];
                        work[workIdx] = replace;
                        if (workNode == null) {
                           newTable[newTableIdx] = replace;
                        } else {
                           workNode.setNextPlain(replace);
                        }
                     }
                  }

                  setAtIndexRelease(oldTable, i, (ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>)RESIZE_NODE);
                  break;
               }
            }
         }
      }

      if (capacity == 1073741824) {
         i = -1;
      } else {
         i = getTargetThreshold(capacity, this.loadFactor);
      }

      this.table = newTable;
      this.setThresholdVolatile(i);
   }

   protected final void subSize(final long count) {
      this.size.getAndAdd(-count);
   }

   public V put(final long key, final V value) {
      Objects.requireNonNull(value, "Value may not be null");
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      label50:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (
            node != null
               || null != (node = compareAndExchangeAtIndexVolatile(table, index, null, new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(key, value)))
         ) {
            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               continue label50;
            }

            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> prev = null;

                  while (node != null) {
                     if (node.key == key) {
                        V ret = node.getValuePlain();
                        node.setValueVolatile(value);
                        return ret;
                     }

                     prev = node;
                     node = node.getNextPlain();
                  }

                  prev.setNextRelease(new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(key, value));
                  break label50;
               }
            }
         }

         this.addSize(1L);
         return null;
      }

      this.addSize(1L);
      return null;
   }

   public V putIfAbsent(final long key, final V value) {
      Objects.requireNonNull(value, "Value may not be null");
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      label56:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (
            node != null
               || null != (node = compareAndExchangeAtIndexVolatile(table, index, null, new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(key, value)))
         ) {
            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               continue label56;
            }

            if (node.key == key) {
               V ret = node.getValueVolatile();
               if (ret != null) {
                  return ret;
               }
            }

            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> prev = null;

                  while (node != null) {
                     if (node.key == key) {
                        return node.getValuePlain();
                     }

                     prev = node;
                     node = node.getNextPlain();
                  }

                  prev.setNextRelease(new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(key, value));
                  break label56;
               }
            }
         }

         this.addSize(1L);
         return null;
      }

      this.addSize(1L);
      return null;
   }

   public V replace(final long key, final V value) {
      Objects.requireNonNull(value, "Value may not be null");
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      label45:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (node != null) {
            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               continue label45;
            }

            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  while (node != null) {
                     if (node.key == key) {
                        V ret = node.getValuePlain();
                        node.setValueVolatile(value);
                        return ret;
                     }

                     node = node.getNextPlain();
                  }

                  return null;
               }
            }
         }

         return null;
      }
   }

   public V replace(final long key, final V expect, final V update) {
      Objects.requireNonNull(expect, "Expect may not be null");
      Objects.requireNonNull(update, "Update may not be null");
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      label51:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (node != null) {
            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               continue label51;
            }

            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  while (node != null) {
                     if (node.key == key) {
                        V ret = node.getValuePlain();
                        if (ret != expect) {
                           return ret;
                        }

                        node.setValueVolatile(update);
                        return ret;
                     }

                     node = node.getNextPlain();
                  }

                  return null;
               }
            }
         }

         return null;
      }
   }

   public V remove(final long key) {
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      boolean removed;
      V ret;
      label53:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (node != null) {
            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               continue label53;
            }

            removed = false;
            ret = null;
            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> prev = null;

                  while (true) {
                     if (node == null) {
                        break label53;
                     }

                     if (node.key == key) {
                        ret = node.getValuePlain();
                        removed = true;
                        if (prev == null) {
                           setAtIndexRelease(table, index, node.getNextPlain());
                        } else {
                           prev.setNextRelease(node.getNextPlain());
                        }
                        break label53;
                     }

                     prev = node;
                     node = node.getNextPlain();
                  }
               }
            }
         }

         return null;
      }

      if (removed) {
         this.subSize(1L);
      }

      return ret;
   }

   public V remove(final long key, final V expect) {
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      boolean removed;
      V ret;
      label55:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (node != null) {
            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               continue label55;
            }

            removed = false;
            ret = null;
            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> prev = null;

                  while (true) {
                     if (node == null) {
                        break label55;
                     }

                     if (node.key == key) {
                        ret = node.getValuePlain();
                        if (ret == expect) {
                           removed = true;
                           if (prev == null) {
                              setAtIndexRelease(table, index, node.getNextPlain());
                           } else {
                              prev.setNextRelease(node.getNextPlain());
                           }
                        }
                        break label55;
                     }

                     prev = node;
                     node = node.getNextPlain();
                  }
               }
            }
         }

         return null;
      }

      if (removed) {
         this.subSize(1L);
      }

      return ret;
   }

   public V removeIf(final long key, final Predicate<? super V> predicate) {
      Objects.requireNonNull(predicate, "Predicate may not be null");
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      boolean removed;
      V ret;
      label55:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (node != null) {
            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               continue label55;
            }

            removed = false;
            ret = null;
            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> prev = null;

                  while (true) {
                     if (node == null) {
                        break label55;
                     }

                     if (node.key == key) {
                        ret = node.getValuePlain();
                        if (predicate.test(ret)) {
                           removed = true;
                           if (prev == null) {
                              setAtIndexRelease(table, index, node.getNextPlain());
                           } else {
                              prev.setNextRelease(node.getNextPlain());
                           }
                        }
                        break label55;
                     }

                     prev = node;
                     node = node.getNextPlain();
                  }
               }
            }
         }

         return null;
      }

      if (removed) {
         this.subSize(1L);
      }

      return ret;
   }

   public V compute(final long key, final BiLong1Function<? super V, ? extends V> function) {
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      V ret;
      boolean removed;
      boolean added;
      label106:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (true) {
            ret = null;
            if (node == null) {
               ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> insert = new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(key, null);
               added = false;
               synchronized (insert) {
                  if (null == (node = compareAndExchangeAtIndexVolatile(table, index, null, insert))) {
                     try {
                        ret = (V)function.apply(key, null);
                     } catch (Throwable throwable) {
                        setAtIndexVolatile(table, index, null);
                        ThrowUtil.throwUnchecked(throwable);
                        return null;
                     }

                     if (ret == null) {
                        setAtIndexVolatile(table, index, null);
                        return ret;
                     }

                     insert.setValueRelease(ret);
                     added = true;
                  }
               }

               if (added) {
                  this.addSize(1L);
                  return ret;
               }
            }

            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               break;
            }

            removed = false;
            added = false;
            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> prev = null;

                  while (node != null) {
                     if (node.key == key) {
                        V old = node.getValuePlain();
                        V computed = (V)function.apply(key, old);
                        if (computed != null) {
                           node.setValueVolatile(computed);
                           return computed;
                        }

                        if (prev == null) {
                           setAtIndexRelease(table, index, node.getNextPlain());
                        } else {
                           prev.setNextRelease(node.getNextPlain());
                        }

                        removed = true;
                        break;
                     }

                     prev = node;
                     node = node.getNextPlain();
                  }

                  if (!removed) {
                     V computed = (V)function.apply(key, null);
                     if (computed != null) {
                        prev.setNextRelease(new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(key, computed));
                        ret = computed;
                        added = true;
                     }
                  }
                  break label106;
               }
            }
         }
      }

      if (removed) {
         this.subSize(1L);
      }

      if (added) {
         this.addSize(1L);
      }

      return ret;
   }

   public V computeIfAbsent(final long key, final LongFunction<? extends V> function) {
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      V ret;
      boolean added;
      label97:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (true) {
            ret = null;
            if (node == null) {
               ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> insert = new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(key, null);
               boolean addedx = false;
               synchronized (insert) {
                  if (null == (node = compareAndExchangeAtIndexVolatile(table, index, null, insert))) {
                     try {
                        ret = (V)function.apply(key);
                     } catch (Throwable throwable) {
                        setAtIndexVolatile(table, index, null);
                        ThrowUtil.throwUnchecked(throwable);
                        return null;
                     }

                     if (ret == null) {
                        setAtIndexVolatile(table, index, null);
                        return null;
                     }

                     insert.setValueRelease(ret);
                     addedx = true;
                  }
               }

               if (addedx) {
                  this.addSize(1L);
                  return ret;
               }
            }

            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               break;
            }

            if (node.key == key) {
               ret = node.getValueVolatile();
               if (ret != null) {
                  return ret;
               }
            }

            added = false;
            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> prev = null;

                  while (node != null) {
                     if (node.key == key) {
                        return node.getValuePlain();
                     }

                     prev = node;
                     node = node.getNextPlain();
                  }

                  V computed = (V)function.apply(key);
                  if (computed != null) {
                     prev.setNextRelease(new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(key, computed));
                     ret = computed;
                     added = true;
                  }
                  break label97;
               }
            }
         }
      }

      if (added) {
         this.addSize(1L);
      }

      return ret;
   }

   public V computeIfPresent(final long key, final BiLong1Function<? super V, ? extends V> function) {
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      boolean removed;
      label61:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (node != null) {
            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               continue label61;
            }

            removed = false;
            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> prev = null;

                  while (true) {
                     if (node == null) {
                        break label61;
                     }

                     if (node.key == key) {
                        V old = node.getValuePlain();
                        V computed = (V)function.apply(key, old);
                        if (computed != null) {
                           node.setValueVolatile(computed);
                           return computed;
                        }

                        if (prev == null) {
                           setAtIndexRelease(table, index, node.getNextPlain());
                        } else {
                           prev.setNextRelease(node.getNextPlain());
                        }

                        removed = true;
                        break label61;
                     }

                     prev = node;
                     node = node.getNextPlain();
                  }
               }
            }
         }

         return null;
      }

      if (removed) {
         this.subSize(1L);
      }

      return null;
   }

   public V merge(final long key, final V def, final BiFunction<? super V, ? super V, ? extends V> function) {
      Objects.requireNonNull(def, "Default value may not be null");
      int hash = getHash(key);
      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.table;

      boolean removed;
      boolean added;
      V ret;
      label73:
      while (true) {
         int index = hash & table.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node = getAtIndexAcquire(table, index);

         while (
            node != null
               || null != (node = compareAndExchangeAtIndexVolatile(table, index, null, new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(key, def)))
         ) {
            if (node == RESIZE_NODE) {
               table = this.fetchNewTable(table);
               continue label73;
            }

            removed = false;
            added = false;
            ret = null;
            synchronized (node) {
               if (node == (node = getAtIndexAcquire(table, index))) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> prev = null;

                  while (node != null) {
                     if (node.key == key) {
                        V old = node.getValuePlain();
                        V computed = (V)function.apply(old, def);
                        if (computed != null) {
                           node.setValueVolatile(computed);
                           return computed;
                        }

                        if (prev == null) {
                           setAtIndexRelease(table, index, node.getNextPlain());
                        } else {
                           prev.setNextRelease(node.getNextPlain());
                        }

                        removed = true;
                        break;
                     }

                     prev = node;
                     node = node.getNextPlain();
                  }

                  if (!removed) {
                     prev.setNextRelease(new ConcurrentLong2ReferenceChainedHashTable.TableEntry<>(key, def));
                     ret = def;
                     added = true;
                  }
                  break label73;
               }
            }
         }

         this.addSize(1L);
         return def;
      }

      if (removed) {
         this.subSize(1L);
      }

      if (added) {
         this.addSize(1L);
      }

      return ret;
   }

   public void clear() {
      ConcurrentLong2ReferenceChainedHashTable.NodeIterator<V> nodeIterator = new ConcurrentLong2ReferenceChainedHashTable.NodeIterator<>(this);

      ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> node;
      while ((node = nodeIterator.findNext()) != null) {
         this.remove(node.key);
      }
   }

   public Iterator<ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>> entryIterator() {
      return new ConcurrentLong2ReferenceChainedHashTable.EntryIterator<>(this);
   }

   @Override
   public final Iterator<ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>> iterator() {
      return this.entryIterator();
   }

   public OfLong keyIterator() {
      return new ConcurrentLong2ReferenceChainedHashTable.KeyIterator<>(this);
   }

   public Iterator<V> valueIterator() {
      return new ConcurrentLong2ReferenceChainedHashTable.ValueIterator<>(this);
   }

   public Collection<V> values() {
      ConcurrentLong2ReferenceChainedHashTable.Values<V> values = this.values;
      return values != null ? values : (this.values = new ConcurrentLong2ReferenceChainedHashTable.Values<>(this));
   }

   public Set<ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>> entrySet() {
      ConcurrentLong2ReferenceChainedHashTable.EntrySet<V> entrySet = this.entrySet;
      return entrySet != null ? entrySet : (this.entrySet = new ConcurrentLong2ReferenceChainedHashTable.EntrySet<>(this));
   }

   protected abstract static class BaseCollection<V, E> implements Collection<E> {
      protected final ConcurrentLong2ReferenceChainedHashTable<V> map;

      protected BaseCollection(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
         this.map = map;
      }

      @Override
      public int size() {
         return this.map.size();
      }

      @Override
      public boolean isEmpty() {
         return this.map.isEmpty();
      }

      @Override
      public void forEach(final Consumer<? super E> action) {
         this.iterator().forEachRemaining(action);
      }

      private List<E> asList() {
         List<E> ret = new ArrayList<>(this.map.size());

         for (E element : this) {
            ret.add(element);
         }

         return ret;
      }

      @Override
      public Object[] toArray() {
         return this.asList().toArray();
      }

      @Override
      public <T> T[] toArray(final T[] a) {
         return (T[])this.asList().toArray(a);
      }

      @Override
      public boolean containsAll(final Collection<?> collection) {
         for (Object value : collection) {
            if (!this.contains(value)) {
               return false;
            }
         }

         return true;
      }

      @Override
      public boolean add(final E value) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean remove(final Object value) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean addAll(final Collection<? extends E> collection) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean removeAll(final Collection<?> collection) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean removeIf(final Predicate<? super E> filter) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean retainAll(final Collection<?> collection) {
         throw new UnsupportedOperationException();
      }

      @Override
      public void clear() {
         throw new UnsupportedOperationException();
      }
   }

   protected abstract static class BaseIteratorImpl<V, T> extends ConcurrentLong2ReferenceChainedHashTable.NodeIterator<V> implements Iterator<T> {
      protected final ConcurrentLong2ReferenceChainedHashTable<V> map;
      protected ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> lastReturned;
      protected ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> nextToReturn;

      protected BaseIteratorImpl(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
         super(map);
         this.map = map;
      }

      @Override
      public final boolean hasNext() {
         return this.nextToReturn != null ? true : (this.nextToReturn = this.findNext()) != null;
      }

      protected final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> nextNode() throws NoSuchElementException {
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> ret = this.nextToReturn;
         if (ret != null) {
            this.lastReturned = ret;
            this.nextToReturn = null;
            return ret;
         } else {
            ret = this.findNext();
            if (ret != null) {
               this.lastReturned = ret;
               return ret;
            } else {
               throw new NoSuchElementException();
            }
         }
      }

      @Override
      public final void remove() {
         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> lastReturned = this.lastReturned;
         if (lastReturned == null) {
            throw new NoSuchElementException();
         }

         this.lastReturned = null;
         this.map.remove(lastReturned.key);
      }

      @Override
      public abstract T next() throws NoSuchElementException;

      @Override
      public abstract void forEachRemaining(final Consumer<? super T> action);
   }

   protected static final class EntryIterator<V>
      extends ConcurrentLong2ReferenceChainedHashTable.BaseIteratorImpl<V, ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>> {
      public EntryIterator(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
         super(map);
      }

      public ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> next() throws NoSuchElementException {
         return this.nextNode();
      }

      @Override
      public void forEachRemaining(final Consumer<? super ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>> action) {
         Objects.requireNonNull(action, "Action may not be null");

         while (this.hasNext()) {
            action.accept(this.next());
         }
      }
   }

   protected static class EntrySet<V>
      extends ConcurrentLong2ReferenceChainedHashTable.BaseCollection<V, ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>>
      implements Set<ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>> {
      protected EntrySet(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
         super(map);
      }

      @Override
      public boolean contains(final Object value) {
         if (!(value instanceof ConcurrentLong2ReferenceChainedHashTable.TableEntry<?> entry)) {
            return false;
         } else {
            V mapped = this.map.get(entry.getKey());
            return mapped != null && mapped == value;
         }
      }

      @Override
      public Iterator<ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>> iterator() {
         return this.map.entryIterator();
      }
   }

   protected static final class KeyIterator<V> extends ConcurrentLong2ReferenceChainedHashTable.BaseIteratorImpl<V, Long> implements OfLong {
      public KeyIterator(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
         super(map);
      }

      @Override
      public Long next() throws NoSuchElementException {
         return this.nextNode().key;
      }

      @Override
      public long nextLong() {
         return this.nextNode().key;
      }

      @Override
      public void forEachRemaining(final Consumer<? super Long> action) {
         Objects.requireNonNull(action, "Action may not be null");
         if (action instanceof LongConsumer longConsumer) {
            this.forEachRemaining(longConsumer);
         } else {
            while (this.hasNext()) {
               action.accept(this.next());
            }
         }
      }

      @Override
      public void forEachRemaining(final LongConsumer action) {
         Objects.requireNonNull(action, "Action may not be null");

         while (this.hasNext()) {
            action.accept(this.nextLong());
         }
      }
   }

   protected static class NodeIterator<V> {
      protected final ConcurrentLong2ReferenceChainedHashTable<V> map;
      protected ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] currentTable;
      protected ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> resizeChain;
      protected ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> last;
      protected int nextBin;
      protected int increment;

      protected NodeIterator(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
         this.map = map;
         this.currentTable = map.table;
         this.increment = 1;
      }

      private ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] pullResizeChain(final int index) {
         ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> resizeChain = this.resizeChain;
         if (resizeChain == null) {
            this.currentTable = null;
            return null;
         }

         ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> prevChain = resizeChain.prev;
         this.resizeChain = prevChain;
         if (prevChain == null) {
            this.currentTable = null;
            return null;
         }

         ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] newTable = prevChain.table;
         int newIdx = index & newTable.length - 1;
         ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> nextPrevChain = prevChain.prev;
         int increment;
         if (nextPrevChain == null) {
            increment = 1;
         } else {
            increment = nextPrevChain.table.length;
         }

         newIdx += increment;
         this.increment = increment;
         this.nextBin = newIdx;
         this.currentTable = newTable;
         return newTable;
      }

      private ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] pushResizeChain(final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table) {
         ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> chain = this.resizeChain;
         if (chain == null) {
            ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] nextTable = this.map.fetchNewTable(table);
            ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> oldChain = new ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<>(
               table, null, null
            );
            ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> currChain = new ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<>(
               nextTable, oldChain, null
            );
            oldChain.next = currChain;
            this.increment = table.length;
            this.resizeChain = currChain;
            this.currentTable = nextTable;
            return nextTable;
         } else {
            ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> currChain = chain.next;
            if (currChain == null) {
               ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] ret = this.map.fetchNewTable(table);
               currChain = new ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<>(ret, chain, null);
               chain.next = currChain;
               this.increment = table.length;
               this.resizeChain = currChain;
               this.currentTable = ret;
               return ret;
            } else {
               this.increment = table.length;
               this.resizeChain = currChain;
               return this.currentTable = currChain.table;
            }
         }
      }

      protected final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> findNext() {
         label42:
         while (true) {
            ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> last = this.last;
            if (last != null) {
               ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> next = last.getNextVolatile();
               if (next != null) {
                  this.last = next;
                  if (next.getValuePlain() == null) {
                     continue;
                  }

                  return next;
               }
            }

            ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table = this.currentTable;
            if (table == null) {
               return null;
            }

            int idx = this.nextBin;
            int increment = this.increment;

            do {
               while (idx < table.length) {
                  ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> entry = ConcurrentLong2ReferenceChainedHashTable.getAtIndexAcquire(table, idx);
                  if (entry == null) {
                     idx += increment;
                  } else {
                     if (entry != ConcurrentLong2ReferenceChainedHashTable.RESIZE_NODE) {
                        this.last = entry;
                        this.nextBin = idx + increment;
                        if (entry.getValuePlain() == null) {
                           continue label42;
                        }

                        return entry;
                     }

                     table = this.pushResizeChain(table);
                     increment = this.increment;
                  }
               }

               table = this.pullResizeChain(idx);
               idx = this.nextBin;
               increment = this.increment;
            } while (table != null);

            this.last = null;
            return null;
         }
      }

      protected static final class ResizeChain<V> {
         public final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table;
         public final ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> prev;
         public ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> next;

         public ResizeChain(
            final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V>[] table,
            final ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> prev,
            final ConcurrentLong2ReferenceChainedHashTable.NodeIterator.ResizeChain<V> next
         ) {
            this.table = table;
            this.prev = prev;
            this.next = next;
         }
      }
   }

   public static final class TableEntry<V> {
      private static final VarHandle TABLE_ENTRY_ARRAY_HANDLE = ConcurrentUtil.getArrayHandle(ConcurrentLong2ReferenceChainedHashTable.TableEntry[].class);
      private final long key;
      private volatile V value;
      private static final VarHandle VALUE_HANDLE = ConcurrentUtil.getVarHandle(
         ConcurrentLong2ReferenceChainedHashTable.TableEntry.class, "value", Object.class
      );
      private volatile ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> next;
      private static final VarHandle NEXT_HANDLE = ConcurrentUtil.getVarHandle(
         ConcurrentLong2ReferenceChainedHashTable.TableEntry.class, "next", ConcurrentLong2ReferenceChainedHashTable.TableEntry.class
      );

      private V getValuePlain() {
         return (V)(Object)VALUE_HANDLE.get((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this);
      }

      private V getValueAcquire() {
         return (V)(Object)VALUE_HANDLE.getAcquire((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this);
      }

      private V getValueVolatile() {
         return (V)(Object)VALUE_HANDLE.getVolatile((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this);
      }

      private void setValuePlain(final V value) {
         VALUE_HANDLE.set((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this, (Object)value);
      }

      private void setValueRelease(final V value) {
         VALUE_HANDLE.setRelease((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this, (Object)value);
      }

      private void setValueVolatile(final V value) {
         VALUE_HANDLE.setVolatile((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this, (Object)value);
      }

      private ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> getNextPlain() {
         return (ConcurrentLong2ReferenceChainedHashTable.TableEntry)NEXT_HANDLE.get((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this);
      }

      private ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> getNextVolatile() {
         return (ConcurrentLong2ReferenceChainedHashTable.TableEntry)NEXT_HANDLE.getVolatile((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this);
      }

      private void setNextPlain(final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> next) {
         NEXT_HANDLE.set((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this, (ConcurrentLong2ReferenceChainedHashTable.TableEntry)next);
      }

      private void setNextRelease(final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> next) {
         NEXT_HANDLE.setRelease((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this, (ConcurrentLong2ReferenceChainedHashTable.TableEntry)next);
      }

      private void setNextVolatile(final ConcurrentLong2ReferenceChainedHashTable.TableEntry<V> next) {
         NEXT_HANDLE.setVolatile((ConcurrentLong2ReferenceChainedHashTable.TableEntry)this, (ConcurrentLong2ReferenceChainedHashTable.TableEntry)next);
      }

      public TableEntry(final long key, final V value) {
         this.key = key;
         this.setValuePlain(value);
      }

      public long getKey() {
         return this.key;
      }

      public V getValue() {
         return this.getValueVolatile();
      }
   }

   protected static final class ValueIterator<V> extends ConcurrentLong2ReferenceChainedHashTable.BaseIteratorImpl<V, V> {
      public ValueIterator(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
         super(map);
      }

      @Override
      public V next() throws NoSuchElementException {
         return this.nextNode().getValueVolatile();
      }

      @Override
      public void forEachRemaining(final Consumer<? super V> action) {
         Objects.requireNonNull(action, "Action may not be null");

         while (this.hasNext()) {
            action.accept(this.next());
         }
      }
   }

   protected static class Values<V> extends ConcurrentLong2ReferenceChainedHashTable.BaseCollection<V, V> {
      public Values(final ConcurrentLong2ReferenceChainedHashTable<V> map) {
         super(map);
      }

      @Override
      public boolean contains(final Object value) {
         return this.map.containsValue((V)value);
      }

      @Override
      public Iterator<V> iterator() {
         return this.map.valueIterator();
      }
   }
}
