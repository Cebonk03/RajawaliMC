/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.queue;

import ca.spottedleaf.moonrise.patches.chunk_system.queue.ChunkUnloadQueue;
import java.util.Comparator;

final class ChunkUnloadQueue$$Lambda
implements Comparator {
    private static transient /* synthetic */ String mRgYCMRwEx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChunkUnloadQueue$$Lambda() {
    }

    public int compare(Object object, Object object2) {
        return ChunkUnloadQueue.lambda$retrieveForAllRegions$0((ChunkUnloadQueue.SectionToUnload)object, (ChunkUnloadQueue.SectionToUnload)object2);
    }
}

