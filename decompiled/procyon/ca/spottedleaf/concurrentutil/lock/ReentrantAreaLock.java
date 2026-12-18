// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.lock;

import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import java.util.Objects;
import java.util.concurrent.locks.LockSupport;
import ca.spottedleaf.concurrentutil.util.IntPairUtil;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;

public final class ReentrantAreaLock
{
    public final int coordinateShift;
    private final ConcurrentLong2ReferenceChainedHashTable<Node> nodes;
    
    public ReentrantAreaLock(final int coordinateShift) {
        this.nodes = ConcurrentLong2ReferenceChainedHashTable.createWithCapacity(128, 0.2f);
        this.coordinateShift = coordinateShift;
    }
    
    public boolean isHeldByCurrentThread(final int x, final int y) {
        final Thread currThread = Thread.currentThread();
        final int shift = this.coordinateShift;
        final int sectionX = x >> shift;
        final int sectionY = y >> shift;
        final long coordinate = IntPairUtil.key(sectionX, sectionY);
        final Node node = this.nodes.get(coordinate);
        return node != null && node.thread == currThread;
    }
    
    public boolean isHeldByCurrentThread(final int centerX, final int centerY, final int radius) {
        return this.isHeldByCurrentThread(centerX - radius, centerY - radius, centerX + radius, centerY + radius);
    }
    
    public boolean isHeldByCurrentThread(final int fromX, final int fromY, final int toX, final int toY) {
        if (fromX > toX || fromY > toY) {
            throw new IllegalArgumentException();
        }
        final Thread currThread = Thread.currentThread();
        final int shift = this.coordinateShift;
        final int fromSectionX = fromX >> shift;
        final int fromSectionY = fromY >> shift;
        final int toSectionX = toX >> shift;
        for (int toSectionY = toY >> shift, currY = fromSectionY; currY <= toSectionY; ++currY) {
            for (int currX = fromSectionX; currX <= toSectionX; ++currX) {
                final long coordinate = IntPairUtil.key(currX, currY);
                final Node node = this.nodes.get(coordinate);
                if (node == null || node.thread != currThread) {
                    return false;
                }
            }
        }
        return true;
    }
    
    public Node tryLock(final int x, final int y) {
        return this.tryLock(x, y, x, y);
    }
    
    public Node tryLock(final int centerX, final int centerY, final int radius) {
        return this.tryLock(centerX - radius, centerY - radius, centerX + radius, centerY + radius);
    }
    
    public Node tryLock(final int fromX, final int fromY, final int toX, final int toY) {
        if (fromX > toX || fromY > toY) {
            throw new IllegalArgumentException();
        }
        final Thread currThread = Thread.currentThread();
        final int shift = this.coordinateShift;
        final int fromSectionX = fromX >> shift;
        final int fromSectionY = fromY >> shift;
        final int toSectionX = toX >> shift;
        final int toSectionY = toY >> shift;
        final long[] areaAffected = new long[(toSectionX - fromSectionX + 1) * (toSectionY - fromSectionY + 1)];
        int areaAffectedLen = 0;
        final Node ret = new Node(this, areaAffected, currThread);
        boolean failed = false;
        for (int currY = fromSectionY; currY <= toSectionY; ++currY) {
            for (int currX = fromSectionX; currX <= toSectionX; ++currX) {
                final long coordinate = IntPairUtil.key(currX, currY);
                final Node prev = this.nodes.putIfAbsent(coordinate, ret);
                if (prev == null) {
                    areaAffected[areaAffectedLen++] = coordinate;
                }
                else if (prev.thread != currThread) {
                    failed = true;
                    break;
                }
            }
        }
        if (!failed) {
            return ret;
        }
        if (areaAffectedLen != 0) {
            for (final long key : areaAffected) {
                if (this.nodes.remove(key) != ret) {
                    throw new IllegalStateException();
                }
            }
            areaAffectedLen = 0;
            Thread unpark;
            while ((unpark = ret.pollOrBlockAdds()) != null) {
                LockSupport.unpark(unpark);
            }
        }
        return null;
    }
    
    public Node lock(final int x, final int y) {
        final Thread currThread = Thread.currentThread();
        final int shift = this.coordinateShift;
        final int sectionX = x >> shift;
        final int sectionY = y >> shift;
        final long coordinate = IntPairUtil.key(sectionX, sectionY);
        final long[] areaAffected = { coordinate };
        final Node ret = new Node(this, areaAffected, currThread);
        long failures = 0L;
        while (true) {
            final Node prev = this.nodes.putIfAbsent(coordinate, ret);
            if (prev == null) {
                ret.areaAffectedLen = 1;
                return ret;
            }
            if (prev.thread == currThread) {
                return ret;
            }
            final Node park = prev;
            ++failures;
            if (failures > 128L && park.add(currThread)) {
                LockSupport.park(park);
            }
            else if (failures < 128L) {
                for (long i = 0L; i < failures; ++i) {
                    Thread.onSpinWait();
                }
                failures <<= 1;
            }
            else if (failures < 1200L) {
                LockSupport.parkNanos(park, 1000L);
                ++failures;
            }
            else {
                Thread.yield();
                LockSupport.parkNanos(park, 100000L * failures);
                ++failures;
            }
        }
    }
    
    public Node lock(final int centerX, final int centerY, final int radius) {
        return this.lock(centerX - radius, centerY - radius, centerX + radius, centerY + radius);
    }
    
    public Node lock(final int fromX, final int fromY, final int toX, final int toY) {
        if (fromX > toX || fromY > toY) {
            throw new IllegalArgumentException();
        }
        final Thread currThread = Thread.currentThread();
        final int shift = this.coordinateShift;
        final int fromSectionX = fromX >> shift;
        final int fromSectionY = fromY >> shift;
        final int toSectionX = toX >> shift;
        final int toSectionY = toY >> shift;
        if (((fromSectionX ^ toSectionX) | (fromSectionY ^ toSectionY)) == 0x0) {
            return this.lock(fromX, fromY);
        }
        final long[] areaAffected = new long[(toSectionX - fromSectionX + 1) * (toSectionY - fromSectionY + 1)];
        int areaAffectedLen = 0;
        final Node ret = new Node(this, areaAffected, currThread);
        long failures = 0L;
        while (true) {
            Node park = null;
            boolean addedToArea = false;
            boolean alreadyOwned = false;
            boolean allOwned = true;
            for (int currY = fromSectionY; currY <= toSectionY; ++currY) {
                for (int currX = fromSectionX; currX <= toSectionX; ++currX) {
                    final long coordinate = IntPairUtil.key(currX, currY);
                    final Node prev = this.nodes.putIfAbsent(coordinate, ret);
                    if (prev == null) {
                        addedToArea = true;
                        allOwned = false;
                        areaAffected[areaAffectedLen++] = coordinate;
                    }
                    else if (prev.thread != currThread) {
                        park = prev;
                        alreadyOwned = true;
                        break;
                    }
                }
            }
            if ((park != null && addedToArea) || (park == null && alreadyOwned && !allOwned)) {
                for (final long key : areaAffected) {
                    if (this.nodes.remove(key) != ret) {
                        throw new IllegalStateException();
                    }
                }
                areaAffectedLen = 0;
                Thread unpark;
                while ((unpark = ret.pollOrBlockAdds()) != null) {
                    LockSupport.unpark(unpark);
                }
            }
            if (park == null) {
                if (alreadyOwned && !allOwned) {
                    throw new IllegalStateException("Improper lock usage: Should never acquire intersecting areas");
                }
                ret.areaAffectedLen = areaAffectedLen;
                return ret;
            }
            else {
                ++failures;
                if (failures > 128L && park.add(currThread)) {
                    LockSupport.park(park);
                }
                else if (failures < 128L) {
                    for (long j = 0L; j < failures; ++j) {
                        Thread.onSpinWait();
                    }
                    failures <<= 1;
                }
                else if (failures < 1200L) {
                    LockSupport.parkNanos(park, 1000L);
                    ++failures;
                }
                else {
                    Thread.yield();
                    LockSupport.parkNanos(park, 100000L * failures);
                    ++failures;
                }
                if (!addedToArea) {
                    continue;
                }
                ret.allowAdds();
            }
        }
    }
    
    public void unlock(final Node node) {
        if (node.lock != this) {
            throw new IllegalStateException("Unlock target lock mismatch");
        }
        final long[] areaAffected = node.areaAffected;
        final int areaAffectedLen = node.areaAffectedLen;
        if (areaAffectedLen == 0) {
            return;
        }
        Objects.checkFromToIndex(0, areaAffectedLen, areaAffected.length);
        for (final long coordinate : areaAffected) {
            if (this.nodes.remove(coordinate, node) != node) {
                throw new IllegalStateException();
            }
        }
        Thread unpark;
        while ((unpark = node.pollOrBlockAdds()) != null) {
            LockSupport.unpark(unpark);
        }
    }
    
    public static final class Node extends MultiThreadedQueue<Thread>
    {
        private final ReentrantAreaLock lock;
        private final long[] areaAffected;
        private int areaAffectedLen;
        private final Thread thread;
        
        private Node(final ReentrantAreaLock lock, final long[] areaAffected, final Thread thread) {
            this.lock = lock;
            this.areaAffected = areaAffected;
            this.thread = thread;
        }
        
        @Override
        public String toString() {
            return "Node{areaAffected=" + IntPairUtil.toString(this.areaAffected, 0, this.areaAffectedLen) + ", thread=" + String.valueOf(this.thread);
        }
    }
}
