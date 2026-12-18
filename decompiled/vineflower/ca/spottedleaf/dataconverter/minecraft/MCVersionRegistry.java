package ca.spottedleaf.dataconverter.minecraft;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Locale;
import org.slf4j.Logger;

public final class MCVersionRegistry {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Int2ObjectLinkedOpenHashMap<String> VERSION_NAMES = new Int2ObjectLinkedOpenHashMap<>();
   private static final IntArrayList VERSION_LIST;
   private static final LongArrayList DATA_VERSION_LIST;
   private static final IntArrayList DATACONVERTER_VERSIONS_LIST;
   private static final IntLinkedOpenHashSet DATACONVERTER_VERSIONS_MAJOR = new IntLinkedOpenHashSet();
   private static final LongLinkedOpenHashSet DATACONVERTER_VERSIONS = new LongLinkedOpenHashSet();
   private static final Int2ObjectLinkedOpenHashMap<IntArrayList> SUBVERSIONS = new Int2ObjectLinkedOpenHashMap<>();
   private static final LongArrayList BREAKPOINTS = new LongArrayList();

   private static void registerSubVersion(int var0, int var1) {
      if (DATA_VERSION_LIST != null) {
         throw new IllegalStateException("Added too late!");
      }

      SUBVERSIONS.computeIfAbsent(var0, var0x -> new IntArrayList()).add(var1);
   }

   private static void registerBreakpointBefore(int var0) {
      registerBreakpointBefore(var0, 0);
   }

   private static void registerBreakpointBefore(int var0, int var1) {
      BREAKPOINTS.add(DataConverter.encodeVersions(var0, var1) - 1L);
   }

   private static void registerBreakpoint(int var0) {
      registerBreakpoint(var0, 0);
   }

   private static void registerBreakpoint(int var0, int var1) {
      BREAKPOINTS.add(DataConverter.encodeVersions(var0, var1));
   }

   private static void registerBreakpointAfter(int var0) {
      registerBreakpointAfter(var0, 0);
   }

   private static void registerBreakpointAfter(int var0, int var1) {
      BREAKPOINTS.add(DataConverter.encodeVersions(var0, var1) + 1L);
   }

   public static boolean hasDataConverters(int var0) {
      return DATACONVERTER_VERSIONS_MAJOR.contains(var0);
   }

   public String getVersionName(int var1) {
      return VERSION_NAMES.get(var1);
   }

   public boolean isRegisteredVersion(int var1) {
      return VERSION_NAMES.containsKey(var1);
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

   public static void checkVersion(long var0) {
      if (!DATACONVERTER_VERSIONS.contains(var0)) {
         throw new IllegalStateException(
            "Version " + DataConverter.encodedToString(var0) + " is not registered to have dataconverters, yet has a dataconverter"
         );
      }
   }

   private MCVersionRegistry() {
   }

   static {
      int[] var0 = new int[]{
         99,
         100,
         101,
         102,
         105,
         106,
         107,
         108,
         109,
         110,
         111,
         113,
         135,
         143,
         147,
         165,
         501,
         502,
         505,
         700,
         701,
         702,
         703,
         704,
         705,
         804,
         806,
         808,
         808,
         813,
         816,
         820,
         1022,
         1125,
         1344,
         1446,
         1450,
         1451,
         1451,
         1451,
         1451,
         1451,
         1451,
         1451,
         1451,
         1451,
         1456,
         1458,
         1460,
         1466,
         1470,
         1474,
         1475,
         1480,
         1481,
         1483,
         1484,
         1486,
         1487,
         1488,
         1490,
         1492,
         1494,
         1496,
         1500,
         1501,
         1502,
         1506,
         1510,
         1514,
         1515,
         1624,
         1800,
         1801,
         1802,
         1803,
         1904,
         1905,
         1906,
         1909,
         1911,
         1914,
         1917,
         1918,
         1920,
         1925,
         1928,
         1929,
         1931,
         1936,
         1946,
         1948,
         1953,
         1955,
         1961,
         1963,
         2100,
         2202,
         2209,
         2211,
         2218,
         2501,
         2502,
         2503,
         2505,
         2508,
         2509,
         2511,
         2514,
         2516,
         2518,
         2519,
         2522,
         2523,
         2527,
         2528,
         2529,
         2531,
         2533,
         2556,
         2535,
         2537,
         2538,
         2550,
         2551,
         2552,
         2553,
         2558,
         2568,
         2671,
         2679,
         2680,
         2684,
         2686,
         2688,
         2690,
         2691,
         2693,
         2696,
         2700,
         2701,
         2702,
         2704,
         2707,
         2710,
         2717,
         2825,
         2831,
         2832,
         2833,
         2838,
         2841,
         2842,
         2843,
         2846,
         2852,
         2967,
         2970,
         3077,
         3078,
         3081,
         3082,
         3083,
         3084,
         3086,
         3087,
         3088,
         3090,
         3093,
         3094,
         3097,
         3108,
         3201,
         3203,
         3204,
         3209,
         3214,
         3319,
         3322,
         3438,
         3439,
         3440,
         3441,
         3447,
         3448,
         3450,
         3451,
         3459,
         3564,
         3565,
         3566,
         3568,
         3683,
         3685,
         3692,
         3800,
         3803,
         3807,
         3808,
         3809,
         3812,
         3813,
         3814,
         3818,
         3820,
         3825,
         3828,
         3833,
         3939,
         3943,
         3945,
         4054,
         4055,
         4057,
         4059,
         4061,
         4064,
         4067,
         4068,
         4081,
         4173,
         4175,
         4176,
         4180,
         4181,
         4185,
         4187,
         4290,
         4291,
         4292,
         4293,
         4294,
         4295,
         4296,
         4297,
         4299,
         4300,
         4301,
         4302,
         4303,
         4305,
         4306,
         4307,
         4309,
         4311,
         4312,
         4314,
         4420,
         4424,
         4439,
         4535,
         4537,
         4541,
         4544,
         4548,
         4649,
         4651,
         4657,
         4658,
         4661
      };
      Arrays.sort(var0);
      DATACONVERTER_VERSIONS_MAJOR.addAll(DATACONVERTER_VERSIONS_LIST = new IntArrayList(var0));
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
      Field[] var10 = MCVersions.class.getDeclaredFields();

      for (Field var4 : var10) {
         int var5 = var4.getModifiers();
         if (var4.getType() == int.class && !var4.isSynthetic() && Modifier.isPublic(var5) && Modifier.isStatic(var5) && Modifier.isFinal(var5)) {
            String var6 = var4.getName();

            int var7;
            try {
               var7 = var4.getInt(null);
            } catch (Exception var9) {
               throw new RuntimeException(var9);
            }

            if (VERSION_NAMES.containsKey(var7) && var7 != 111 && var7 != 4321) {
               LOGGER.warn(
                  "Error registering version \"" + var6 + "\", version number '" + var7 + "' is already associated with \"" + VERSION_NAMES.get(var7) + "\""
               );
            }

            VERSION_NAMES.put(var7, var6.substring(1).replace("_PRE", "-PRE").replace("_RC", "-RC").replace('_', '.').toLowerCase(Locale.ROOT));
         }
      }

      for (int var14 : DATACONVERTER_VERSIONS_MAJOR) {
         if (!VERSION_NAMES.containsKey(var14)) {
            int var17 = Integer.MAX_VALUE;
            String var20 = null;

            for (int var26 : VERSION_NAMES.keySet()) {
               if (var26 > var14 && var26 < var17) {
                  var17 = var26;
                  var20 = VERSION_NAMES.get(var26);
               }
            }

            if (var20 == null) {
               VERSION_NAMES.put(var14, "unregistered_v" + var14);
            } else {
               VERSION_NAMES.put(var14, var20 + "-dev" + (var17 - var14));
            }
         }
      }

      VERSION_NAMES.put(99, "pre_converter");
      VERSION_LIST = new IntArrayList(new IntRBTreeSet(VERSION_NAMES.keySet()));
      DATA_VERSION_LIST = new LongArrayList();

      for (int var15 : VERSION_LIST) {
         DATA_VERSION_LIST.add(DataConverter.encodeVersions(var15, 0));
         IntArrayList var18 = SUBVERSIONS.get(var15);
         if (var18 != null) {
            for (int var24 : var18) {
               DATA_VERSION_LIST.add(DataConverter.encodeVersions(var15, var24));
            }
         }
      }

      DATA_VERSION_LIST.sort((LongComparator)null);

      for (int var16 : DATACONVERTER_VERSIONS_MAJOR) {
         DATACONVERTER_VERSIONS.add(DataConverter.encodeVersions(var16, 0));
         IntArrayList var19 = SUBVERSIONS.get(var16);
         if (var19 != null) {
            for (int var25 : var19) {
               DATACONVERTER_VERSIONS.add(DataConverter.encodeVersions(var16, var25));
            }
         }
      }
   }
}
