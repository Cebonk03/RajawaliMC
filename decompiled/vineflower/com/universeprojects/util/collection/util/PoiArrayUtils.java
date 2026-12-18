package com.universeprojects.util.collection.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;

public final class PoiArrayUtils {
   private PoiArrayUtils() {
   }

   public static int processPoiCandidates(PoiRecord[] candidates, int count, BlockPos sourcePos, PoiRecord[] topRecords, int max) {
      int sourceX = sourcePos.getX();
      int sourceY = sourcePos.getY();
      int sourceZ = sourcePos.getZ();
      sortCandidatesBySection(candidates, count);
      int topCount = 0;

      for (int itr = 0; itr < count; itr++) {
         PoiRecord poiData = candidates[itr];
         if (poiData != null) {
            BlockPos poiPos = poiData.getPos();
            double dx = poiPos.getX() - sourceX;
            double dy = poiPos.getY() - sourceY;
            double dz = poiPos.getZ() - sourceZ;
            int insertPos = findInsertionPoint(topRecords, dx * dx + dy * dy + dz * dz, sourcePos, max);
            if (insertPos < max) {
               if (insertPos < max - 1) {
                  System.arraycopy(topRecords, insertPos, topRecords, insertPos + 1, max - insertPos - 1);
               }

               topRecords[insertPos] = poiData;
               topCount++;
            }
         }
      }

      return topCount;
   }

   public static void sortCandidatesBySection(PoiRecord[] candidates, int count) {
      for (int itr = 1; itr < count; itr++) {
         PoiRecord tmp = candidates[itr];
         if (tmp != null) {
            BlockPos tmpPos = tmp.getPos();
            int tmpZ = tmpPos.getZ() >> 4;
            int tmpX = tmpPos.getX() >> 4;
            int tmpY = tmpPos.getY() >> 4;
            int j = itr;

            while (j > 0) {
               PoiRecord prev = candidates[j - 1];
               if (prev == null) {
                  j--;
               } else {
                  BlockPos prevPos = prev.getPos();
                  int prevZ = prevPos.getZ() >> 4;
                  if (tmpZ < prevZ) {
                     candidates[j] = prev;
                     j--;
                  } else {
                     if (tmpZ != prevZ) {
                        break;
                     }

                     int prevX = prevPos.getX() >> 4;
                     if (tmpX < prevX) {
                        candidates[j] = prev;
                        j--;
                     } else {
                        if (tmpX != prevX) {
                           break;
                        }

                        int prevY = prevPos.getY() >> 4;
                        if (tmpY >= prevY) {
                           break;
                        }

                        candidates[j] = prev;
                        j--;
                     }
                  }
               }
            }

            candidates[j] = tmp;
         }
      }
   }

   public static int findInsertionPoint(PoiRecord[] records, double distance, BlockPos sourcePos, int max) {
      for (int itr = 0; itr < max; itr++) {
         if (records[itr] == null) {
            return itr;
         }
      }

      if (records[max - 1] != null) {
         BlockPos lastPos = records[max - 1].getPos();
         int dx = lastPos.getX() - sourcePos.getX();
         int dy = lastPos.getY() - sourcePos.getY();
         int dz = lastPos.getZ() - sourcePos.getZ();
         if (distance >= dx * dx + dy * dy + dz * dz) {
            return max;
         }
      }

      int low = 0;
      int high = max - 1;

      while (low < high) {
         int mid = low + high >>> 1;
         if (records[mid] == null) {
            high = mid;
         } else {
            BlockPos midPos = records[mid].getPos();
            int dx = midPos.getX() - sourcePos.getX();
            int dy = midPos.getY() - sourcePos.getY();
            int dz = midPos.getZ() - sourcePos.getZ();
            if (dx * dx + dy * dy + dz * dz > distance) {
               high = mid;
            } else {
               low = mid + 1;
            }
         }
      }

      return low;
   }

   public static double getFurthestDistance(PoiRecord[] records, BlockPos sourcePos) {
      for (int itr = records.length - 1; itr >= 0; itr--) {
         if (records[itr] != null) {
            BlockPos pos = records[itr].getPos();
            int dx = pos.getX() - sourcePos.getX();
            int dy = pos.getY() - sourcePos.getY();
            int dz = pos.getZ() - sourcePos.getZ();
            return dx * dx + dy * dy + dz * dz;
         }
      }

      return 0.0;
   }
}
