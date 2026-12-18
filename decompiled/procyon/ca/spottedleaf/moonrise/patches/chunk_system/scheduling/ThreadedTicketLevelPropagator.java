// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.scheduling;

import java.util.Arrays;
import it.unimi.dsi.fastutil.shorts.Short2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import java.util.ArrayList;
import java.util.concurrent.locks.LockSupport;
import java.lang.invoke.VarHandle;
import java.util.Iterator;
import it.unimi.dsi.fastutil.shorts.Short2ByteMap;
import ca.spottedleaf.concurrentutil.lock.ReentrantAreaLock;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkProgressionTask;
import java.util.List;
import it.unimi.dsi.fastutil.longs.Long2ByteLinkedOpenHashMap;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;

public abstract class ThreadedTicketLevelPropagator
{
    public static final int SECTION_SHIFT = 6;
    public static final int SECTION_SIZE = 64;
    private static final int LEVEL_BITS = 6;
    private static final int LEVEL_COUNT = 64;
    private static final int MIN_SOURCE_LEVEL = 1;
    private static final int MAX_SOURCE_LEVEL = 62;
    private final UpdateQueue updateQueue;
    private final ConcurrentLong2ReferenceChainedHashTable<Section> sections;
    
    private static int getMaxSchedulingRadius() {
        return 2 * ChunkTaskScheduler.getMaxAccessRadius();
    }
    
    public ThreadedTicketLevelPropagator() {
        this.updateQueue = new UpdateQueue();
        this.sections = new ConcurrentLong2ReferenceChainedHashTable<Section>();
    }
    
    public void setSource(final int posX, final int posZ, final int to) {
        if (to < 1 || to > 62) {
            throw new IllegalArgumentException("Source: " + to);
        }
        final int sectionX = posX >> 6;
        final int sectionZ = posZ >> 6;
        final long coordinate = CoordinateUtils.getChunkKey(sectionX, sectionZ);
        Section section = this.sections.get(coordinate);
        if (section == null && null != this.sections.putIfAbsent(coordinate, section = new Section(sectionX, sectionZ))) {
            throw new IllegalStateException("Race condition while creating new section");
        }
        final int localIdx = (posX & 0x3F) | (posZ & 0x3F) << 6;
        final short sLocalIdx = (short)localIdx;
        final short sourceAndLevel = section.levels[localIdx];
        final int currentSource = sourceAndLevel >>> 8 & 0xFF;
        if (currentSource == to) {
            section.queuedSources.replace(sLocalIdx, (byte)to);
            return;
        }
        if (section.queuedSources.put(sLocalIdx, (byte)to) == -1 && section.queuedSources.size() == 1) {
            this.queueSectionUpdate(section);
        }
    }
    
    public void removeSource(final int posX, final int posZ) {
        final int sectionX = posX >> 6;
        final int sectionZ = posZ >> 6;
        final long coordinate = CoordinateUtils.getChunkKey(sectionX, sectionZ);
        final Section section = this.sections.get(coordinate);
        if (section == null) {
            return;
        }
        final int localIdx = (posX & 0x3F) | (posZ & 0x3F) << 6;
        final short sLocalIdx = (short)localIdx;
        final int currentSource = section.levels[localIdx] >>> 8 & 0xFF;
        if (currentSource == 0) {
            section.queuedSources.replace(sLocalIdx, (byte)0);
            return;
        }
        if (section.queuedSources.put(sLocalIdx, (byte)0) == -1 && section.queuedSources.size() == 1) {
            this.queueSectionUpdate(section);
        }
    }
    
    private void queueSectionUpdate(final Section section) {
        this.updateQueue.append(new UpdateQueue.UpdateQueueNode(section, null));
    }
    
    public boolean hasPendingUpdates() {
        return !this.updateQueue.isEmpty();
    }
    
    protected abstract void processLevelUpdates(final Long2ByteLinkedOpenHashMap p0);
    
    protected abstract void processSchedulingUpdates(final Long2ByteLinkedOpenHashMap p0, final List<ChunkProgressionTask> p1, final List<NewChunkHolder> p2);
    
    public boolean performUpdate(final int sectionX, final int sectionZ, final ReentrantAreaLock schedulingLock, final List<ChunkProgressionTask> scheduledTasks, final List<NewChunkHolder> changedFullStatus) {
        if (!this.hasPendingUpdates()) {
            return false;
        }
        final long coordinate = CoordinateUtils.getChunkKey(sectionX, sectionZ);
        final Section section = this.sections.get(coordinate);
        if (section == null || section.queuedSources.isEmpty()) {
            return false;
        }
        final Propagator propagator = Propagator.acquirePropagator();
        final boolean ret = this.performUpdate(section, null, propagator, null, schedulingLock, scheduledTasks, changedFullStatus);
        Propagator.returnPropagator(propagator);
        return ret;
    }
    
    private boolean performUpdate(final Section section, final UpdateQueue.UpdateQueueNode node, final Propagator propagator, final ReentrantAreaLock ticketLock, final ReentrantAreaLock schedulingLock, final List<ChunkProgressionTask> scheduledTasks, final List<NewChunkHolder> changedFullStatus) {
        final int sectionX = section.sectionX;
        final int sectionZ = section.sectionZ;
        final int rad1MinX = sectionX - 1 << 6;
        final int rad1MinZ = sectionZ - 1 << 6;
        final int rad1MaxX = sectionX + 1 << 6 | 0x3F;
        final int rad1MaxZ = sectionZ + 1 << 6 | 0x3F;
        propagator.setupEncodeOffset(sectionX, sectionZ);
        final int coordinateOffset = propagator.coordinateOffset;
        final ReentrantAreaLock.Node ticketNode = (ticketLock == null) ? null : ticketLock.lock(rad1MinX, rad1MinZ, rad1MaxX, rad1MaxZ);
        boolean ret;
        try {
            if (section != this.sections.get(CoordinateUtils.getChunkKey(sectionX, sectionZ))) {
                if (node != null) {
                    this.updateQueue.remove(node);
                }
                return false;
            }
            final int oldSourceSize = section.sources.size();
            final Iterator<Short2ByteMap.Entry> iterator = section.queuedSources.short2ByteEntrySet().fastIterator();
            while (iterator.hasNext()) {
                final Short2ByteMap.Entry entry = iterator.next();
                final int pos = entry.getShortKey();
                final int posX = (pos & 0x3F) | sectionX << 6;
                final int posZ = (pos >> 6 & 0x3F) | sectionZ << 6;
                final int newSource = entry.getByteValue();
                final short currentEncoded = section.levels[pos];
                final int currLevel = currentEncoded & 0xFF;
                final int prevSource = currentEncoded >>> 8 & 0xFF;
                if (prevSource == newSource) {
                    continue;
                }
                if ((prevSource < currLevel && newSource <= currLevel) || newSource == currLevel) {
                    section.levels[pos] = (short)(currLevel | newSource << 8);
                }
                else {
                    section.levels[pos] = (short)(newSource | newSource << 8);
                    propagator.updatedPositions.put(CoordinateUtils.getChunkKey(posX, posZ), (byte)newSource);
                    if (newSource != 0) {
                        propagator.appendToIncreaseQueue(((long)(posX + (posZ << 9) + coordinateOffset) & 0x3FFFFL) | ((long)newSource & 0x3FL) << 18 | 0x757000000L);
                    }
                    if (newSource < currLevel) {
                        propagator.appendToDecreaseQueue(((long)(posX + (posZ << 9) + coordinateOffset) & 0x3FFFFL) | ((long)currLevel & 0x3FL) << 18 | 0x757000000L);
                    }
                }
                if (newSource == 0) {
                    section.sources.remove((short)pos);
                }
                else {
                    if (prevSource != 0) {
                        continue;
                    }
                    section.sources.add((short)pos);
                }
            }
            section.queuedSources.clear();
            final int newSourceSize = section.sources.size();
            if (oldSourceSize == 0 && newSourceSize != 0) {
                for (int dz = -1; dz <= 1; ++dz) {
                    for (int dx = -1; dx <= 1; ++dx) {
                        if ((dx | dz) != 0x0) {
                            final int offX = dx + sectionX;
                            final int offZ = dz + sectionZ;
                            final long coordinate = CoordinateUtils.getChunkKey(offX, offZ);
                            final Section section2;
                            final Section neighbour = section2 = this.sections.computeIfAbsent(coordinate, keyInMap -> new Section(CoordinateUtils.getChunkX(keyInMap), CoordinateUtils.getChunkZ(keyInMap)));
                            ++section2.oneRadNeighboursWithSources;
                            if (neighbour.oneRadNeighboursWithSources <= 0 || neighbour.oneRadNeighboursWithSources > 8) {
                                throw new IllegalStateException(Integer.toString(neighbour.oneRadNeighboursWithSources));
                            }
                        }
                    }
                }
            }
            if (propagator.hasUpdates()) {
                propagator.setupCaches(this, sectionX, sectionZ, 1);
                propagator.performDecrease();
                propagator.destroyCaches();
            }
            if (newSourceSize == 0) {
                final boolean decrementRef = oldSourceSize != 0;
                for (int dz2 = -1; dz2 <= 1; ++dz2) {
                    for (int dx2 = -1; dx2 <= 1; ++dx2) {
                        final int offX2 = dx2 + sectionX;
                        final int offZ2 = dz2 + sectionZ;
                        final long coordinate2 = CoordinateUtils.getChunkKey(offX2, offZ2);
                        final Section neighbour2 = this.sections.get(coordinate2);
                        if (neighbour2 == null) {
                            if (oldSourceSize != 0 || (dx2 | dz2) == 0x0) {
                                throw new IllegalStateException("??");
                            }
                        }
                        else {
                            if (decrementRef && (dx2 | dz2) != 0x0) {
                                final Section section3 = neighbour2;
                                --section3.oneRadNeighboursWithSources;
                            }
                            if (neighbour2.oneRadNeighboursWithSources == 0) {
                                if (neighbour2.queuedSources.isEmpty() && neighbour2.sources.isEmpty()) {
                                    this.sections.remove(coordinate2);
                                }
                            }
                            else if (neighbour2.oneRadNeighboursWithSources < 0 || neighbour2.oneRadNeighboursWithSources > 8) {
                                throw new IllegalStateException(Integer.toString(neighbour2.oneRadNeighboursWithSources));
                            }
                        }
                    }
                }
            }
            ret = !propagator.updatedPositions.isEmpty();
            if (ret) {
                this.processLevelUpdates(propagator.updatedPositions);
                if (!propagator.updatedPositions.isEmpty()) {
                    final int maxScheduleRadius = getMaxSchedulingRadius();
                    final ReentrantAreaLock.Node schedulingNode = schedulingLock.lock(rad1MinX - maxScheduleRadius, rad1MinZ - maxScheduleRadius, rad1MaxX + maxScheduleRadius, rad1MaxZ + maxScheduleRadius);
                    try {
                        this.processSchedulingUpdates(propagator.updatedPositions, scheduledTasks, changedFullStatus);
                    }
                    finally {
                        schedulingLock.unlock(schedulingNode);
                    }
                }
                propagator.updatedPositions.clear();
            }
        }
        finally {
            if (ticketLock != null) {
                ticketLock.unlock(ticketNode);
            }
        }
        if (node != null) {
            this.updateQueue.remove(node);
        }
        return ret;
    }
    
    public boolean performUpdates(final ReentrantAreaLock ticketLock, final ReentrantAreaLock schedulingLock, final List<ChunkProgressionTask> scheduledTasks, final List<NewChunkHolder> changedFullStatus) {
        if (this.updateQueue.isEmpty()) {
            return false;
        }
        final long maxOrder = this.updateQueue.getLastOrder();
        boolean updated = false;
        Propagator propagator = null;
        while (true) {
            final UpdateQueue.UpdateQueueNode toUpdate = this.updateQueue.acquireNextOrWait(maxOrder);
            if (toUpdate == null) {
                if (!this.updateQueue.hasRemainingUpdates(maxOrder)) {
                    break;
                }
                continue;
            }
            else {
                if (propagator == null) {
                    propagator = Propagator.acquirePropagator();
                }
                updated |= this.performUpdate(toUpdate.section, toUpdate, propagator, ticketLock, schedulingLock, scheduledTasks, changedFullStatus);
            }
        }
        if (propagator != null) {
            Propagator.returnPropagator(propagator);
        }
        return updated;
    }
    
    private static final class UpdateQueue
    {
        private volatile UpdateQueueNode head;
        private volatile UpdateQueueNode tail;
        private static final VarHandle HEAD_HANDLE;
        private static final VarHandle TAIL_HANDLE;
        
        private final void setHeadPlain(final UpdateQueueNode newHead) {
            UpdateQueue.HEAD_HANDLE.set(this, newHead);
        }
        
        private final void setHeadOpaque(final UpdateQueueNode newHead) {
            UpdateQueue.HEAD_HANDLE.setOpaque(this, newHead);
        }
        
        private final UpdateQueueNode getHeadPlain() {
            return UpdateQueue.HEAD_HANDLE.get(this);
        }
        
        private final UpdateQueueNode getHeadOpaque() {
            return UpdateQueue.HEAD_HANDLE.getOpaque(this);
        }
        
        private final UpdateQueueNode getHeadAcquire() {
            return UpdateQueue.HEAD_HANDLE.getAcquire(this);
        }
        
        private final void setTailPlain(final UpdateQueueNode newTail) {
            UpdateQueue.TAIL_HANDLE.set(this, newTail);
        }
        
        private final void setTailOpaque(final UpdateQueueNode newTail) {
            UpdateQueue.TAIL_HANDLE.setOpaque(this, newTail);
        }
        
        private final UpdateQueueNode getTailPlain() {
            return UpdateQueue.TAIL_HANDLE.get(this);
        }
        
        private final UpdateQueueNode getTailOpaque() {
            return UpdateQueue.TAIL_HANDLE.getOpaque(this);
        }
        
        public UpdateQueue() {
            final UpdateQueueNode dummy = new UpdateQueueNode(null, null);
            dummy.order = -1L;
            dummy.preventAdds();
            this.setHeadPlain(dummy);
            this.setTailPlain(dummy);
        }
        
        public boolean isEmpty() {
            return this.peek() == null;
        }
        
        public boolean hasRemainingUpdates(final long maxUpdate) {
            final UpdateQueueNode node = this.peek();
            return node != null && node.order <= maxUpdate;
        }
        
        public long getLastOrder() {
            UpdateQueueNode curr;
            final UpdateQueueNode tail = curr = this.getTailOpaque();
            while (true) {
                final UpdateQueueNode next = curr.getNextVolatile();
                if (next == null) {
                    break;
                }
                curr = next;
            }
            if (this.getTailOpaque() == tail && curr != tail) {
                this.setTailOpaque(curr);
            }
            return curr.order;
        }
        
        private static void await(final UpdateQueueNode node) {
            final Thread currThread = Thread.currentThread();
            node.add(currThread);
            while (node.getSectionVolatile() != null) {
                LockSupport.park();
            }
        }
        
        public UpdateQueueNode acquireNextOrWait(final long maxOrder) {
            final List<UpdateQueueNode> blocking = new ArrayList<UpdateQueueNode>();
        Label_0134:
            for (UpdateQueueNode curr = this.peek(); curr != null && curr.order <= maxOrder; curr = curr.getNextVolatile()) {
                if (curr.getSectionVolatile() != null) {
                    if (curr.getUpdatingVolatile()) {
                        blocking.add(curr);
                    }
                    else {
                        for (int i = 0, len = blocking.size(); i < len; ++i) {
                            final UpdateQueueNode node = blocking.get(i);
                            if (node.intersects(curr)) {
                                continue Label_0134;
                            }
                        }
                        if (!curr.getAndSetUpdatingVolatile(true)) {
                            return curr;
                        }
                        blocking.add(curr);
                    }
                }
            }
            if (!blocking.isEmpty()) {
                await(blocking.get(0));
            }
            return null;
        }
        
        public UpdateQueueNode peek() {
            UpdateQueueNode curr;
            final UpdateQueueNode head = curr = this.getHeadOpaque();
            while (true) {
                final UpdateQueueNode next = curr.getNextVolatile();
                final Section element = curr.getSectionVolatile();
                if (element != null) {
                    if (this.getHeadOpaque() == head && curr != head) {
                        this.setHeadOpaque(curr);
                    }
                    return curr;
                }
                if (next == null) {
                    if (this.getHeadOpaque() == head && curr != head) {
                        this.setHeadOpaque(curr);
                    }
                    return null;
                }
                curr = next;
            }
        }
        
        public void remove(final UpdateQueueNode node) {
            node.setSectionVolatile(null);
            this.peek();
            Thread unpark;
            while ((unpark = node.poll()) != null) {
                LockSupport.unpark(unpark);
            }
        }
        
        public void append(final UpdateQueueNode node) {
            int failures = 0;
            UpdateQueueNode curr;
            UpdateQueueNode currTail = curr = this.getTailOpaque();
            while (true) {
                final UpdateQueueNode next = curr.getNextVolatile();
                for (int i = 0; i < failures; ++i) {
                    ConcurrentUtil.backoff();
                }
                if (next == null) {
                    node.order = curr.order + 1L;
                    final UpdateQueueNode compared = curr.compareExchangeNextVolatile(null, node);
                    if (compared == null) {
                        break;
                    }
                    ++failures;
                    curr = compared;
                }
                else if (curr == currTail) {
                    curr = next;
                }
                else if (currTail == (currTail = this.getTailOpaque())) {
                    curr = next;
                }
                else {
                    curr = currTail;
                }
            }
            if (this.getTailOpaque() == currTail) {
                this.setTailOpaque(node);
            }
        }
        
        static {
            HEAD_HANDLE = ConcurrentUtil.getVarHandle(UpdateQueue.class, "head", UpdateQueueNode.class);
            TAIL_HANDLE = ConcurrentUtil.getVarHandle(UpdateQueue.class, "tail", UpdateQueueNode.class);
        }
        
        private static final class UpdateQueueNode extends MultiThreadedQueue<Thread>
        {
            private final int sectionX;
            private final int sectionZ;
            private long order;
            private volatile Section section;
            private volatile UpdateQueueNode next;
            private volatile boolean updating;
            private static final VarHandle SECTION_HANDLE;
            private static final VarHandle NEXT_HANDLE;
            private static final VarHandle UPDATING_HANDLE;
            
            public UpdateQueueNode(final Section section, final UpdateQueueNode next) {
                if (section == null) {
                    final int n = 0;
                    this.sectionZ = n;
                    this.sectionX = n;
                }
                else {
                    this.sectionX = section.sectionX;
                    this.sectionZ = section.sectionZ;
                }
                UpdateQueueNode.SECTION_HANDLE.set(this, section);
                UpdateQueueNode.NEXT_HANDLE.set(this, next);
            }
            
            public boolean intersects(final UpdateQueueNode other) {
                final int dist = Math.max(Math.abs(this.sectionX - other.sectionX), Math.abs(this.sectionZ - other.sectionZ));
                return dist <= 1 + (ThreadedTicketLevelPropagator.getMaxSchedulingRadius() + 63 >> 6);
            }
            
            private final Section getSectionPlain() {
                return UpdateQueueNode.SECTION_HANDLE.get(this);
            }
            
            private final Section getSectionVolatile() {
                return UpdateQueueNode.SECTION_HANDLE.getVolatile(this);
            }
            
            private final void setSectionPlain(final Section update) {
                UpdateQueueNode.SECTION_HANDLE.set(this, update);
            }
            
            private final void setSectionOpaque(final Section update) {
                UpdateQueueNode.SECTION_HANDLE.setOpaque(this, update);
            }
            
            private final void setSectionVolatile(final Section update) {
                UpdateQueueNode.SECTION_HANDLE.setVolatile(this, update);
            }
            
            private final Section getAndSetSectionVolatile(final Section update) {
                return UpdateQueueNode.SECTION_HANDLE.getAndSet(this, update);
            }
            
            private final Section compareExchangeSectionVolatile(final Section expect, final Section update) {
                return UpdateQueueNode.SECTION_HANDLE.compareAndExchange(this, expect, update);
            }
            
            private final UpdateQueueNode getNextPlain() {
                return UpdateQueueNode.NEXT_HANDLE.get(this);
            }
            
            private final UpdateQueueNode getNextOpaque() {
                return UpdateQueueNode.NEXT_HANDLE.getOpaque(this);
            }
            
            private final UpdateQueueNode getNextAcquire() {
                return UpdateQueueNode.NEXT_HANDLE.getAcquire(this);
            }
            
            private final UpdateQueueNode getNextVolatile() {
                return UpdateQueueNode.NEXT_HANDLE.getVolatile(this);
            }
            
            private final void setNextPlain(final UpdateQueueNode next) {
                UpdateQueueNode.NEXT_HANDLE.set(this, next);
            }
            
            private final void setNextVolatile(final UpdateQueueNode next) {
                UpdateQueueNode.NEXT_HANDLE.setVolatile(this, next);
            }
            
            private final UpdateQueueNode compareExchangeNextVolatile(final UpdateQueueNode expect, final UpdateQueueNode set) {
                return UpdateQueueNode.NEXT_HANDLE.compareAndExchange(this, expect, set);
            }
            
            private final boolean getUpdatingVolatile() {
                return UpdateQueueNode.UPDATING_HANDLE.getVolatile(this);
            }
            
            private final boolean getAndSetUpdatingVolatile(final boolean value) {
                return UpdateQueueNode.UPDATING_HANDLE.getAndSet(this, value);
            }
            
            static {
                SECTION_HANDLE = ConcurrentUtil.getVarHandle(UpdateQueueNode.class, "section", Section.class);
                NEXT_HANDLE = ConcurrentUtil.getVarHandle(UpdateQueueNode.class, "next", UpdateQueueNode.class);
                UPDATING_HANDLE = ConcurrentUtil.getVarHandle(UpdateQueueNode.class, "updating", Boolean.TYPE);
            }
        }
    }
    
    private static final class Section
    {
        private final short[] levels;
        private final ShortOpenHashSet sources;
        private static final byte NO_QUEUED_UPDATE = -1;
        private final Short2ByteLinkedOpenHashMap queuedSources;
        private int oneRadNeighboursWithSources;
        public final int sectionX;
        public final int sectionZ;
        
        public Section(final int sectionX, final int sectionZ) {
            this.levels = new short[4096];
            this.sources = new ShortOpenHashSet();
            (this.queuedSources = new Short2ByteLinkedOpenHashMap()).defaultReturnValue((byte)(-1));
            this.oneRadNeighboursWithSources = 0;
            this.sectionX = sectionX;
            this.sectionZ = sectionZ;
        }
        
        public boolean isZero() {
            for (final short val : this.levels) {
                if (val != 0) {
                    return false;
                }
            }
            return true;
        }
        
        @Override
        public String toString() {
            final StringBuilder ret = new StringBuilder();
            for (int x = 0; x < 64; ++x) {
                ret.append("levels x=").append(x).append("\n");
                for (int z = 0; z < 64; ++z) {
                    final short v = this.levels[x | z << 6];
                    ret.append(v & 0xFF).append(".");
                }
                ret.append("\n");
                ret.append("sources x=").append(x).append("\n");
                for (int z = 0; z < 64; ++z) {
                    final short v = this.levels[x | z << 6];
                    ret.append(v >>> 8 & 0xFF).append(".");
                }
                ret.append("\n\n");
            }
            return ret.toString();
        }
    }
    
    private static final class Propagator
    {
        private static final ThreadLocal<Propagator> PROPAGATOR;
        private static final int SECTION_RADIUS = 2;
        private static final int SECTION_CACHE_WIDTH = 5;
        private static final int COORDINATE_BITS = 9;
        private static final int COORDINATE_SIZE = 512;
        private final Section[] sections;
        private int encodeOffsetX;
        private int encodeOffsetZ;
        private int coordinateOffset;
        private int encodeSectionOffsetX;
        private int encodeSectionOffsetZ;
        private int sectionIndexOffset;
        private static final long ALL_DIRECTIONS_BITSET = 1879L;
        private static final long FLAG_WRITE_LEVEL = 4611686018427387904L;
        private static final long FLAG_RECHECK_LEVEL = Long.MIN_VALUE;
        private long[] increaseQueue;
        private int increaseQueueInitialLength;
        private long[] decreaseQueue;
        private int decreaseQueueInitialLength;
        private final Long2ByteLinkedOpenHashMap updatedPositions;
        
        private Propagator() {
            this.sections = new Section[25];
            this.increaseQueue = new long[8192];
            this.decreaseQueue = new long[8192];
            this.updatedPositions = new Long2ByteLinkedOpenHashMap();
        }
        
        private static Propagator acquirePropagator() {
            final Propagator ret = Propagator.PROPAGATOR.get();
            Propagator.PROPAGATOR.set(null);
            return (ret == null) ? new Propagator() : ret;
        }
        
        private static void returnPropagator(final Propagator propagator) {
            if (Propagator.PROPAGATOR.get() == null) {
                Propagator.PROPAGATOR.set(propagator);
            }
        }
        
        public final boolean hasUpdates() {
            return this.decreaseQueueInitialLength != 0 || this.increaseQueueInitialLength != 0;
        }
        
        private final void setupEncodeOffset(final int centerSectionX, final int centerSectionZ) {
            final int maxCoordinate = 127;
            this.encodeOffsetX = 127 - (centerSectionX << 6);
            this.encodeOffsetZ = 127 - (centerSectionZ << 6);
            this.coordinateOffset = this.encodeOffsetX + (this.encodeOffsetZ << 9);
            this.encodeSectionOffsetX = 2 - centerSectionX;
            this.encodeSectionOffsetZ = 2 - centerSectionZ;
            this.sectionIndexOffset = this.encodeSectionOffsetX + this.encodeSectionOffsetZ * 5;
        }
        
        private final void setupCaches(final ThreadedTicketLevelPropagator propagator, final int centerSectionX, final int centerSectionZ, final int rad) {
            for (int dz = -rad; dz <= rad; ++dz) {
                for (int dx = -rad; dx <= rad; ++dx) {
                    final int sectionX = centerSectionX + dx;
                    final int sectionZ = centerSectionZ + dz;
                    final long coordinate = CoordinateUtils.getChunkKey(sectionX, sectionZ);
                    final Section section = propagator.sections.get(coordinate);
                    if (section == null) {
                        throw new IllegalStateException("Section at " + coordinate + " should not be null");
                    }
                    this.setSectionInCache(sectionX, sectionZ, section);
                }
            }
        }
        
        private final void setSectionInCache(final int sectionX, final int sectionZ, final Section section) {
            this.sections[sectionX + 5 * sectionZ + this.sectionIndexOffset] = section;
        }
        
        private final Section getSection(final int sectionX, final int sectionZ) {
            return this.sections[sectionX + 5 * sectionZ + this.sectionIndexOffset];
        }
        
        private final int getLevel(final int posX, final int posZ) {
            final Section section = this.sections[(posX >> 6) + 5 * (posZ >> 6) + this.sectionIndexOffset];
            if (section != null) {
                return section.levels[(posX & 0x3F) | (posZ & 0x3F) << 6] & 0xFF;
            }
            return 0;
        }
        
        private final void setLevel(final int posX, final int posZ, final int to) {
            final Section section = this.sections[(posX >> 6) + 5 * (posZ >> 6) + this.sectionIndexOffset];
            if (section != null) {
                final int index = (posX & 0x3F) | (posZ & 0x3F) << 6;
                final short level = section.levels[index];
                section.levels[index] = (short)((level & 0xFFFFFF00) | (to & 0xFF));
                this.updatedPositions.put(CoordinateUtils.getChunkKey(posX, posZ), (byte)to);
            }
        }
        
        private final void destroyCaches() {
            Arrays.fill(this.sections, null);
        }
        
        private final long[] resizeIncreaseQueue() {
            return this.increaseQueue = Arrays.copyOf(this.increaseQueue, Math.max(4, this.increaseQueue.length + (this.increaseQueue.length >>> 1)));
        }
        
        private final long[] resizeDecreaseQueue() {
            return this.decreaseQueue = Arrays.copyOf(this.decreaseQueue, Math.max(4, this.decreaseQueue.length + (this.decreaseQueue.length >>> 1)));
        }
        
        private final void appendToIncreaseQueue(final long value) {
            final int idx = this.increaseQueueInitialLength++;
            long[] queue = this.increaseQueue;
            if (idx >= queue.length) {
                queue = this.resizeIncreaseQueue();
                queue[idx] = value;
                return;
            }
            queue[idx] = value;
        }
        
        private final void appendToDecreaseQueue(final long value) {
            final int idx = this.decreaseQueueInitialLength++;
            long[] queue = this.decreaseQueue;
            if (idx >= queue.length) {
                queue = this.resizeDecreaseQueue();
                queue[idx] = value;
                return;
            }
            queue[idx] = value;
        }
        
        private final void performIncrease() {
            long[] queue = this.increaseQueue;
            int queueReadIndex = 0;
            int queueLength = this.increaseQueueInitialLength;
            this.increaseQueueInitialLength = 0;
            final int decodeOffsetX = -this.encodeOffsetX;
            final int decodeOffsetZ = -this.encodeOffsetZ;
            final int encodeOffset = this.coordinateOffset;
            final int sectionOffset = this.sectionIndexOffset;
            final Long2ByteLinkedOpenHashMap updatedPositions = this.updatedPositions;
            while (queueReadIndex < queueLength) {
                final long queueValue = queue[queueReadIndex++];
                final int posX = ((int)queueValue & 0x1FF) + decodeOffsetX;
                final int posZ = ((int)queueValue >>> 9 & 0x1FF) + decodeOffsetZ;
                final int propagatedLevel = (int)queueValue >>> 18 & 0x3F;
                int propagateDirectionBitset = (int)(queueValue >>> 24) & 0xFFFF;
                if ((queueValue & Long.MIN_VALUE) != 0x0L) {
                    if (this.getLevel(posX, posZ) != propagatedLevel) {
                        continue;
                    }
                }
                else if ((queueValue & 0x4000000000000000L) != 0x0L) {
                    this.setLevel(posX, posZ, propagatedLevel);
                }
                long currentPropagation = -235802113L;
                final int toPropagate = propagatedLevel - 1;
                for (int l = 0, len = Integer.bitCount(propagateDirectionBitset); l < len; ++l) {
                    final int set = Integer.numberOfTrailingZeros(propagateDirectionBitset);
                    final int tailingBit = -propagateDirectionBitset & propagateDirectionBitset;
                    propagateDirectionBitset ^= tailingBit;
                    final int pDecodeX = set & 0x3;
                    final int pDecodeZ = set >>> 2 & 0x3;
                    final int offX = posX - 1 + pDecodeX;
                    final int offZ = posZ - 1 + pDecodeZ;
                    final int sectionIndex = (offX >> 6) + (offZ >> 6) * 5 + sectionOffset;
                    final int localIndex = (offX & 0x3F) | (offZ & 0x3F) << 6;
                    final int start = pDecodeX | pDecodeZ << 3;
                    final long bitsetLine1 = currentPropagation & 7L << start;
                    final long bitsetLine2 = currentPropagation & 7L << start + 8;
                    final long bitsetLine3 = currentPropagation & 7L << start + 16;
                    currentPropagation ^= (bitsetLine1 | bitsetLine2 | bitsetLine3);
                    final Section section = this.sections[sectionIndex];
                    final short currentStoredLevel = section.levels[localIndex];
                    final int currentLevel = currentStoredLevel & 0xFF;
                    if (currentLevel < toPropagate) {
                        section.levels[localIndex] = (short)((currentStoredLevel & 0xFFFFFF00) | (toPropagate & 0xFF));
                        updatedPositions.putAndMoveToLast(CoordinateUtils.getChunkKey(offX, offZ), (byte)toPropagate);
                        if (toPropagate > 1) {
                            final long childPropagation = bitsetLine1 >>> start << 24 | bitsetLine2 >>> start + 8 << 28 | bitsetLine3 >>> start + 16 << 32;
                            if (queueLength >= queue.length) {
                                queue = this.resizeIncreaseQueue();
                            }
                            queue[queueLength++] = (((long)(offX + (offZ << 9) + encodeOffset) & 0x3FFFFL) | ((long)toPropagate & 0x3FL) << 18 | childPropagation);
                        }
                    }
                }
            }
        }
        
        private final void performDecrease() {
            long[] queue = this.decreaseQueue;
            long[] increaseQueue = this.increaseQueue;
            int queueReadIndex = 0;
            int queueLength = this.decreaseQueueInitialLength;
            this.decreaseQueueInitialLength = 0;
            int increaseQueueLength = this.increaseQueueInitialLength;
            final int decodeOffsetX = -this.encodeOffsetX;
            final int decodeOffsetZ = -this.encodeOffsetZ;
            final int encodeOffset = this.coordinateOffset;
            final int sectionOffset = this.sectionIndexOffset;
            final Long2ByteLinkedOpenHashMap updatedPositions = this.updatedPositions;
            while (queueReadIndex < queueLength) {
                final long queueValue = queue[queueReadIndex++];
                final int posX = ((int)queueValue & 0x1FF) + decodeOffsetX;
                final int posZ = ((int)queueValue >>> 9 & 0x1FF) + decodeOffsetZ;
                final int propagatedLevel = (int)queueValue >>> 18 & 0x3F;
                int propagateDirectionBitset = (int)(queueValue >>> 24) & 0xFFFF;
                final long currentPropagation = -235802113L;
                final int toPropagate = propagatedLevel - 1;
                for (int l = 0, len = Integer.bitCount(propagateDirectionBitset); l < len; ++l) {
                    final int set = Integer.numberOfTrailingZeros(propagateDirectionBitset);
                    final int tailingBit = -propagateDirectionBitset & propagateDirectionBitset;
                    propagateDirectionBitset ^= tailingBit;
                    final int pDecodeX = set & 0x3;
                    final int pDecodeZ = set >>> 2 & 0x3;
                    final int offX = posX - 1 + pDecodeX;
                    final int offZ = posZ - 1 + pDecodeZ;
                    final int sectionIndex = (offX >> 6) + (offZ >> 6) * 5 + sectionOffset;
                    final int localIndex = (offX & 0x3F) | (offZ & 0x3F) << 6;
                    final int start = pDecodeX | pDecodeZ << 3;
                    final long bitsetLine1 = currentPropagation & 7L << start;
                    final long bitsetLine2 = currentPropagation & 7L << start + 8;
                    final long bitsetLine3 = currentPropagation & 7L << start + 16;
                    final Section section = this.sections[sectionIndex];
                    final short currentStoredLevel = section.levels[localIndex];
                    final int currentLevel = currentStoredLevel & 0xFF;
                    final int sourceLevel = currentStoredLevel >>> 8 & 0xFF;
                    if (currentLevel != 0) {
                        if (currentLevel > toPropagate) {
                            if (increaseQueueLength >= increaseQueue.length) {
                                increaseQueue = this.resizeIncreaseQueue();
                            }
                            increaseQueue[increaseQueueLength++] = (((long)(offX + (offZ << 9) + encodeOffset) & 0x3FFFFL) | ((long)currentLevel & 0x3FL) << 18 | 0x8000000757000000L);
                        }
                        else {
                            section.levels[localIndex] = (short)(currentStoredLevel & 0xFFFFFF00);
                            updatedPositions.putAndMoveToLast(CoordinateUtils.getChunkKey(offX, offZ), (byte)0);
                            if (sourceLevel != 0) {
                                if (increaseQueueLength >= increaseQueue.length) {
                                    increaseQueue = this.resizeIncreaseQueue();
                                }
                                increaseQueue[increaseQueueLength++] = (((long)(offX + (offZ << 9) + encodeOffset) & 0x3FFFFL) | ((long)sourceLevel & 0x3FL) << 18 | 0x4000000757000000L);
                            }
                            final long childPropagation = bitsetLine1 >>> start << 24 | bitsetLine2 >>> start + 8 << 28 | bitsetLine3 >>> start + 16 << 32;
                            if (queueLength >= queue.length) {
                                queue = this.resizeDecreaseQueue();
                            }
                            queue[queueLength++] = (((long)(offX + (offZ << 9) + encodeOffset) & 0x3FFFFL) | ((long)toPropagate & 0x3FL) << 18 | 0x757000000L);
                        }
                    }
                }
            }
            this.increaseQueueInitialLength = increaseQueueLength;
            this.performIncrease();
        }
        
        static {
            PROPAGATOR = new ThreadLocal<Propagator>();
        }
    }
}
