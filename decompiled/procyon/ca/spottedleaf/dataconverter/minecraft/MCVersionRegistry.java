// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft;

import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.lang.reflect.Field;
import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import java.util.Locale;
import java.lang.reflect.Modifier;
import it.unimi.dsi.fastutil.ints.IntCollection;
import java.util.Arrays;
import com.mojang.logging.LogUtils;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import org.slf4j.Logger;

public final class MCVersionRegistry
{
    private static final Logger LOGGER;
    private static final Int2ObjectLinkedOpenHashMap<String> VERSION_NAMES;
    private static final IntArrayList VERSION_LIST;
    private static final LongArrayList DATA_VERSION_LIST;
    private static final IntArrayList DATACONVERTER_VERSIONS_LIST;
    private static final IntLinkedOpenHashSet DATACONVERTER_VERSIONS_MAJOR;
    private static final LongLinkedOpenHashSet DATACONVERTER_VERSIONS;
    private static final Int2ObjectLinkedOpenHashMap<IntArrayList> SUBVERSIONS;
    private static final LongArrayList BREAKPOINTS;
    
    private static void registerSubVersion(final int key, final int k) {
        if (MCVersionRegistry.DATA_VERSION_LIST != null) {
            throw new IllegalStateException("Added too late!");
        }
        MCVersionRegistry.SUBVERSIONS.computeIfAbsent(key, p0 -> new IntArrayList()).add(k);
    }
    
    private static void registerBreakpointBefore(final int n) {
        registerBreakpointBefore(n, 0);
    }
    
    private static void registerBreakpointBefore(final int version, final int step) {
        MCVersionRegistry.BREAKPOINTS.add(DataConverter.encodeVersions(version, step) - 1L);
    }
    
    private static void registerBreakpoint(final int n) {
        registerBreakpoint(n, 0);
    }
    
    private static void registerBreakpoint(final int version, final int step) {
        MCVersionRegistry.BREAKPOINTS.add(DataConverter.encodeVersions(version, step));
    }
    
    private static void registerBreakpointAfter(final int n) {
        registerBreakpointAfter(n, 0);
    }
    
    private static void registerBreakpointAfter(final int version, final int step) {
        MCVersionRegistry.BREAKPOINTS.add(DataConverter.encodeVersions(version, step) + 1L);
    }
    
    public static boolean hasDataConverters(final int k) {
        return MCVersionRegistry.DATACONVERTER_VERSIONS_MAJOR.contains(k);
    }
    
    public String getVersionName(final int k) {
        return MCVersionRegistry.VERSION_NAMES.get(k);
    }
    
    public boolean isRegisteredVersion(final int k) {
        return MCVersionRegistry.VERSION_NAMES.containsKey(k);
    }
    
    public static IntArrayList getVersionList() {
        return MCVersionRegistry.VERSION_LIST;
    }
    
    public static LongArrayList getDataVersionList() {
        return MCVersionRegistry.DATA_VERSION_LIST;
    }
    
    public static int getMaxVersion() {
        return MCVersionRegistry.VERSION_LIST.getInt(MCVersionRegistry.VERSION_LIST.size() - 1);
    }
    
    public static LongArrayList getBreakpoints() {
        return MCVersionRegistry.BREAKPOINTS;
    }
    
    public static void checkVersion(final long n) {
        if (!MCVersionRegistry.DATACONVERTER_VERSIONS.contains(n)) {
            throw new IllegalStateException("Version " + DataConverter.encodedToString(n) + " is not registered to have dataconverters, yet has a dataconverter");
        }
    }
    
    private MCVersionRegistry() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        VERSION_NAMES = new Int2ObjectLinkedOpenHashMap<String>();
        DATACONVERTER_VERSIONS_MAJOR = new IntLinkedOpenHashSet();
        DATACONVERTER_VERSIONS = new LongLinkedOpenHashSet();
        SUBVERSIONS = new Int2ObjectLinkedOpenHashMap<IntArrayList>();
        BREAKPOINTS = new LongArrayList();
        final int[] array = { 99, 100, 101, 102, 105, 106, 107, 108, 109, 110, 111, 113, 135, 143, 147, 165, 501, 502, 505, 700, 701, 702, 703, 704, 705, 804, 806, 808, 808, 813, 816, 820, 1022, 1125, 1344, 1446, 1450, 1451, 1451, 1451, 1451, 1451, 1451, 1451, 1451, 1451, 1456, 1458, 1460, 1466, 1470, 1474, 1475, 1480, 1481, 1483, 1484, 1486, 1487, 1488, 1490, 1492, 1494, 1496, 1500, 1501, 1502, 1506, 1510, 1514, 1515, 1624, 1800, 1801, 1802, 1803, 1904, 1905, 1906, 1909, 1911, 1914, 1917, 1918, 1920, 1925, 1928, 1929, 1931, 1936, 1946, 1948, 1953, 1955, 1961, 1963, 2100, 2202, 2209, 2211, 2218, 2501, 2502, 2503, 2505, 2508, 2509, 2511, 2514, 2516, 2518, 2519, 2522, 2523, 2527, 2528, 2529, 2531, 2533, 2556, 2535, 2537, 2538, 2550, 2551, 2552, 2553, 2558, 2568, 2671, 2679, 2680, 2684, 2686, 2688, 2690, 2691, 2693, 2696, 2700, 2701, 2702, 2704, 2707, 2710, 2717, 2825, 2831, 2832, 2833, 2838, 2841, 2842, 2843, 2846, 2852, 2967, 2970, 3077, 3078, 3081, 3082, 3083, 3084, 3086, 3087, 3088, 3090, 3093, 3094, 3097, 3108, 3201, 3203, 3204, 3209, 3214, 3319, 3322, 3438, 3439, 3440, 3441, 3447, 3448, 3450, 3451, 3459, 3564, 3565, 3566, 3568, 3683, 3685, 3692, 3800, 3803, 3807, 3808, 3809, 3812, 3813, 3814, 3818, 3820, 3825, 3828, 3833, 3939, 3943, 3945, 4054, 4055, 4057, 4059, 4061, 4064, 4067, 4068, 4081, 4173, 4175, 4176, 4180, 4181, 4185, 4187, 4290, 4291, 4292, 4293, 4294, 4295, 4296, 4297, 4299, 4300, 4301, 4302, 4303, 4305, 4306, 4307, 4309, 4311, 4312, 4314, 4420, 4424, 4439, 4535, 4537, 4541, 4544, 4548, 4649, 4651, 4657, 4658, 4661 };
        Arrays.sort(array);
        MCVersionRegistry.DATACONVERTER_VERSIONS_MAJOR.addAll(DATACONVERTER_VERSIONS_LIST = new IntArrayList(array));
        registerSubVersion(808, 1);
        registerSubVersion(1451, 1);
        registerSubVersion(1451, 2);
        registerSubVersion(1451, 3);
        registerSubVersion(1451, 4);
        registerSubVersion(1451, 5);
        registerSubVersion(1451, 6);
        registerSubVersion(1451, 7);
        registerSubVersion(3807, 1);
        registerSubVersion(3808, 1);
        registerSubVersion(3808, 2);
        registerSubVersion(3818, 1);
        registerSubVersion(3818, 2);
        registerSubVersion(3818, 4);
        registerSubVersion(3818, 5);
        registerSubVersion(3818, 6);
        registerSubVersion(4290, 1);
        registerBreakpoint(1451);
        registerBreakpointAfter(1451, Integer.MAX_VALUE);
        registerBreakpointAfter(2730, Integer.MAX_VALUE);
        registerBreakpointAfter(2975, Integer.MAX_VALUE);
        registerBreakpointAfter(3337, Integer.MAX_VALUE);
        registerBreakpoint(3818, 5);
        registerBreakpointAfter(3818, Integer.MAX_VALUE);
        registerBreakpointAfter(3839, Integer.MAX_VALUE);
        registerBreakpointAfter(4290);
        final Field[] declaredFields = MCVersions.class.getDeclaredFields();
        for (int length = declaredFields.length, i = 0; i < length; ++i) {
            final Field field = declaredFields[i];
            final int modifiers = field.getModifiers();
            if (field.getType() == Integer.TYPE && !field.isSynthetic() && Modifier.isPublic(modifiers) && Modifier.isStatic(modifiers)) {
                if (Modifier.isFinal(modifiers)) {
                    final String name = field.getName();
                    int int1;
                    try {
                        int1 = field.getInt(null);
                    }
                    catch (final Exception cause) {
                        throw new RuntimeException(cause);
                    }
                    if (MCVersionRegistry.VERSION_NAMES.containsKey(int1) && int1 != 111 && int1 != 4321) {
                        MCVersionRegistry.LOGGER.warn("Error registering version \"" + name + "\", version number '" + int1 + "' is already associated with \"" + (String)MCVersionRegistry.VERSION_NAMES.get(int1));
                    }
                    MCVersionRegistry.VERSION_NAMES.put(int1, name.substring(1).replace("_PRE", "-PRE").replace("_RC", "-RC").replace('_', '.').toLowerCase(Locale.ROOT));
                }
            }
        }
        for (int intValue : MCVersionRegistry.DATACONVERTER_VERSIONS_MAJOR) {
            if (MCVersionRegistry.VERSION_NAMES.containsKey(intValue)) {
                continue;
            }
            int n = Integer.MAX_VALUE;
            String s = null;
            for (final int intValue2 : MCVersionRegistry.VERSION_NAMES.keySet()) {
                if (intValue2 > intValue && intValue2 < n) {
                    n = intValue2;
                    s = MCVersionRegistry.VERSION_NAMES.get(intValue2);
                }
            }
            if (s == null) {
                MCVersionRegistry.VERSION_NAMES.put(intValue, "unregistered_v" + intValue);
            }
            else {
                MCVersionRegistry.VERSION_NAMES.put(intValue, s + "-dev" + (n - intValue));
            }
        }
        MCVersionRegistry.VERSION_NAMES.put(99, "pre_converter");
        VERSION_LIST = new IntArrayList(new IntRBTreeSet(MCVersionRegistry.VERSION_NAMES.keySet()));
        DATA_VERSION_LIST = new LongArrayList();
        for (final int intValue3 : MCVersionRegistry.VERSION_LIST) {
            MCVersionRegistry.DATA_VERSION_LIST.add(DataConverter.encodeVersions(intValue3, 0));
            final IntArrayList list = MCVersionRegistry.SUBVERSIONS.get(intValue3);
            if (list == null) {
                continue;
            }
            final IntListIterator iterator4 = list.iterator();
            while (iterator4.hasNext()) {
                MCVersionRegistry.DATA_VERSION_LIST.add(DataConverter.encodeVersions(intValue3, iterator4.next()));
            }
        }
        MCVersionRegistry.DATA_VERSION_LIST.sort((LongComparator)null);
        for (final int intValue4 : MCVersionRegistry.DATACONVERTER_VERSIONS_MAJOR) {
            MCVersionRegistry.DATACONVERTER_VERSIONS.add(DataConverter.encodeVersions(intValue4, 0));
            final IntArrayList list2 = MCVersionRegistry.SUBVERSIONS.get(intValue4);
            if (list2 == null) {
                continue;
            }
            final IntListIterator iterator6 = list2.iterator();
            while (iterator6.hasNext()) {
                MCVersionRegistry.DATACONVERTER_VERSIONS.add(DataConverter.encodeVersions(intValue4, iterator6.next()));
            }
        }
    }
}
