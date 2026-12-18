// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;

public final class PoiArrayUtils
{
    private PoiArrayUtils() {
    }
    
    public static int processPoiCandidates(final PoiRecord[] candidates, final int count, final BlockPos sourcePos, final PoiRecord[] topRecords, final int max) {
        final int sourceX = sourcePos.getX();
        final int sourceY = sourcePos.getY();
        final int sourceZ = sourcePos.getZ();
        sortCandidatesBySection(candidates, count);
        int topCount = 0;
        for (final PoiRecord poiData : candidates) {
            if (poiData != null) {
                final BlockPos poiPos = poiData.getPos();
                final double dx = poiPos.getX() - sourceX;
                final double dy = poiPos.getY() - sourceY;
                final double dz = poiPos.getZ() - sourceZ;
                final int insertPos = findInsertionPoint(topRecords, dx * dx + dy * dy + dz * dz, sourcePos, max);
                if (insertPos < max) {
                    if (insertPos < max - 1) {
                        System.arraycopy(topRecords, insertPos, topRecords, insertPos + 1, max - insertPos - 1);
                    }
                    topRecords[insertPos] = poiData;
                    ++topCount;
                }
            }
        }
        return topCount;
    }
    
    public static void sortCandidatesBySection(final PoiRecord[] candidates, final int count) {
        for (int itr = 1; itr < count; ++itr) {
            final PoiRecord tmp = candidates[itr];
            if (tmp != null) {
                final BlockPos tmpPos = tmp.getPos();
                final int tmpZ = tmpPos.getZ() >> 4;
                final int tmpX = tmpPos.getX() >> 4;
                final int tmpY = tmpPos.getY() >> 4;
                int j;
                for (j = itr; j > 0; --j) {
                    final PoiRecord prev = candidates[j - 1];
                    if (prev != null) {
                        final BlockPos prevPos = prev.getPos();
                        final int prevZ = prevPos.getZ() >> 4;
                        if (tmpZ < prevZ) {
                            candidates[j] = prev;
                        }
                        else {
                            if (tmpZ != prevZ) {
                                break;
                            }
                            final int prevX = prevPos.getX() >> 4;
                            if (tmpX < prevX) {
                                candidates[j] = prev;
                            }
                            else {
                                if (tmpX != prevX) {
                                    break;
                                }
                                final int prevY = prevPos.getY() >> 4;
                                if (tmpY >= prevY) {
                                    break;
                                }
                                candidates[j] = prev;
                            }
                        }
                    }
                }
                candidates[j] = tmp;
            }
        }
    }
    
    public static int findInsertionPoint(final PoiRecord[] records, final double distance, final BlockPos sourcePos, final int max) {
        for (int itr = 0; itr < max; ++itr) {
            if (records[itr] == null) {
                return itr;
            }
        }
        if (records[max - 1] != null) {
            final BlockPos lastPos = records[max - 1].getPos();
            final int dx = lastPos.getX() - sourcePos.getX();
            final int dy = lastPos.getY() - sourcePos.getY();
            final int dz = lastPos.getZ() - sourcePos.getZ();
            if (distance >= dx * dx + dy * dy + dz * dz) {
                return max;
            }
        }
        int low = 0;
        int high = max - 1;
        while (low < high) {
            final int mid = low + high >>> 1;
            if (records[mid] == null) {
                high = mid;
            }
            else {
                final BlockPos midPos = records[mid].getPos();
                final int dx2 = midPos.getX() - sourcePos.getX();
                final int dy2 = midPos.getY() - sourcePos.getY();
                final int dz2 = midPos.getZ() - sourcePos.getZ();
                if (dx2 * dx2 + dy2 * dy2 + dz2 * dz2 > distance) {
                    high = mid;
                }
                else {
                    low = mid + 1;
                }
            }
        }
        return low;
    }
    
    public static double getFurthestDistance(final PoiRecord[] records, final BlockPos sourcePos) {
        for (int itr = records.length - 1; itr >= 0; --itr) {
            if (records[itr] != null) {
                final BlockPos pos = records[itr].getPos();
                final int dx = pos.getX() - sourcePos.getX();
                final int dy = pos.getY() - sourcePos.getY();
                final int dz = pos.getZ() - sourcePos.getZ();
                return dx * dx + dy * dy + dz * dz;
            }
        }
        return 0.0;
    }
}
