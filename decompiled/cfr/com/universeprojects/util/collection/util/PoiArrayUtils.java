/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;

public final class PoiArrayUtils {
    private static transient /* synthetic */ String LAgbjHWExt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PoiArrayUtils() {
    }

    public static int processPoiCandidates(PoiRecord[] candidates, int count, BlockPos sourcePos, PoiRecord[] topRecords, int max) {
        int sourceX = sourcePos.getX();
        int sourceY = sourcePos.getY();
        int sourceZ = sourcePos.getZ();
        PoiArrayUtils.sortCandidatesBySection(candidates, count);
        int topCount = 0;
        for (int itr = 0; itr < count; ++itr) {
            double dz;
            double dy;
            BlockPos poiPos;
            double dx;
            int insertPos;
            PoiRecord poiData = candidates[itr];
            if (poiData == null || (insertPos = PoiArrayUtils.findInsertionPoint(topRecords, (dx = (double)((poiPos = poiData.getPos()).getX() - sourceX)) * dx + (dy = (double)(poiPos.getY() - sourceY)) * dy + (dz = (double)(poiPos.getZ() - sourceZ)) * dz, sourcePos, max)) >= max) continue;
            if (insertPos < max - 1) {
                System.arraycopy(topRecords, insertPos, topRecords, insertPos + 1, max - insertPos - 1);
            }
            topRecords[insertPos] = poiData;
            ++topCount;
        }
        return topCount;
    }

    public static void sortCandidatesBySection(PoiRecord[] candidates, int count) {
        for (int itr = 1; itr < count; ++itr) {
            PoiRecord tmp = candidates[itr];
            if (tmp == null) continue;
            BlockPos tmpPos = tmp.getPos();
            int tmpZ = tmpPos.getZ() >> 4;
            int tmpX = tmpPos.getX() >> 4;
            int tmpY = tmpPos.getY() >> 4;
            int j = itr;
            while (j > 0) {
                int prevY;
                PoiRecord prev = candidates[j - 1];
                if (prev == null) {
                    --j;
                    continue;
                }
                BlockPos prevPos = prev.getPos();
                int prevZ = prevPos.getZ() >> 4;
                if (tmpZ < prevZ) {
                    candidates[j] = prev;
                    --j;
                    continue;
                }
                if (tmpZ != prevZ) break;
                int prevX = prevPos.getX() >> 4;
                if (tmpX < prevX) {
                    candidates[j] = prev;
                    --j;
                    continue;
                }
                if (tmpX != prevX || tmpY >= (prevY = prevPos.getY() >> 4)) break;
                candidates[j] = prev;
                --j;
            }
            candidates[j] = tmp;
        }
    }

    public static int findInsertionPoint(PoiRecord[] records, double distance, BlockPos sourcePos, int max) {
        int dz;
        int dy;
        BlockPos lastPos;
        int dx;
        for (int itr = 0; itr < max; ++itr) {
            if (records[itr] != null) continue;
            return itr;
        }
        if (records[max - 1] != null && distance >= (double)((dx = (lastPos = records[max - 1].getPos()).getX() - sourcePos.getX()) * dx + (dy = lastPos.getY() - sourcePos.getY()) * dy + (dz = lastPos.getZ() - sourcePos.getZ()) * dz)) {
            return max;
        }
        int low = 0;
        int high = max - 1;
        while (low < high) {
            int dz2;
            int dy2;
            int mid = low + high >>> 1;
            if (records[mid] == null) {
                high = mid;
                continue;
            }
            BlockPos midPos = records[mid].getPos();
            int dx2 = midPos.getX() - sourcePos.getX();
            if ((double)(dx2 * dx2 + (dy2 = midPos.getY() - sourcePos.getY()) * dy2 + (dz2 = midPos.getZ() - sourcePos.getZ()) * dz2) > distance) {
                high = mid;
                continue;
            }
            low = mid + 1;
        }
        return low;
    }

    public static double getFurthestDistance(PoiRecord[] records, BlockPos sourcePos) {
        for (int itr = records.length - 1; itr >= 0; --itr) {
            if (records[itr] == null) continue;
            BlockPos pos = records[itr].getPos();
            int dx = pos.getX() - sourcePos.getX();
            int dy = pos.getY() - sourcePos.getY();
            int dz = pos.getZ() - sourcePos.getZ();
            return dx * dx + dy * dy + dz * dz;
        }
        return 0.0;
    }
}

