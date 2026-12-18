package com.universeprojects.util.collection.sorting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;

public class PoiRecordSorter {
   private static final int MIN_MERGE = 32;
   private final PoiRecord[] a;
   private static final int MIN_GALLOP = 7;
   private int minGallop = 7;
   private static final int INITIAL_TMP_STORAGE_LENGTH = 256;
   private PoiRecord[] tmp;
   private int tmpBase;
   private int tmpLen;
   private int stackSize = 0;
   private final int[] runBase;
   private final int[] runLen;

   public PoiRecordSorter(PoiRecord[] a, PoiRecord[] work, int workBase, int workLen) {
      this.a = a;
      int len = a.length;
      int tlen = len < 512 ? len >>> 1 : 256;
      if (work != null && workLen >= tlen && workBase + tlen <= work.length) {
         this.tmp = work;
         this.tmpBase = workBase;
         this.tmpLen = workLen;
      } else {
         this.tmp = new PoiRecord[tlen];
         this.tmpBase = 0;
         this.tmpLen = tlen;
      }

      int stackLen = len < 120 ? 5 : (len < 1542 ? 10 : (len < 119151 ? 24 : 49));
      this.runBase = new int[stackLen];
      this.runLen = new int[stackLen];
   }

   private static int compare(PoiRecord record1, PoiRecord record2) {
      BlockPos pos1 = record1.getPos();
      BlockPos pos2 = record2.getPos();
      int z1 = pos1.getZ() >> 4;
      int z2 = pos2.getZ() >> 4;
      int dz = z1 - z2;
      if (dz != 0) {
         return dz >> 31 | -dz >>> 31;
      }

      int x1 = pos1.getX() >> 4;
      int x2 = pos2.getX() >> 4;
      int dx = x1 - x2;
      if (dx != 0) {
         return dx >> 31 | -dx >>> 31;
      }

      int y1 = pos1.getY() >> 4;
      int y2 = pos2.getY() >> 4;
      int dy = y1 - y2;
      return dy >> 31 | -dy >>> 31;
   }

   public static void sort(PoiRecord[] a, int lo, int hi, PoiRecord[] work, int workBase, int workLen) {
      assert a != null && lo >= 0 && lo <= hi && hi <= a.length;
      int nRemaining = hi - lo;
      if (nRemaining >= 2) {
         if (nRemaining < 32) {
            int initRunLen = countRunAndMakeAscending(a, lo, hi);
            binarySort(a, lo, hi, lo + initRunLen);
         } else {
            PoiRecordSorter ts = new PoiRecordSorter(a, work, workBase, workLen);
            int minRun = minRunLength(nRemaining);

            do {
               int runLen = countRunAndMakeAscending(a, lo, hi);
               if (runLen < minRun) {
                  int force = nRemaining <= minRun ? nRemaining : minRun;
                  binarySort(a, lo, lo + force, lo + runLen);
                  runLen = force;
               }

               ts.pushRun(lo, runLen);
               ts.mergeCollapse();
               lo += runLen;
               nRemaining -= runLen;
            } while (nRemaining != 0);

            assert lo == hi;
            ts.mergeForceCollapse();
            assert ts.stackSize == 1;
         }
      }
   }

   private static void binarySort(PoiRecord[] a, int lo, int hi, int start) {
      assert lo <= start && start <= hi;
      if (start == lo) {
         start++;
      }

      while (start < hi) {
         PoiRecord pivot = a[start];
         int left = lo;
         int right = start;
         assert left <= right;

         while (left < right) {
            int mid = left + right >>> 1;
            if (compare(pivot, a[mid]) < 0) {
               right = mid;
            } else {
               left = mid + 1;
            }
         }

         assert left == right;
         int n = start - left;
         switch (n) {
            case 2:
               a[left + 2] = a[left + 1];
            case 1:
               a[left + 1] = a[left];
               break;
            default:
               System.arraycopy(a, left, a, left + 1, n);
         }

         a[left] = pivot;
         start++;
      }
   }

   private static int countRunAndMakeAscending(PoiRecord[] a, int lo, int hi) {
      assert lo < hi;
      int runHi = lo + 1;
      if (runHi == hi) {
         return 1;
      }

      if (compare(a[runHi++], a[lo]) >= 0) {
         while (runHi < hi && compare(a[runHi], a[runHi - 1]) >= 0) {
            runHi++;
         }
      } else {
         while (runHi < hi && compare(a[runHi], a[runHi - 1]) < 0) {
            runHi++;
         }

         reverseRange(a, lo, runHi);
      }

      return runHi - lo;
   }

   private static void reverseRange(Object[] a, int lo, int hi) {
      hi--;

      while (lo < hi) {
         Object t = a[lo];
         a[lo++] = a[hi];
         a[hi--] = t;
      }
   }

   private static int minRunLength(int n) {
      assert n >= 0;
      int r = 0;

      while (n >= 32) {
         r |= n & 1;
         n >>= 1;
      }

      return n + r;
   }

   private void pushRun(int runBase, int runLen) {
      this.runBase[this.stackSize] = runBase;
      this.runLen[this.stackSize] = runLen;
      this.stackSize++;
   }

   private void mergeCollapse() {
      while (true) {
         int n;
         label38: {
            if (this.stackSize > 1) {
               n = this.stackSize - 2;
               if (n > 0 && this.runLen[n - 1] <= this.runLen[n] + this.runLen[n + 1] || n > 1 && this.runLen[n - 2] <= this.runLen[n] + this.runLen[n - 1]) {
                  if (this.runLen[n - 1] < this.runLen[n + 1]) {
                     n--;
                  }
                  break label38;
               }

               if (n >= 0 && this.runLen[n] <= this.runLen[n + 1]) {
                  break label38;
               }
            }

            return;
         }

         this.mergeAt(n);
      }
   }

   private void mergeForceCollapse() {
      while (this.stackSize > 1) {
         int n = this.stackSize - 2;
         if (n > 0 && this.runLen[n - 1] < this.runLen[n + 1]) {
            n--;
         }

         this.mergeAt(n);
      }
   }

   private void mergeAt(int i) {
      assert this.stackSize >= 2;
      assert i >= 0;
      assert i == this.stackSize - 2 || i == this.stackSize - 3;
      int base1 = this.runBase[i];
      int len1 = this.runLen[i];
      int base2 = this.runBase[i + 1];
      int len2 = this.runLen[i + 1];
      assert len1 > 0 && len2 > 0;
      assert base1 + len1 == base2;
      this.runLen[i] = len1 + len2;
      if (i == this.stackSize - 3) {
         this.runBase[i + 1] = this.runBase[i + 2];
         this.runLen[i + 1] = this.runLen[i + 2];
      }

      this.stackSize--;
      int k = gallopRight(this.a[base2], this.a, base1, len1, 0);
      assert k >= 0;
      base1 += k;
      len1 -= k;
      if (len1 != 0) {
         len2 = gallopLeft(this.a[base1 + len1 - 1], this.a, base2, len2, len2 - 1);
         assert len2 >= 0;
         if (len2 != 0) {
            if (len1 <= len2) {
               this.mergeLo(base1, len1, base2, len2);
            } else {
               this.mergeHi(base1, len1, base2, len2);
            }
         }
      }
   }

   private static int gallopLeft(PoiRecord key, PoiRecord[] a, int base, int len, int hint) {
      assert len > 0 && hint >= 0 && hint < len;
      int lastOfs = 0;
      int ofs = 1;
      if (compare(key, a[base + hint]) > 0) {
         int maxOfs = len - hint;

         while (ofs < maxOfs && compare(key, a[base + hint + ofs]) > 0) {
            lastOfs = ofs;
            ofs = (ofs << 1) + 1;
            if (ofs <= 0) {
               ofs = maxOfs;
            }
         }

         if (ofs > maxOfs) {
            ofs = maxOfs;
         }

         lastOfs += hint;
         ofs += hint;
      } else {
         int maxOfs = hint + 1;

         while (ofs < maxOfs && compare(key, a[base + hint - ofs]) <= 0) {
            lastOfs = ofs;
            ofs = (ofs << 1) + 1;
            if (ofs <= 0) {
               ofs = maxOfs;
            }
         }

         if (ofs > maxOfs) {
            ofs = maxOfs;
         }

         int tmp = lastOfs;
         lastOfs = hint - ofs;
         ofs = hint - tmp;
      }

      assert -1 <= lastOfs && lastOfs < ofs && ofs <= len;
      lastOfs++;

      while (lastOfs < ofs) {
         int m = lastOfs + (ofs - lastOfs >>> 1);
         if (compare(key, a[base + m]) > 0) {
            lastOfs = m + 1;
         } else {
            ofs = m;
         }
      }

      assert lastOfs == ofs;
      return ofs;
   }

   private static int gallopRight(PoiRecord key, PoiRecord[] a, int base, int len, int hint) {
      assert len > 0 && hint >= 0 && hint < len;
      int ofs = 1;
      int lastOfs = 0;
      if (compare(key, a[base + hint]) < 0) {
         int maxOfs = hint + 1;

         while (ofs < maxOfs && compare(key, a[base + hint - ofs]) < 0) {
            lastOfs = ofs;
            ofs = (ofs << 1) + 1;
            if (ofs <= 0) {
               ofs = maxOfs;
            }
         }

         if (ofs > maxOfs) {
            ofs = maxOfs;
         }

         int tmp = lastOfs;
         lastOfs = hint - ofs;
         ofs = hint - tmp;
      } else {
         int maxOfs = len - hint;

         while (ofs < maxOfs && compare(key, a[base + hint + ofs]) >= 0) {
            lastOfs = ofs;
            ofs = (ofs << 1) + 1;
            if (ofs <= 0) {
               ofs = maxOfs;
            }
         }

         if (ofs > maxOfs) {
            ofs = maxOfs;
         }

         lastOfs += hint;
         ofs += hint;
      }

      assert -1 <= lastOfs && lastOfs < ofs && ofs <= len;
      lastOfs++;

      while (lastOfs < ofs) {
         int m = lastOfs + (ofs - lastOfs >>> 1);
         if (compare(key, a[base + m]) < 0) {
            ofs = m;
         } else {
            lastOfs = m + 1;
         }
      }

      assert lastOfs == ofs;
      return ofs;
   }

   private void mergeLo(int base1, int len1, int base2, int len2) {
      assert len1 > 0 && len2 > 0 && base1 + len1 == base2;
      PoiRecord[] a = this.a;
      PoiRecord[] tmp = this.ensureCapacity(len1);
      int cursor1 = this.tmpBase;
      int cursor2 = base2;
      int dest = base1;
      System.arraycopy(a, base1, tmp, cursor1, len1);
      a[dest++] = a[cursor2++];
      if (--len2 == 0) {
         System.arraycopy(tmp, cursor1, a, dest, len1);
      } else if (len1 == 1) {
         System.arraycopy(a, cursor2, a, dest, len2);
         a[dest + len2] = tmp[cursor1];
      } else {
         int minGallop = this.minGallop;

         label132:
         while (true) {
            int count1 = 0;
            int count2 = 0;

            while (true) {
               label148: {
                  assert len1 > 1 && len2 > 0;
                  if (compare(a[cursor2], tmp[cursor1]) < 0) {
                     a[dest++] = a[cursor2++];
                     count2++;
                     count1 = 0;
                     if (--len2 == 0) {
                        break label148;
                     }
                  } else {
                     a[dest++] = tmp[cursor1++];
                     count1++;
                     count2 = 0;
                     if (--len1 == 1) {
                        break label148;
                     }
                  }

                  if ((count1 | count2) < minGallop) {
                     continue;
                  }

                  while (true) {
                     assert len1 > 1 && len2 > 0;
                     count1 = gallopRight(a[cursor2], tmp, cursor1, len1, 0);
                     if (count1 != 0) {
                        System.arraycopy(tmp, cursor1, a, dest, count1);
                        dest += count1;
                        cursor1 += count1;
                        len1 -= count1;
                        if (len1 <= 1) {
                           break;
                        }
                     }

                     a[dest++] = a[cursor2++];
                     if (--len2 == 0) {
                        break;
                     }

                     count2 = gallopLeft(tmp[cursor1], a, cursor2, len2, 0);
                     if (count2 != 0) {
                        System.arraycopy(a, cursor2, a, dest, count2);
                        dest += count2;
                        cursor2 += count2;
                        len2 -= count2;
                        if (len2 == 0) {
                           break;
                        }
                     }

                     a[dest++] = tmp[cursor1++];
                     if (--len1 == 1) {
                        break;
                     }

                     minGallop--;
                     if (!(count1 >= 7 | count2 >= 7)) {
                        if (minGallop < 0) {
                           minGallop = 0;
                        }

                        minGallop += 2;
                        continue label132;
                     }
                  }
               }

               this.minGallop = minGallop < 1 ? 1 : minGallop;
               if (len1 == 1) {
                  assert len2 > 0;
                  System.arraycopy(a, cursor2, a, dest, len2);
                  a[dest + len2] = tmp[cursor1];
               } else {
                  if (len1 == 0) {
                     throw new IllegalArgumentException("Comparison method violates its general contract!");
                  }

                  assert len2 == 0;
                  assert len1 > 1;
                  System.arraycopy(tmp, cursor1, a, dest, len1);
               }

               return;
            }
         }
      }
   }

   private void mergeHi(int base1, int len1, int base2, int len2) {
      assert len1 > 0 && len2 > 0 && base1 + len1 == base2;
      PoiRecord[] a = this.a;
      PoiRecord[] tmp = this.ensureCapacity(len2);
      int tmpBase = this.tmpBase;
      System.arraycopy(a, base2, tmp, tmpBase, len2);
      int cursor1 = base1 + len1 - 1;
      int cursor2 = tmpBase + len2 - 1;
      int dest = base2 + len2 - 1;
      a[dest--] = a[cursor1--];
      if (--len1 == 0) {
         System.arraycopy(tmp, tmpBase, a, dest - (len2 - 1), len2);
      } else if (len2 == 1) {
         dest -= len1;
         cursor1 -= len1;
         System.arraycopy(a, cursor1 + 1, a, dest + 1, len1);
         a[dest] = tmp[cursor2];
      } else {
         int minGallop = this.minGallop;

         label132:
         while (true) {
            int count1 = 0;
            int count2 = 0;

            while (true) {
               label148: {
                  assert len1 > 0 && len2 > 1;
                  if (compare(tmp[cursor2], a[cursor1]) < 0) {
                     a[dest--] = a[cursor1--];
                     count1++;
                     count2 = 0;
                     if (--len1 == 0) {
                        break label148;
                     }
                  } else {
                     a[dest--] = tmp[cursor2--];
                     count2++;
                     count1 = 0;
                     if (--len2 == 1) {
                        break label148;
                     }
                  }

                  if ((count1 | count2) < minGallop) {
                     continue;
                  }

                  while (true) {
                     assert len1 > 0 && len2 > 1;
                     count1 = len1 - gallopRight(tmp[cursor2], a, base1, len1, len1 - 1);
                     if (count1 != 0) {
                        dest -= count1;
                        cursor1 -= count1;
                        len1 -= count1;
                        System.arraycopy(a, cursor1 + 1, a, dest + 1, count1);
                        if (len1 == 0) {
                           break;
                        }
                     }

                     a[dest--] = tmp[cursor2--];
                     if (--len2 == 1) {
                        break;
                     }

                     count2 = len2 - gallopLeft(a[cursor1], tmp, tmpBase, len2, len2 - 1);
                     if (count2 != 0) {
                        dest -= count2;
                        cursor2 -= count2;
                        len2 -= count2;
                        System.arraycopy(tmp, cursor2 + 1, a, dest + 1, count2);
                        if (len2 <= 1) {
                           break;
                        }
                     }

                     a[dest--] = a[cursor1--];
                     if (--len1 == 0) {
                        break;
                     }

                     minGallop--;
                     if (!(count1 >= 7 | count2 >= 7)) {
                        if (minGallop < 0) {
                           minGallop = 0;
                        }

                        minGallop += 2;
                        continue label132;
                     }
                  }
               }

               this.minGallop = minGallop < 1 ? 1 : minGallop;
               if (len2 == 1) {
                  assert len1 > 0;
                  dest -= len1;
                  cursor1 -= len1;
                  System.arraycopy(a, cursor1 + 1, a, dest + 1, len1);
                  a[dest] = tmp[cursor2];
               } else {
                  if (len2 == 0) {
                     throw new IllegalArgumentException("Comparison method violates its general contract!");
                  }

                  assert len1 == 0;
                  assert len2 > 0;
                  System.arraycopy(tmp, tmpBase, a, dest - (len2 - 1), len2);
               }

               return;
            }
         }
      }
   }

   private PoiRecord[] ensureCapacity(int minCapacity) {
      if (this.tmpLen < minCapacity) {
         int newSize = -1 >>> Integer.numberOfLeadingZeros(minCapacity);
         if (++newSize < 0) {
            newSize = minCapacity;
         } else {
            newSize = Math.min(newSize, this.a.length >>> 1);
         }

         this.tmp = new PoiRecord[newSize];
         this.tmpLen = newSize;
         this.tmpBase = 0;
      }

      return this.tmp;
   }
}
