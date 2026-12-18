// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.numa;

import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import ca.spottedleaf.concurrentutil.util.FlatBitsetUtil;

public interface OSNuma
{
    default OSNuma getNativeInstance() {
        final LinuxNuma linux = LinuxNuma.INSTANCE;
        if (linux != null && linux.isAvailable()) {
            return linux;
        }
        return (OSNuma)OSNuma.NoOp.INSTANCE;
    }
    
    boolean isAvailable();
    
    int getNumaDistance(final int n1, final int n2);
    
    int getTotalNumaNodes();
    
    int[][] getNodeDistances();
    
    int getNumaNode(final int coreId);
    
    int getTotalCores();
    
    int[] getCores(final int numaId);
    
    int getCurrentNumaNode();
    
    int getCurrentCore();
    
    long[] getCurrentThreadAffinity();
    
    void setCurrentThreadAffinity(final long[] to);
    
    default void setCurrentNumaAffinity(final long[] to) {
        this.setCurrentNumaAffinity(FlatBitsetUtil.bitsetToInts(to));
    }
    
    default void setCurrentNumaAffinity(final int[] numaNodes) {
        final IntArrayList cores = new IntArrayList();
        for (final int node : numaNodes) {
            cores.addAll(IntArrayList.wrap(this.getCores(node)));
        }
        this.setCurrentThreadAffinity(FlatBitsetUtil.intsToBitset(cores.toIntArray()));
    }
    
    public abstract static class PreCalculatedNuma implements OSNuma
    {
        private final int[] coreToNuma;
        private final int[][] costArray;
        private final int[][] numaToCore;
        
        public PreCalculatedNuma(final int[] coreToNuma, final int[][] costArray) {
            this.coreToNuma = coreToNuma;
            this.costArray = costArray;
            final IntArrayList[] numaToCore = new IntArrayList[this.costArray.length];
            for (int i = 0; i < numaToCore.length; ++i) {
                numaToCore[i] = new IntArrayList();
            }
            for (int core = 0; core < coreToNuma.length; ++core) {
                numaToCore[coreToNuma[core]].add(core);
            }
            this.numaToCore = new int[this.costArray.length][];
            for (int i = 0; i < this.numaToCore.length; ++i) {
                this.numaToCore[i] = numaToCore[i].toIntArray();
            }
        }
        
        @Override
        public int getNumaDistance(final int n1, final int n2) {
            if (n1 < 0 || n1 >= this.costArray.length) {
                return 0;
            }
            final int[] distances = this.costArray[n1];
            if (n2 < 0 || n2 >= distances.length) {
                return 0;
            }
            return distances[n2];
        }
        
        @Override
        public int getTotalNumaNodes() {
            return this.costArray.length;
        }
        
        @Override
        public int[][] getNodeDistances() {
            final int[][] ret = new int[this.costArray.length][];
            for (int i = 0; i < ret.length; ++i) {
                ret[i] = this.costArray[i].clone();
            }
            return ret;
        }
        
        @Override
        public int getNumaNode(final int coreId) {
            if (coreId < 0 || coreId >= this.coreToNuma.length) {
                return -1;
            }
            return this.coreToNuma[coreId];
        }
        
        @Override
        public int getTotalCores() {
            return this.coreToNuma.length;
        }
        
        @Override
        public int[] getCores(final int numaId) {
            if (numaId < 0 || numaId >= this.numaToCore.length) {
                return null;
            }
            return this.numaToCore[numaId].clone();
        }
        
        @Override
        public int getCurrentNumaNode() {
            return this.coreToNuma[this.getCurrentCore()];
        }
    }
}
