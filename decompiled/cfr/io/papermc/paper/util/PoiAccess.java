/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util;

import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import com.mojang.datafixers.util.Pair;
import com.universeprojects.util.collection.lists.PoiRecordList;
import com.universeprojects.util.collection.util.PoiArrayUtils;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.minecraft.world.entity.ai.village.poi.PoiType;

public final class PoiAccess {
    private static final long X_DELTA = 0x40000000000L;
    private static final long Y_DELTA = 1L;
    private static final long Z_DELTA = 0x100000L;
    private static transient /* synthetic */ String bawoECrVAI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected static double clamp(double val, double min, double max) {
        return val < min ? min : (val > max ? max : val);
    }

    protected static double getSmallestDistanceSquared(double boxMinX, double boxMinY, double boxMinZ, double boxMaxX, double boxMaxY, double boxMaxZ, double circleX, double circleY, double circleZ) {
        if (circleX >= boxMinX && circleX <= boxMaxX && circleY >= boxMinY && circleY <= boxMaxY && circleZ >= boxMinZ && circleZ <= boxMaxZ) {
            return 0.0;
        }
        double boxWidthX = (boxMaxX - boxMinX) / 2.0;
        double boxWidthY = (boxMaxY - boxMinY) / 2.0;
        double boxWidthZ = (boxMaxZ - boxMinZ) / 2.0;
        double boxCenterX = (boxMinX + boxMaxX) / 2.0;
        double boxCenterY = (boxMinY + boxMaxY) / 2.0;
        double boxCenterZ = (boxMinZ + boxMaxZ) / 2.0;
        double centerDiffX = circleX - boxCenterX;
        double centerDiffY = circleY - boxCenterY;
        double centerDiffZ = circleZ - boxCenterZ;
        centerDiffX = circleX - (PoiAccess.clamp(centerDiffX, -boxWidthX, boxWidthX) + boxCenterX);
        centerDiffY = circleY - (PoiAccess.clamp(centerDiffY, -boxWidthY, boxWidthY) + boxCenterY);
        centerDiffZ = circleZ - (PoiAccess.clamp(centerDiffZ, -boxWidthZ, boxWidthZ) + boxCenterZ);
        return centerDiffX * centerDiffX + centerDiffY * centerDiffY + centerDiffZ * centerDiffZ;
    }

    protected static long getKey(int minSection, int maxSection, int section, int radius) {
        return ((long)maxSection & 0xFFFFL) << 48 | ((long)minSection & 0xFFFFL) << 32 | ((long)section & 0xFFFFL) << 16 | ((long)radius & 0xFFFFL) << 0;
    }

    public static BlockPos findClosestPoiDataPosition(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load) {
        PoiRecord ret = PoiAccess.findClosestPoiDataRecord(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load);
        return ret == null ? null : ret.getPos();
    }

    public static Pair<Holder<PoiType>, BlockPos> findClosestPoiDataTypeAndPosition(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load) {
        PoiRecord ret = PoiAccess.findClosestPoiDataRecord(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load);
        return ret == null ? null : Pair.of(ret.getPoiType(), ret.getPos());
    }

    public static void findClosestPoiDataPositions(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load, Set<BlockPos> ret) {
        HashSet positions = new HashSet();
        Predicate<BlockPos> newPredicate = pos -> {
            if (positionPredicate != null && !positionPredicate.test((BlockPos)pos)) {
                return false;
            }
            return positions.add(pos.immutable());
        };
        ArrayList<PoiRecord> toConvert = new ArrayList<PoiRecord>();
        PoiAccess.findClosestPoiDataRecords(poiStorage, villagePlaceType, newPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load, toConvert);
        for (PoiRecord record : toConvert) {
            ret.add(record.getPos());
        }
    }

    public static PoiRecord findClosestPoiDataRecord(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load) {
        ArrayList<PoiRecord> ret = new ArrayList<PoiRecord>();
        PoiAccess.findClosestPoiDataRecords(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load, ret);
        return ret.isEmpty() ? null : (PoiRecord)ret.get(0);
    }

    public static PoiRecord findClosestPoiDataRecord(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, BiPredicate<Holder<PoiType>, BlockPos> predicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load) {
        ArrayList<PoiRecord> ret = new ArrayList<PoiRecord>();
        PoiAccess.findClosestPoiDataRecords(poiStorage, villagePlaceType, predicate, sourcePosition, range, maxDistanceSquared, occupancy, load, ret);
        return ret.isEmpty() ? null : (PoiRecord)ret.get(0);
    }

    public static void findClosestPoiDataRecords(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load, List<PoiRecord> ret) {
        BiPredicate<Holder<PoiType>, BlockPos> predicate = positionPredicate != null ? (type, pos) -> positionPredicate.test((BlockPos)pos) : null;
        PoiAccess.findClosestPoiDataRecords(poiStorage, villagePlaceType, predicate, sourcePosition, range, maxDistanceSquared, occupancy, load, ret);
    }

    public static void findClosestPoiDataRecords(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, BiPredicate<Holder<PoiType>, BlockPos> predicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load, List<PoiRecord> ret) {
        Predicate<? super PoiRecord> occupancyFilter = occupancy.getTest();
        PoiRecordList closestRecords = new PoiRecordList();
        double closestDistanceSquared = maxDistanceSquared;
        int sourceX = sourcePosition.getX();
        int sourceY = sourcePosition.getY();
        int sourceZ = sourcePosition.getZ();
        int lowerX = Mth.floor(sourceX - range) >> 4;
        int lowerY = WorldUtil.getMinSection(poiStorage.moonrise$getWorld());
        int lowerZ = Mth.floor(sourceZ - range) >> 4;
        int upperX = Mth.floor(sourceX + range) >> 4;
        int upperY = WorldUtil.getMaxSection(poiStorage.moonrise$getWorld());
        int upperZ = Mth.floor(sourceZ + range) >> 4;
        int centerX = sourceX >> 4;
        int centerY = Mth.clamp(sourceY >> 4, lowerY, upperY);
        int centerZ = sourceZ >> 4;
        long centerKey = CoordinateUtils.getChunkSectionKey(centerX, centerY, centerZ);
        int minRangeX = sourceX - range;
        int maxRangeX = sourceX + range;
        int minRangeZ = sourceZ - range;
        int maxRangeZ = sourceZ + range;
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue(128);
        LongOpenHashSet seen = new LongOpenHashSet(512, 0.8f);
        seen.add(centerKey);
        queue.enqueue(centerKey);
        while (!queue.isEmpty()) {
            PoiSection poiSection;
            Reference2ReferenceOpenHashMap<Holder<PoiType>, Set<PoiRecord>> sectionData;
            Optional<PoiSection> poiSectionOptional;
            int shiftedSectionZ;
            int shiftedSectionY;
            int shiftedSectionX;
            double sectionDistanceSquared;
            int sectionZ;
            int sectionY;
            long key = queue.dequeueLong();
            int sectionX = CoordinateUtils.getChunkSectionX(key);
            if ((sectionX - lowerX | upperX - sectionX | (sectionY = CoordinateUtils.getChunkSectionY(key)) - lowerY | upperY - sectionY | (sectionZ = CoordinateUtils.getChunkSectionZ(key)) - lowerZ | upperZ - sectionZ) < 0 || (sectionDistanceSquared = PoiAccess.getSmallestDistanceSquared((double)(shiftedSectionX = sectionX << 4) + 0.5, (double)(shiftedSectionY = sectionY << 4) + 0.5, (double)(shiftedSectionZ = sectionZ << 4) + 0.5, (double)shiftedSectionX + 15.5, (double)shiftedSectionY + 15.5, (double)shiftedSectionZ + 15.5, sourcePosition.getX(), sourcePosition.getY(), sourcePosition.getZ())) > closestDistanceSquared) continue;
            long baseKey = CoordinateUtils.getChunkSectionKey(sectionX, sectionY, sectionZ);
            long neighborKey = baseKey + 0x40000000000L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            if (seen.add(neighborKey = baseKey - 0x40000000000L)) {
                queue.enqueue(neighborKey);
            }
            if (seen.add(neighborKey = baseKey + 1L)) {
                queue.enqueue(neighborKey);
            }
            if (seen.add(neighborKey = baseKey - 1L)) {
                queue.enqueue(neighborKey);
            }
            if (seen.add(neighborKey = baseKey + 0x100000L)) {
                queue.enqueue(neighborKey);
            }
            if (seen.add(neighborKey = baseKey - 0x100000L)) {
                queue.enqueue(neighborKey);
            }
            if ((poiSectionOptional = load ? poiStorage.getOrLoad(key) : poiStorage.get(key)) == null || !poiSectionOptional.isPresent() || (sectionData = (poiSection = poiSectionOptional.get()).getData()).isEmpty()) continue;
            for (Reference2ReferenceMap.Entry entry : sectionData.reference2ReferenceEntrySet()) {
                if (!villagePlaceType.test((Holder)entry.getKey())) continue;
                for (PoiRecord poiData : (Set)entry.getValue()) {
                    double dataRange;
                    int poiZ;
                    BlockPos poiPosition;
                    int poiX;
                    if (!occupancyFilter.test(poiData) || ((poiX = (poiPosition = poiData.getPos()).getX()) - minRangeX | maxRangeX - poiX | (poiZ = poiPosition.getZ()) - minRangeZ | maxRangeZ - poiZ) < 0 || (dataRange = poiPosition.distSqr(sourcePosition)) > closestDistanceSquared || predicate != null && !predicate.test(poiData.getPoiType(), poiPosition)) continue;
                    if (dataRange < closestDistanceSquared) {
                        closestRecords.clear();
                        closestDistanceSquared = dataRange;
                    }
                    closestRecords.add(poiData);
                }
            }
        }
        closestRecords.sort();
        ret.addAll(closestRecords);
    }

    public static BlockPos findNearestPoiPosition(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load) {
        PoiRecord ret = PoiAccess.findNearestPoiRecord(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load);
        return ret == null ? null : ret.getPos();
    }

    public static void findNearestPoiPositions(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load, int max, List<Pair<Holder<PoiType>, BlockPos>> ret) {
        ObjectOpenHashSet positions = new ObjectOpenHashSet();
        Predicate<BlockPos> newPredicate = pos -> {
            if (positionPredicate != null && !positionPredicate.test((BlockPos)pos)) {
                return false;
            }
            return positions.add(pos.immutable());
        };
        ArrayList<PoiRecord> toConvert = new ArrayList<PoiRecord>();
        PoiAccess.findNearestPoiRecords(poiStorage, villagePlaceType, newPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load, max, toConvert);
        for (PoiRecord record : toConvert) {
            ret.add(Pair.of(record.getPoiType(), record.getPos()));
        }
    }

    public static PoiRecord findNearestPoiRecord(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load) {
        ArrayList<PoiRecord> ret = new ArrayList<PoiRecord>();
        PoiAccess.findNearestPoiRecords(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load, 1, ret);
        return ret.isEmpty() ? null : (PoiRecord)ret.get(0);
    }

    public static void findNearestPoiRecords(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, double maxDistanceSquared, PoiManager.Occupancy occupancy, boolean load, int max, List<PoiRecord> ret) {
        Predicate<? super PoiRecord> occupancyFilter = occupancy.getTest();
        PoiRecord[] topRecords = new PoiRecord[max];
        PoiRecord[] candidateBuffer = new PoiRecord[max * 4];
        int candidateCount = 0;
        int totalRecords = 0;
        double furthestDistanceSquared = maxDistanceSquared;
        int sourceX = sourcePosition.getX();
        int sourceY = sourcePosition.getY();
        int sourceZ = sourcePosition.getZ();
        int lowerX = Mth.floor(sourceX - range) >> 4;
        int lowerY = WorldUtil.getMinSection(poiStorage.moonrise$getWorld());
        int lowerZ = Mth.floor(sourceZ - range) >> 4;
        int upperX = Mth.floor(sourceX + range) >> 4;
        int upperY = WorldUtil.getMaxSection(poiStorage.moonrise$getWorld());
        int upperZ = Mth.floor(sourceZ + range) >> 4;
        int centerX = sourceX >> 4;
        int centerY = Mth.clamp(sourceY >> 4, lowerY, upperY);
        int centerZ = sourceZ >> 4;
        long centerKey = CoordinateUtils.getChunkSectionKey(centerX, centerY, centerZ);
        int minRangeX = sourceX - range;
        int maxRangeX = sourceX + range;
        int minRangeZ = sourceZ - range;
        int maxRangeZ = sourceZ + range;
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue(128);
        LongOpenHashSet seen = new LongOpenHashSet(512, 0.8f);
        seen.add(centerKey);
        queue.enqueue(centerKey);
        while (!queue.isEmpty()) {
            PoiSection poiSection;
            Reference2ReferenceOpenHashMap<Holder<PoiType>, Set<PoiRecord>> sectionData;
            Optional<PoiSection> poiSectionOptional;
            int sectionZ;
            int sectionY;
            long key = queue.dequeueLong();
            int sectionX = CoordinateUtils.getChunkSectionX(key);
            if ((sectionX - lowerX | upperX - sectionX | (sectionY = CoordinateUtils.getChunkSectionY(key)) - lowerY | upperY - sectionY | (sectionZ = CoordinateUtils.getChunkSectionZ(key)) - lowerZ | upperZ - sectionZ) < 0) continue;
            double sectionDistanceSquared = PoiAccess.getSmallestDistanceSquared((double)(sectionX << 4) + 0.5, (double)(sectionY << 4) + 0.5, (double)(sectionZ << 4) + 0.5, (double)(sectionX << 4) + 15.5, (double)(sectionY << 4) + 15.5, (double)(sectionZ << 4) + 15.5, sourcePosition.getX(), sourcePosition.getY(), sourcePosition.getZ());
            if (sectionDistanceSquared > (totalRecords >= max ? furthestDistanceSquared : maxDistanceSquared)) continue;
            long baseKey = CoordinateUtils.getChunkSectionKey(sectionX, sectionY, sectionZ);
            long neighborKey = baseKey + 0x40000000000L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            if (seen.add(neighborKey = baseKey - 0x40000000000L)) {
                queue.enqueue(neighborKey);
            }
            if (seen.add(neighborKey = baseKey + 1L)) {
                queue.enqueue(neighborKey);
            }
            if (seen.add(neighborKey = baseKey - 1L)) {
                queue.enqueue(neighborKey);
            }
            if (seen.add(neighborKey = baseKey + 0x100000L)) {
                queue.enqueue(neighborKey);
            }
            if (seen.add(neighborKey = baseKey - 0x100000L)) {
                queue.enqueue(neighborKey);
            }
            if ((poiSectionOptional = load ? poiStorage.getOrLoad(key) : poiStorage.get(key)) == null || !poiSectionOptional.isPresent() || (sectionData = (poiSection = poiSectionOptional.get()).getData()).isEmpty()) continue;
            for (Reference2ReferenceMap.Entry entry : sectionData.reference2ReferenceEntrySet()) {
                if (!villagePlaceType.test((Holder)entry.getKey())) continue;
                for (PoiRecord poiData : (Set)entry.getValue()) {
                    double dataRange;
                    int poiZ;
                    BlockPos poiPosition;
                    int poiX;
                    if (!occupancyFilter.test(poiData) || ((poiX = (poiPosition = poiData.getPos()).getX()) - minRangeX | maxRangeX - poiX | (poiZ = poiPosition.getZ()) - minRangeZ | maxRangeZ - poiZ) < 0 || (dataRange = poiPosition.distSqr(sourcePosition)) > maxDistanceSquared || dataRange > furthestDistanceSquared && totalRecords >= max || positionPredicate != null && !positionPredicate.test(poiPosition)) continue;
                    if (candidateCount >= candidateBuffer.length) {
                        PoiRecord[] newBuffer = new PoiRecord[candidateBuffer.length * 2];
                        System.arraycopy(candidateBuffer, 0, newBuffer, 0, candidateBuffer.length);
                        candidateBuffer = newBuffer;
                    }
                    candidateBuffer[candidateCount++] = poiData;
                    if (totalRecords >= max && !(dataRange < furthestDistanceSquared)) continue;
                    furthestDistanceSquared = Math.max(furthestDistanceSquared, dataRange);
                }
            }
            if (candidateCount < max * 2 && !queue.isEmpty() || candidateCount <= 0) continue;
            totalRecords = PoiArrayUtils.processPoiCandidates(candidateBuffer, candidateCount, sourcePosition, topRecords, max);
            if (totalRecords >= max) {
                furthestDistanceSquared = PoiArrayUtils.getFurthestDistance(topRecords, sourcePosition);
            }
            candidateCount = 0;
        }
        if (candidateCount > 0) {
            PoiArrayUtils.processPoiCandidates(candidateBuffer, candidateCount, sourcePosition, topRecords, max);
        }
        for (PoiRecord record : topRecords) {
            if (record == null) continue;
            ret.add(record);
        }
    }

    public static BlockPos findAnyPoiPosition(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, PoiManager.Occupancy occupancy, boolean load) {
        PoiRecord ret = PoiAccess.findAnyPoiRecord(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, occupancy, load);
        return ret == null ? null : ret.getPos();
    }

    public static void findAnyPoiPositions(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, PoiManager.Occupancy occupancy, boolean load, int max, List<Pair<Holder<PoiType>, BlockPos>> ret) {
        HashSet positions = new HashSet();
        Predicate<BlockPos> newPredicate = pos -> {
            if (positionPredicate != null && !positionPredicate.test((BlockPos)pos)) {
                return false;
            }
            return positions.add(pos.immutable());
        };
        ArrayList<PoiRecord> toConvert = new ArrayList<PoiRecord>();
        PoiAccess.findAnyPoiRecords(poiStorage, villagePlaceType, newPredicate, sourcePosition, range, occupancy, load, max, toConvert);
        for (PoiRecord record : toConvert) {
            ret.add(Pair.of(record.getPoiType(), record.getPos()));
        }
    }

    public static PoiRecord findAnyPoiRecord(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, PoiManager.Occupancy occupancy, boolean load) {
        ArrayList<PoiRecord> ret = new ArrayList<PoiRecord>();
        PoiAccess.findAnyPoiRecords(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, occupancy, load, 1, ret);
        return ret.isEmpty() ? null : (PoiRecord)ret.get(0);
    }

    public static void findAnyPoiRecords(PoiManager poiStorage, Predicate<Holder<PoiType>> villagePlaceType, Predicate<BlockPos> positionPredicate, BlockPos sourcePosition, int range, PoiManager.Occupancy occupancy, boolean load, int max, List<PoiRecord> ret) {
        Predicate<? super PoiRecord> occupancyFilter = occupancy.getTest();
        double rangeSquared = range * range;
        int added = 0;
        int lowerX = Mth.floor(sourcePosition.getX() - range) >> 4;
        int lowerY = Math.max(WorldUtil.getMinSection(poiStorage.moonrise$getWorld()), Mth.floor(sourcePosition.getY() - range) >> 4);
        int lowerZ = Mth.floor(sourcePosition.getZ() - range) >> 4;
        int upperX = Mth.floor(sourcePosition.getX() + range) >> 4;
        int upperY = Math.min(WorldUtil.getMaxSection(poiStorage.moonrise$getWorld()), Mth.floor(sourcePosition.getY() + range) >> 4);
        int upperZ = Mth.floor(sourcePosition.getZ() + range) >> 4;
        for (int currZ = lowerZ; currZ <= upperZ; ++currZ) {
            for (int currX = lowerX; currX <= upperX; ++currX) {
                for (int currY = lowerY; currY <= upperY; ++currY) {
                    Reference2ReferenceOpenHashMap<Holder<PoiType>, Set<PoiRecord>> sectionData;
                    PoiSection poiSection;
                    Optional<PoiSection> poiSectionOptional = load ? poiStorage.getOrLoad(CoordinateUtils.getChunkSectionKey(currX, currY, currZ)) : poiStorage.get(CoordinateUtils.getChunkSectionKey(currX, currY, currZ));
                    PoiSection poiSection2 = poiSection = poiSectionOptional == null ? null : (PoiSection)poiSectionOptional.orElse(null);
                    if (poiSection == null || (sectionData = poiSection.getData()).isEmpty()) continue;
                    for (Map.Entry entry : sectionData.entrySet()) {
                        if (!villagePlaceType.test((Holder)entry.getKey())) continue;
                        for (PoiRecord poiData : (Set)entry.getValue()) {
                            BlockPos poiPosition;
                            if (!occupancyFilter.test(poiData) || Math.abs((poiPosition = poiData.getPos()).getX() - sourcePosition.getX()) > range || Math.abs(poiPosition.getZ() - sourcePosition.getZ()) > range || poiPosition.distSqr(sourcePosition) > rangeSquared || positionPredicate != null && !positionPredicate.test(poiPosition)) continue;
                            ret.add(poiData);
                            if (++added < max) continue;
                            return;
                        }
                    }
                }
            }
        }
    }

    private PoiAccess() {
        throw new RuntimeException();
    }
}

