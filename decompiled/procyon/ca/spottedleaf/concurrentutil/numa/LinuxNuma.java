// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.numa;

import com.sun.jna.Platform;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import java.util.Arrays;
import java.util.function.Supplier;
import com.sun.jna.ptr.IntByReference;

public final class LinuxNuma extends OSNuma.PreCalculatedNuma
{
    private static final ThreadLocal<IntByReference> CURRENT_CORE_POINTER;
    private static final boolean LIBRARIES_AVAILABLE;
    public static final LinuxNuma INSTANCE;
    
    private LinuxNuma(final int[] coreToNuma, final int[][] costArray) {
        super(coreToNuma, costArray);
    }
    
    @Override
    public boolean isAvailable() {
        return true;
    }
    
    private static int getCurrentCore0() {
        final IntByReference cpu = LinuxNuma.CURRENT_CORE_POINTER.get();
        final int res = LibC.getcpu(cpu, null);
        if (res == 0) {
            return cpu.getValue();
        }
        throw new IllegalStateException("getcpu failed: " + res);
    }
    
    @Override
    public int getCurrentCore() {
        return getCurrentCore0();
    }
    
    private static long[] getCurrentThreadAffinity0() {
        final int cpus = LibNuma.numa_num_possible_cpus();
        if (cpus < 0) {
            throw new IllegalStateException();
        }
        final LinuxNuma.CpuSet cpuSet = new LinuxNuma.CpuSet(cpus);
        final int res = LibC.sched_getaffinity(0, (int)cpuSet.sizeof(), cpuSet.getPointer());
        if (res != 0) {
            throw new IllegalStateException();
        }
        return cpuSet.toLongs();
    }
    
    @Override
    public long[] getCurrentThreadAffinity() {
        return getCurrentThreadAffinity0();
    }
    
    private static void setCurrentThreadAffinity0(final long[] to) {
        final LinuxNuma.CpuSet cpuSet = new LinuxNuma.CpuSet(to);
        LibC.sched_setaffinity(0, (int)cpuSet.sizeof(), cpuSet.getPointer());
    }
    
    @Override
    public void setCurrentThreadAffinity(final long[] to) {
        setCurrentThreadAffinity0(to);
    }
    
    static {
        CURRENT_CORE_POINTER = ThreadLocal.withInitial((Supplier<? extends IntByReference>)IntByReference::new);
        boolean librariesOk = false;
        try {
            LibNuma.init();
            LibC.init();
            librariesOk = true;
        }
        catch (final Throwable t) {}
        if (!librariesOk) {
            LIBRARIES_AVAILABLE = false;
        }
        else {
            LIBRARIES_AVAILABLE = (LibNuma.numa_available() >= 0);
        }
        if (!LinuxNuma.LIBRARIES_AVAILABLE) {
            INSTANCE = null;
        }
        else {
            final int totalNumaNodes = LibNuma.numa_max_node() + 1;
            final Pointer cpuMask = LibNuma.numa_allocate_cpumask();
            try {
                if (cpuMask == null) {
                    INSTANCE = null;
                }
                else {
                    final int totalCpus = LibNuma.numa_num_possible_cpus();
                    int[] coreToNuma = new int[0];
                    for (int node = 0; node < totalNumaNodes; ++node) {
                        LibNuma.numa_bitmask_clearall(cpuMask);
                        final int res = LibNuma.numa_node_to_cpus(node, cpuMask);
                        if (res != 0) {
                            coreToNuma = null;
                            break;
                        }
                        for (int cpu = 0; cpu < totalCpus; ++cpu) {
                            final int bit = LibNuma.numa_bitmask_isbitset(cpuMask, cpu);
                            if (bit != 0) {
                                if (coreToNuma.length <= cpu) {
                                    coreToNuma = Arrays.copyOf(coreToNuma, cpu + 1);
                                    coreToNuma[cpu] = node;
                                }
                            }
                        }
                    }
                    final int[][] costArray = new int[totalNumaNodes][totalNumaNodes];
                    for (int i = 0; i < totalNumaNodes; ++i) {
                        for (int j = 0; j < totalNumaNodes; ++j) {
                            final int dist = LibNuma.numa_distance(i, j);
                            costArray[i][j] = ((dist <= 0) ? 255 : dist);
                        }
                    }
                    INSTANCE = ((coreToNuma == null) ? null : new LinuxNuma(coreToNuma, costArray));
                }
            }
            finally {
                if (cpuMask != null) {
                    LibNuma.numa_bitmask_free(cpuMask);
                }
            }
        }
    }
    
    private static final class LibNuma
    {
        public static void init() {
        }
        
        public static native int numa_available();
        
        public static native int numa_max_node();
        
        public static native int numa_distance(final int node1, final int node2);
        
        public static native Pointer numa_allocate_cpumask();
        
        public static native Pointer numa_bitmask_clearall(final Pointer bitmask);
        
        public static native int numa_bitmask_isbitset(final Pointer bitmask, final int bit);
        
        public static native int numa_node_to_cpus(final int node, final Pointer bitmask);
        
        public static native void numa_bitmask_free(final Pointer bitmask);
        
        public static native int numa_num_possible_cpus();
        
        static {
            Native.register("numa");
        }
    }
    
    private static final class LibC
    {
        public static void init() {
        }
        
        public static native int getcpu(final IntByReference cpu, final IntByReference node);
        
        public static native int sched_setaffinity(final int pid, final int cpusetsize, final Pointer cpuset);
        
        public static native int sched_getaffinity(final int pid, final int cpusetsize, final Pointer cpuset);
        
        static {
            Native.register(Platform.C_LIBRARY_NAME);
        }
    }
}
