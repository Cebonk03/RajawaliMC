// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import java.util.Map;
import com.universeprojects.util.collection.util.PoiArrayUtils;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.util.Optional;
import java.util.Collection;
import net.minecraft.core.Vec3i;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.util.Mth;
import com.universeprojects.util.collection.lists.PoiRecordList;
import java.util.function.BiPredicate;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.village.poi.PoiManager;

public final class PoiAccess
{
    private static final long X_DELTA = 4398046511104L;
    private static final long Y_DELTA = 1L;
    private static final long Z_DELTA = 1048576L;
    
    protected static double clamp(final double val, final double min, final double max) {
        return (val < min) ? min : ((val > max) ? max : val);
    }
    
    protected static double getSmallestDistanceSquared(final double boxMinX, final double boxMinY, final double boxMinZ, final double boxMaxX, final double boxMaxY, final double boxMaxZ, final double circleX, final double circleY, final double circleZ) {
        if (circleX >= boxMinX && circleX <= boxMaxX && circleY >= boxMinY && circleY <= boxMaxY && circleZ >= boxMinZ && circleZ <= boxMaxZ) {
            return 0.0;
        }
        final double boxWidthX = (boxMaxX - boxMinX) / 2.0;
        final double boxWidthY = (boxMaxY - boxMinY) / 2.0;
        final double boxWidthZ = (boxMaxZ - boxMinZ) / 2.0;
        final double boxCenterX = (boxMinX + boxMaxX) / 2.0;
        final double boxCenterY = (boxMinY + boxMaxY) / 2.0;
        final double boxCenterZ = (boxMinZ + boxMaxZ) / 2.0;
        double centerDiffX = circleX - boxCenterX;
        double centerDiffY = circleY - boxCenterY;
        double centerDiffZ = circleZ - boxCenterZ;
        centerDiffX = circleX - (clamp(centerDiffX, -boxWidthX, boxWidthX) + boxCenterX);
        centerDiffY = circleY - (clamp(centerDiffY, -boxWidthY, boxWidthY) + boxCenterY);
        centerDiffZ = circleZ - (clamp(centerDiffZ, -boxWidthZ, boxWidthZ) + boxCenterZ);
        return centerDiffX * centerDiffX + centerDiffY * centerDiffY + centerDiffZ * centerDiffZ;
    }
    
    protected static long getKey(final int minSection, final int maxSection, final int section, final int radius) {
        return ((long)maxSection & 0xFFFFL) << 48 | ((long)minSection & 0xFFFFL) << 32 | ((long)section & 0xFFFFL) << 16 | ((long)radius & 0xFFFFL) << 0;
    }
    
    public static BlockPos findClosestPoiDataPosition(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load) {
        final PoiRecord ret = findClosestPoiDataRecord(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load);
        return (ret == null) ? null : ret.getPos();
    }
    
    public static Pair<Holder<PoiType>, BlockPos> findClosestPoiDataTypeAndPosition(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load) {
        final PoiRecord ret = findClosestPoiDataRecord(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load);
        return (ret == null) ? null : Pair.of(ret.getPoiType(), ret.getPos());
    }
    
    public static void findClosestPoiDataPositions(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load, final Set<BlockPos> ret) {
        final Set<BlockPos> positions = new HashSet<BlockPos>();
        final Predicate<BlockPos> newPredicate = pos -> (positionPredicate == null || positionPredicate.test(pos)) && positions.add(pos.immutable());
        final List<PoiRecord> toConvert = new ArrayList<PoiRecord>();
        findClosestPoiDataRecords(poiStorage, villagePlaceType, newPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load, toConvert);
        for (final PoiRecord record : toConvert) {
            ret.add(record.getPos());
        }
    }
    
    public static PoiRecord findClosestPoiDataRecord(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load) {
        final List<PoiRecord> ret = new ArrayList<PoiRecord>();
        findClosestPoiDataRecords(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load, ret);
        return ret.isEmpty() ? null : ret.get(0);
    }
    
    public static PoiRecord findClosestPoiDataRecord(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final BiPredicate<Holder<PoiType>, BlockPos> predicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load) {
        final List<PoiRecord> ret = new ArrayList<PoiRecord>();
        findClosestPoiDataRecords(poiStorage, villagePlaceType, predicate, sourcePosition, range, maxDistanceSquared, occupancy, load, ret);
        return ret.isEmpty() ? null : ret.get(0);
    }
    
    public static void findClosestPoiDataRecords(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load, final List<PoiRecord> ret) {
        final BiPredicate<Holder<PoiType>, BlockPos> predicate = (positionPredicate != null) ? ((type, pos) -> positionPredicate.test(pos)) : null;
        findClosestPoiDataRecords(poiStorage, villagePlaceType, predicate, sourcePosition, range, maxDistanceSquared, occupancy, load, ret);
    }
    
    public static void findClosestPoiDataRecords(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final BiPredicate<Holder<PoiType>, BlockPos> predicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load, final List<PoiRecord> ret) {
        final Predicate<? super PoiRecord> occupancyFilter = occupancy.getTest();
        final PoiRecordList closestRecords = new PoiRecordList();
        double closestDistanceSquared = maxDistanceSquared;
        final int sourceX = sourcePosition.getX();
        final int sourceY = sourcePosition.getY();
        final int sourceZ = sourcePosition.getZ();
        final int lowerX = Mth.floor((float)(sourceX - range)) >> 4;
        final int lowerY = WorldUtil.getMinSection(poiStorage.moonrise$getWorld());
        final int lowerZ = Mth.floor((float)(sourceZ - range)) >> 4;
        final int upperX = Mth.floor((float)(sourceX + range)) >> 4;
        final int upperY = WorldUtil.getMaxSection(poiStorage.moonrise$getWorld());
        final int upperZ = Mth.floor((float)(sourceZ + range)) >> 4;
        final int centerX = sourceX >> 4;
        final int centerY = Mth.clamp(sourceY >> 4, lowerY, upperY);
        final int centerZ = sourceZ >> 4;
        final long centerKey = CoordinateUtils.getChunkSectionKey(centerX, centerY, centerZ);
        final int minRangeX = sourceX - range;
        final int maxRangeX = sourceX + range;
        final int minRangeZ = sourceZ - range;
        final int maxRangeZ = sourceZ + range;
        final LongArrayFIFOQueue queue = new LongArrayFIFOQueue(128);
        final LongOpenHashSet seen = new LongOpenHashSet(512, 0.8f);
        seen.add(centerKey);
        queue.enqueue(centerKey);
        while (!queue.isEmpty()) {
            final long key = queue.dequeueLong();
            final int sectionX = CoordinateUtils.getChunkSectionX(key);
            final int sectionY = CoordinateUtils.getChunkSectionY(key);
            final int sectionZ = CoordinateUtils.getChunkSectionZ(key);
            if ((sectionX - lowerX | upperX - sectionX | sectionY - lowerY | upperY - sectionY | sectionZ - lowerZ | upperZ - sectionZ) < 0) {
                continue;
            }
            final int shiftedSectionX = sectionX << 4;
            final int shiftedSectionY = sectionY << 4;
            final int shiftedSectionZ = sectionZ << 4;
            final double sectionDistanceSquared = getSmallestDistanceSquared(shiftedSectionX + 0.5, shiftedSectionY + 0.5, shiftedSectionZ + 0.5, shiftedSectionX + 15.5, shiftedSectionY + 15.5, shiftedSectionZ + 15.5, sourcePosition.getX(), sourcePosition.getY(), sourcePosition.getZ());
            if (sectionDistanceSquared > closestDistanceSquared) {
                continue;
            }
            final long baseKey = CoordinateUtils.getChunkSectionKey(sectionX, sectionY, sectionZ);
            long neighborKey = baseKey + 4398046511104L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            neighborKey = baseKey - 4398046511104L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            neighborKey = baseKey + 1L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            neighborKey = baseKey - 1L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            neighborKey = baseKey + 1048576L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            neighborKey = baseKey - 1048576L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            final Optional<PoiSection> poiSectionOptional = load ? poiStorage.getOrLoad(key) : poiStorage.get(key);
            if (poiSectionOptional == null) {
                continue;
            }
            if (!poiSectionOptional.isPresent()) {
                continue;
            }
            final PoiSection poiSection = poiSectionOptional.get();
            final Reference2ReferenceOpenHashMap<Holder<PoiType>, Set<PoiRecord>> sectionData = poiSection.getData();
            if (sectionData.isEmpty()) {
                continue;
            }
            for (final Reference2ReferenceMap.Entry<Holder<PoiType>, Set<PoiRecord>> entry : sectionData.reference2ReferenceEntrySet()) {
                if (!villagePlaceType.test(entry.getKey())) {
                    continue;
                }
                for (final PoiRecord poiData : entry.getValue()) {
                    if (!occupancyFilter.test(poiData)) {
                        continue;
                    }
                    final BlockPos poiPosition = poiData.getPos();
                    final int poiX = poiPosition.getX();
                    final int poiZ = poiPosition.getZ();
                    if ((poiX - minRangeX | maxRangeX - poiX | poiZ - minRangeZ | maxRangeZ - poiZ) < 0) {
                        continue;
                    }
                    final double dataRange = poiPosition.distSqr(sourcePosition);
                    if (dataRange > closestDistanceSquared) {
                        continue;
                    }
                    if (predicate != null && !predicate.test(poiData.getPoiType(), poiPosition)) {
                        continue;
                    }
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
    
    public static BlockPos findNearestPoiPosition(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load) {
        final PoiRecord ret = findNearestPoiRecord(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load);
        return (ret == null) ? null : ret.getPos();
    }
    
    public static void findNearestPoiPositions(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load, final int max, final List<Pair<Holder<PoiType>, BlockPos>> ret) {
        final ObjectOpenHashSet<BlockPos> positions = new ObjectOpenHashSet<BlockPos>();
        final Predicate<BlockPos> newPredicate = pos -> (positionPredicate == null || positionPredicate.test(pos)) && positions.add(pos.immutable());
        final List<PoiRecord> toConvert = new ArrayList<PoiRecord>();
        findNearestPoiRecords(poiStorage, villagePlaceType, newPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load, max, toConvert);
        for (final PoiRecord record : toConvert) {
            ret.add(Pair.of(record.getPoiType(), record.getPos()));
        }
    }
    
    public static PoiRecord findNearestPoiRecord(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load) {
        final List<PoiRecord> ret = new ArrayList<PoiRecord>();
        findNearestPoiRecords(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, maxDistanceSquared, occupancy, load, 1, ret);
        return ret.isEmpty() ? null : ret.get(0);
    }
    
    public static void findNearestPoiRecords(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final double maxDistanceSquared, final PoiManager.Occupancy occupancy, final boolean load, final int max, final List<PoiRecord> ret) {
        final Predicate<? super PoiRecord> occupancyFilter = occupancy.getTest();
        final PoiRecord[] topRecords = new PoiRecord[max];
        PoiRecord[] candidateBuffer = new PoiRecord[max * 4];
        int candidateCount = 0;
        int totalRecords = 0;
        double furthestDistanceSquared = maxDistanceSquared;
        final int sourceX = sourcePosition.getX();
        final int sourceY = sourcePosition.getY();
        final int sourceZ = sourcePosition.getZ();
        final int lowerX = Mth.floor((float)(sourceX - range)) >> 4;
        final int lowerY = WorldUtil.getMinSection(poiStorage.moonrise$getWorld());
        final int lowerZ = Mth.floor((float)(sourceZ - range)) >> 4;
        final int upperX = Mth.floor((float)(sourceX + range)) >> 4;
        final int upperY = WorldUtil.getMaxSection(poiStorage.moonrise$getWorld());
        final int upperZ = Mth.floor((float)(sourceZ + range)) >> 4;
        final int centerX = sourceX >> 4;
        final int centerY = Mth.clamp(sourceY >> 4, lowerY, upperY);
        final int centerZ = sourceZ >> 4;
        final long centerKey = CoordinateUtils.getChunkSectionKey(centerX, centerY, centerZ);
        final int minRangeX = sourceX - range;
        final int maxRangeX = sourceX + range;
        final int minRangeZ = sourceZ - range;
        final int maxRangeZ = sourceZ + range;
        final LongArrayFIFOQueue queue = new LongArrayFIFOQueue(128);
        final LongOpenHashSet seen = new LongOpenHashSet(512, 0.8f);
        seen.add(centerKey);
        queue.enqueue(centerKey);
        while (!queue.isEmpty()) {
            final long key = queue.dequeueLong();
            final int sectionX = CoordinateUtils.getChunkSectionX(key);
            final int sectionY = CoordinateUtils.getChunkSectionY(key);
            final int sectionZ = CoordinateUtils.getChunkSectionZ(key);
            if ((sectionX - lowerX | upperX - sectionX | sectionY - lowerY | upperY - sectionY | sectionZ - lowerZ | upperZ - sectionZ) < 0) {
                continue;
            }
            final double sectionDistanceSquared = getSmallestDistanceSquared((sectionX << 4) + 0.5, (sectionY << 4) + 0.5, (sectionZ << 4) + 0.5, (sectionX << 4) + 15.5, (sectionY << 4) + 15.5, (sectionZ << 4) + 15.5, sourcePosition.getX(), sourcePosition.getY(), sourcePosition.getZ());
            if (sectionDistanceSquared > ((totalRecords >= max) ? furthestDistanceSquared : maxDistanceSquared)) {
                continue;
            }
            final long baseKey = CoordinateUtils.getChunkSectionKey(sectionX, sectionY, sectionZ);
            long neighborKey = baseKey + 4398046511104L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            neighborKey = baseKey - 4398046511104L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            neighborKey = baseKey + 1L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            neighborKey = baseKey - 1L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            neighborKey = baseKey + 1048576L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            neighborKey = baseKey - 1048576L;
            if (seen.add(neighborKey)) {
                queue.enqueue(neighborKey);
            }
            final Optional<PoiSection> poiSectionOptional = load ? poiStorage.getOrLoad(key) : poiStorage.get(key);
            if (poiSectionOptional == null) {
                continue;
            }
            if (!poiSectionOptional.isPresent()) {
                continue;
            }
            final PoiSection poiSection = poiSectionOptional.get();
            final Reference2ReferenceOpenHashMap<Holder<PoiType>, Set<PoiRecord>> sectionData = poiSection.getData();
            if (sectionData.isEmpty()) {
                continue;
            }
            for (final Reference2ReferenceMap.Entry<Holder<PoiType>, Set<PoiRecord>> entry : sectionData.reference2ReferenceEntrySet()) {
                if (!villagePlaceType.test(entry.getKey())) {
                    continue;
                }
                for (final PoiRecord poiData : entry.getValue()) {
                    if (!occupancyFilter.test(poiData)) {
                        continue;
                    }
                    final BlockPos poiPosition = poiData.getPos();
                    final int poiX = poiPosition.getX();
                    final int poiZ = poiPosition.getZ();
                    if ((poiX - minRangeX | maxRangeX - poiX | poiZ - minRangeZ | maxRangeZ - poiZ) < 0) {
                        continue;
                    }
                    final double dataRange = poiPosition.distSqr(sourcePosition);
                    if (dataRange > maxDistanceSquared) {
                        continue;
                    }
                    if (dataRange > furthestDistanceSquared && totalRecords >= max) {
                        continue;
                    }
                    if (positionPredicate != null && !positionPredicate.test(poiPosition)) {
                        continue;
                    }
                    if (candidateCount >= candidateBuffer.length) {
                        final PoiRecord[] newBuffer = new PoiRecord[candidateBuffer.length * 2];
                        System.arraycopy(candidateBuffer, 0, newBuffer, 0, candidateBuffer.length);
                        candidateBuffer = newBuffer;
                    }
                    candidateBuffer[candidateCount++] = poiData;
                    if (totalRecords >= max && dataRange >= furthestDistanceSquared) {
                        continue;
                    }
                    furthestDistanceSquared = Math.max(furthestDistanceSquared, dataRange);
                }
            }
            if ((candidateCount < max * 2 && !queue.isEmpty()) || candidateCount <= 0) {
                continue;
            }
            totalRecords = PoiArrayUtils.processPoiCandidates(candidateBuffer, candidateCount, sourcePosition, topRecords, max);
            if (totalRecords >= max) {
                furthestDistanceSquared = PoiArrayUtils.getFurthestDistance(topRecords, sourcePosition);
            }
            candidateCount = 0;
        }
        if (candidateCount > 0) {
            PoiArrayUtils.processPoiCandidates(candidateBuffer, candidateCount, sourcePosition, topRecords, max);
        }
        for (final PoiRecord record : topRecords) {
            if (record != null) {
                ret.add(record);
            }
        }
    }
    
    public static BlockPos findAnyPoiPosition(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final PoiManager.Occupancy occupancy, final boolean load) {
        final PoiRecord ret = findAnyPoiRecord(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, occupancy, load);
        return (ret == null) ? null : ret.getPos();
    }
    
    public static void findAnyPoiPositions(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final PoiManager.Occupancy occupancy, final boolean load, final int max, final List<Pair<Holder<PoiType>, BlockPos>> ret) {
        final Set<BlockPos> positions = new HashSet<BlockPos>();
        final Predicate<BlockPos> newPredicate = pos -> (positionPredicate == null || positionPredicate.test(pos)) && positions.add(pos.immutable());
        final List<PoiRecord> toConvert = new ArrayList<PoiRecord>();
        findAnyPoiRecords(poiStorage, villagePlaceType, newPredicate, sourcePosition, range, occupancy, load, max, toConvert);
        for (final PoiRecord record : toConvert) {
            ret.add(Pair.of(record.getPoiType(), record.getPos()));
        }
    }
    
    public static PoiRecord findAnyPoiRecord(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final PoiManager.Occupancy occupancy, final boolean load) {
        final List<PoiRecord> ret = new ArrayList<PoiRecord>();
        findAnyPoiRecords(poiStorage, villagePlaceType, positionPredicate, sourcePosition, range, occupancy, load, 1, ret);
        return ret.isEmpty() ? null : ret.get(0);
    }
    
    public static void findAnyPoiRecords(final PoiManager poiStorage, final Predicate<Holder<PoiType>> villagePlaceType, final Predicate<BlockPos> positionPredicate, final BlockPos sourcePosition, final int range, final PoiManager.Occupancy occupancy, final boolean load, final int max, final List<PoiRecord> ret) {
        final Predicate<? super PoiRecord> occupancyFilter = occupancy.getTest();
        final double rangeSquared = range * range;
        int added = 0;
        final int lowerX = Mth.floor((float)(sourcePosition.getX() - range)) >> 4;
        final int lowerY = Math.max(WorldUtil.getMinSection(poiStorage.moonrise$getWorld()), Mth.floor((float)(sourcePosition.getY() - range)) >> 4);
        final int lowerZ = Mth.floor((float)(sourcePosition.getZ() - range)) >> 4;
        final int upperX = Mth.floor((float)(sourcePosition.getX() + range)) >> 4;
        final int upperY = Math.min(WorldUtil.getMaxSection(poiStorage.moonrise$getWorld()), Mth.floor((float)(sourcePosition.getY() + range)) >> 4);
        for (int upperZ = Mth.floor((float)(sourcePosition.getZ() + range)) >> 4, currZ = lowerZ; currZ <= upperZ; ++currZ) {
            for (int currX = lowerX; currX <= upperX; ++currX) {
                for (int currY = lowerY; currY <= upperY; ++currY) {
                    final Optional<PoiSection> poiSectionOptional = load ? poiStorage.getOrLoad(CoordinateUtils.getChunkSectionKey(currX, currY, currZ)) : poiStorage.get(CoordinateUtils.getChunkSectionKey(currX, currY, currZ));
                    final PoiSection poiSection = (poiSectionOptional == null) ? null : poiSectionOptional.orElse(null);
                    if (poiSection != null) {
                        final Map<Holder<PoiType>, Set<PoiRecord>> sectionData = poiSection.getData();
                        if (!sectionData.isEmpty()) {
                            for (final Map.Entry<Holder<PoiType>, Set<PoiRecord>> entry : sectionData.entrySet()) {
                                if (!villagePlaceType.test(entry.getKey())) {
                                    continue;
                                }
                                for (final PoiRecord poiData : entry.getValue()) {
                                    if (!occupancyFilter.test(poiData)) {
                                        continue;
                                    }
                                    final BlockPos poiPosition = poiData.getPos();
                                    if (Math.abs(poiPosition.getX() - sourcePosition.getX()) > range) {
                                        continue;
                                    }
                                    if (Math.abs(poiPosition.getZ() - sourcePosition.getZ()) > range) {
                                        continue;
                                    }
                                    if (poiPosition.distSqr(sourcePosition) > rangeSquared) {
                                        continue;
                                    }
                                    if (positionPredicate != null && !positionPredicate.test(poiPosition)) {
                                        continue;
                                    }
                                    ret.add(poiData);
                                    if (++added >= max) {
                                        return;
                                    }
                                }
                            }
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
