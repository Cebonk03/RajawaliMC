/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.MCVersions;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Locale;
import org.slf4j.Logger;

public final class MCVersionRegistry {
    private static final Logger LOGGER;
    private static final Int2ObjectLinkedOpenHashMap<String> VERSION_NAMES;
    private static final IntArrayList VERSION_LIST;
    private static final LongArrayList DATA_VERSION_LIST;
    private static final IntArrayList DATACONVERTER_VERSIONS_LIST;
    private static final IntLinkedOpenHashSet DATACONVERTER_VERSIONS_MAJOR;
    private static final LongLinkedOpenHashSet DATACONVERTER_VERSIONS;
    private static final Int2ObjectLinkedOpenHashMap<IntArrayList> SUBVERSIONS;
    private static final LongArrayList BREAKPOINTS;
    private static transient /* synthetic */ String rVTxKyjjKi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static void registerSubVersion(int n2, int n3) {
        if (DATA_VERSION_LIST != null) {
            throw new IllegalStateException("Added too late!");
        }
        SUBVERSIONS.computeIfAbsent(n2, n -> new IntArrayList()).add(n3);
    }

    private static void registerBreakpointBefore(int n) {
        MCVersionRegistry.registerBreakpointBefore(n, 0);
    }

    private static void registerBreakpointBefore(int n, int n2) {
        BREAKPOINTS.add(DataConverter.encodeVersions(n, n2) - 1L);
    }

    private static void registerBreakpoint(int n) {
        MCVersionRegistry.registerBreakpoint(n, 0);
    }

    private static void registerBreakpoint(int n, int n2) {
        BREAKPOINTS.add(DataConverter.encodeVersions(n, n2));
    }

    private static void registerBreakpointAfter(int n) {
        MCVersionRegistry.registerBreakpointAfter(n, 0);
    }

    private static void registerBreakpointAfter(int n, int n2) {
        BREAKPOINTS.add(DataConverter.encodeVersions(n, n2) + 1L);
    }

    public static boolean hasDataConverters(int n) {
        return DATACONVERTER_VERSIONS_MAJOR.contains(n);
    }

    public String getVersionName(int n) {
        return VERSION_NAMES.get(n);
    }

    public boolean isRegisteredVersion(int n) {
        return VERSION_NAMES.containsKey(n);
    }

    public static IntArrayList getVersionList() {
        return VERSION_LIST;
    }

    public static LongArrayList getDataVersionList() {
        return DATA_VERSION_LIST;
    }

    public static int getMaxVersion() {
        return VERSION_LIST.getInt(VERSION_LIST.size() - 1);
    }

    public static LongArrayList getBreakpoints() {
        return BREAKPOINTS;
    }

    public static void checkVersion(long l) {
        if (!DATACONVERTER_VERSIONS.contains(l)) {
            throw new IllegalStateException("Version " + DataConverter.encodedToString(l) + " is not registered to have dataconverters, yet has a dataconverter");
        }
    }

    private MCVersionRegistry() {
    }

    /*
     * WARNING - void declaration
     */
    static {
        int n;
        LOGGER = LogUtils.getLogger();
        VERSION_NAMES = new Int2ObjectLinkedOpenHashMap();
        DATACONVERTER_VERSIONS_MAJOR = new IntLinkedOpenHashSet();
        DATACONVERTER_VERSIONS = new LongLinkedOpenHashSet();
        SUBVERSIONS = new Int2ObjectLinkedOpenHashMap();
        BREAKPOINTS = new LongArrayList();
        Object[] objectArray = new int[]{99, 100, 101, 102, 105, 106, 107, 108, 109, 110, 111, 113, 135, 143, 147, 165, 501, 502, 505, 700, 701, 702, 703, 704, 705, 804, 806, 808, 808, 813, 816, 820, 1022, 1125, 1344, 1446, 1450, 1451, 1451, 1451, 1451, 1451, 1451, 1451, 1451, 1451, 1456, 1458, 1460, 1466, 1470, 1474, 1475, 1480, 1481, 1483, 1484, 1486, 1487, 1488, 1490, 1492, 1494, 1496, 1500, 1501, 1502, 1506, 1510, 1514, 1515, 1624, 1800, 1801, 1802, 1803, 1904, 1905, 1906, 1909, 1911, 1914, 1917, 1918, 1920, 1925, 1928, 1929, 1931, 1936, 1946, 1948, 1953, 1955, 1961, 1963, 2100, 2202, 2209, 2211, 2218, 2501, 2502, 2503, 2505, 2508, 2509, 2511, 2514, 2516, 2518, 2519, 2522, 2523, 2527, 2528, 2529, 2531, 2533, 2556, 2535, 2537, 2538, 2550, 2551, 2552, 2553, 2558, 2568, 2671, 2679, 2680, 2684, 2686, 2688, 2690, 2691, 2693, 2696, 2700, 2701, 2702, 2704, 2707, 2710, 2717, 2825, 2831, 2832, 2833, 2838, 2841, 2842, 2843, 2846, 2852, 2967, 2970, 3077, 3078, 3081, 3082, 3083, 3084, 3086, 3087, 3088, 3090, 3093, 3094, 3097, 3108, 3201, 3203, 3204, 3209, 3214, 3319, 3322, 3438, 3439, 3440, 3441, 3447, 3448, 3450, 3451, 3459, 3564, 3565, 3566, 3568, 3683, 3685, 3692, 3800, 3803, 3807, 3808, 3809, 3812, 3813, 3814, 3818, 3820, 3825, 3828, 3833, 3939, 3943, 3945, 4054, 4055, 4057, 4059, 4061, 4064, 4067, 4068, 4081, 4173, 4175, 4176, 4180, 4181, 4185, 4187, 4290, 4291, 4292, 4293, 4294, 4295, 4296, 4297, 4299, 4300, 4301, 4302, 4303, 4305, 4306, 4307, 4309, 4311, 4312, 4314, 4420, 4424, 4439, 4535, 4537, 4541, 4544, 4548, 4649, 4651, 4657, 4658, 4661};
        Arrays.sort(objectArray);
        DATACONVERTER_VERSIONS_LIST = new IntArrayList((int[])objectArray);
        DATACONVERTER_VERSIONS_MAJOR.addAll(DATACONVERTER_VERSIONS_LIST);
        MCVersionRegistry.registerSubVersion(808, 1);
        MCVersionRegistry.registerSubVersion(1451, 1);
        MCVersionRegistry.registerSubVersion(1451, 2);
        MCVersionRegistry.registerSubVersion(1451, 3);
        MCVersionRegistry.registerSubVersion(1451, 4);
        MCVersionRegistry.registerSubVersion(1451, 5);
        MCVersionRegistry.registerSubVersion(1451, 6);
        MCVersionRegistry.registerSubVersion(1451, 7);
        MCVersionRegistry.registerSubVersion(3807, 1);
        MCVersionRegistry.registerSubVersion(3808, 1);
        MCVersionRegistry.registerSubVersion(3808, 2);
        MCVersionRegistry.registerSubVersion(3818, 1);
        MCVersionRegistry.registerSubVersion(3818, 2);
        MCVersionRegistry.registerSubVersion(3818, 4);
        MCVersionRegistry.registerSubVersion(3818, 5);
        MCVersionRegistry.registerSubVersion(3818, 6);
        MCVersionRegistry.registerSubVersion(4290, 1);
        MCVersionRegistry.registerBreakpoint(1451);
        MCVersionRegistry.registerBreakpointAfter(1451, Integer.MAX_VALUE);
        MCVersionRegistry.registerBreakpointAfter(2730, Integer.MAX_VALUE);
        MCVersionRegistry.registerBreakpointAfter(2975, Integer.MAX_VALUE);
        MCVersionRegistry.registerBreakpointAfter(3337, Integer.MAX_VALUE);
        MCVersionRegistry.registerBreakpoint(3818, 5);
        MCVersionRegistry.registerBreakpointAfter(3818, Integer.MAX_VALUE);
        MCVersionRegistry.registerBreakpointAfter(3839, Integer.MAX_VALUE);
        MCVersionRegistry.registerBreakpointAfter(4290);
        objectArray = MCVersions.class.getDeclaredFields();
        for (int object2 : objectArray) {
            int n2;
            int n3 = object2.getModifiers();
            if (object2.getType() != Integer.TYPE || object2.isSynthetic() || !Modifier.isPublic(n3) || !Modifier.isStatic(n3) || !Modifier.isFinal(n3)) continue;
            String string = object2.getName();
            try {
                n2 = object2.getInt(null);
            }
            catch (Exception exception) {
                throw new RuntimeException(exception);
            }
            if (VERSION_NAMES.containsKey(n2) && n2 != 111 && n2 != 4321) {
                LOGGER.warn("Error registering version \"" + string + "\", version number '" + n2 + "' is already associated with \"" + VERSION_NAMES.get(n2) + "\"");
            }
            VERSION_NAMES.put(n2, string.substring(1).replace("_PRE", "-PRE").replace("_RC", "-RC").replace('_', '.').toLowerCase(Locale.ROOT));
        }
        Object object3 = DATACONVERTER_VERSIONS_MAJOR.iterator();
        while (object3.hasNext()) {
            void var4_9;
            n = (Integer)object3.next();
            if (VERSION_NAMES.containsKey(n)) continue;
            int n4 = Integer.MAX_VALUE;
            Object var4_8 = null;
            IntBidirectionalIterator intBidirectionalIterator = VERSION_NAMES.keySet().iterator();
            while (intBidirectionalIterator.hasNext()) {
                int n5 = (Integer)intBidirectionalIterator.next();
                if (n5 <= n || n5 >= n4) continue;
                n4 = n5;
                String string = VERSION_NAMES.get(n5);
            }
            if (var4_9 == null) {
                VERSION_NAMES.put(n, "unregistered_v" + n);
                continue;
            }
            VERSION_NAMES.put(n, (String)var4_9 + "-dev" + (n4 - n));
        }
        VERSION_NAMES.put(99, "pre_converter");
        VERSION_LIST = new IntArrayList(new IntRBTreeSet(VERSION_NAMES.keySet()));
        DATA_VERSION_LIST = new LongArrayList();
        object3 = VERSION_LIST.iterator();
        while (object3.hasNext()) {
            n = (Integer)object3.next();
            DATA_VERSION_LIST.add(DataConverter.encodeVersions(n, 0));
            IntArrayList intArrayList = SUBVERSIONS.get(n);
            if (intArrayList == null) continue;
            IntListIterator intListIterator = intArrayList.iterator();
            while (intListIterator.hasNext()) {
                int n6 = (Integer)intListIterator.next();
                DATA_VERSION_LIST.add(DataConverter.encodeVersions(n, n6));
            }
        }
        DATA_VERSION_LIST.sort((LongComparator)null);
        object3 = DATACONVERTER_VERSIONS_MAJOR.iterator();
        while (object3.hasNext()) {
            n = (Integer)object3.next();
            DATACONVERTER_VERSIONS.add(DataConverter.encodeVersions(n, 0));
            IntArrayList intArrayList = SUBVERSIONS.get(n);
            if (intArrayList == null) continue;
            IntListIterator intListIterator = intArrayList.iterator();
            while (intListIterator.hasNext()) {
                int n7 = (Integer)intListIterator.next();
                DATACONVERTER_VERSIONS.add(DataConverter.encodeVersions(n, n7));
            }
        }
    }
}

