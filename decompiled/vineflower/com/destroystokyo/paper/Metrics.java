package com.destroystokyo.paper;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPOutputStream;
import javax.net.ssl.HttpsURLConnection;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.craftbukkit.Main;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.plugin.Plugin;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class Metrics {
   private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
   public static final int B_STATS_VERSION = 1;
   private static final String URL = "https://bstats.org/submitData/server-implementation";
   private static boolean logFailedRequests = false;
   private static Logger logger = Logger.getLogger("bStats");
   private final String name;
   private final String serverUUID;
   private final List<Metrics.CustomChart> charts = new ArrayList<>();

   public Metrics(String name, String serverUUID, boolean logFailedRequests, Logger logger) {
      this.name = name;
      this.serverUUID = serverUUID;
      Metrics.logFailedRequests = logFailedRequests;
      Metrics.logger = logger;
      this.startSubmitting();
   }

   public void addCustomChart(Metrics.CustomChart chart) {
      if (chart == null) {
         throw new IllegalArgumentException("Chart cannot be null!");
      }

      this.charts.add(chart);
   }

   private void startSubmitting() {
      Runnable submitTask = () -> {
         if (!MinecraftServer.getServer().hasStopped()) {
            this.submitData();
         }
      };
      long initialDelay = (long)(60000.0 * (3.0 + Math.random() * 3.0));
      long secondDelay = (long)(60000.0 * (Math.random() * 30.0));
      this.scheduler.schedule(submitTask, initialDelay, TimeUnit.MILLISECONDS);
      this.scheduler.scheduleAtFixedRate(submitTask, initialDelay + secondDelay, 1800000L, TimeUnit.MILLISECONDS);
   }

   private JSONObject getPluginData() {
      JSONObject data = new JSONObject();
      data.put("pluginName", this.name);
      JSONArray customCharts = new JSONArray();

      for (Metrics.CustomChart customChart : this.charts) {
         JSONObject chart = customChart.getRequestJsonObject();
         if (chart != null) {
            customCharts.add(chart);
         }
      }

      data.put("customCharts", customCharts);
      return data;
   }

   private JSONObject getServerData() {
      String osName = System.getProperty("os.name");
      String osArch = System.getProperty("os.arch");
      String osVersion = System.getProperty("os.version");
      int coreCount = Runtime.getRuntime().availableProcessors();
      JSONObject data = new JSONObject();
      data.put("serverUUID", this.serverUUID);
      data.put("osName", osName);
      data.put("osArch", osArch);
      data.put("osVersion", osVersion);
      data.put("coreCount", coreCount);
      return data;
   }

   private void submitData() {
      JSONObject data = this.getServerData();
      JSONArray pluginData = new JSONArray();
      pluginData.add(this.getPluginData());
      data.put("plugins", pluginData);

      try {
         sendData(data);
      } catch (Exception e) {
         if (logFailedRequests) {
            logger.log(Level.WARNING, "Could not submit stats of " + this.name, e);
         }
      }
   }

   private static void sendData(JSONObject data) throws Exception {
      if (data == null) {
         throw new IllegalArgumentException("Data cannot be null!");
      }

      HttpsURLConnection connection = (HttpsURLConnection)new URL("https://bstats.org/submitData/server-implementation").openConnection();
      byte[] compressedData = compress(data.toString());
      connection.setRequestMethod("POST");
      connection.addRequestProperty("Accept", "application/json");
      connection.addRequestProperty("Connection", "close");
      connection.addRequestProperty("Content-Encoding", "gzip");
      connection.addRequestProperty("Content-Length", String.valueOf(compressedData.length));
      connection.setRequestProperty("Content-Type", "application/json");
      connection.setRequestProperty("User-Agent", "MC-Server/1");
      connection.setDoOutput(true);
      DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());
      outputStream.write(compressedData);
      outputStream.flush();
      outputStream.close();
      connection.getInputStream().close();
   }

   private static byte[] compress(String str) throws IOException {
      if (str == null) {
         return null;
      }

      ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
      GZIPOutputStream gzip = new GZIPOutputStream(outputStream);
      gzip.write(str.getBytes(StandardCharsets.UTF_8));
      gzip.close();
      return outputStream.toByteArray();
   }

   public static class AdvancedBarChart extends Metrics.CustomChart {
      private final Callable<Map<String, int[]>> callable;

      public AdvancedBarChart(String chartId, Callable<Map<String, int[]>> callable) {
         super(chartId);
         this.callable = callable;
      }

      @Override
      protected JSONObject getChartData() throws Exception {
         JSONObject data = new JSONObject();
         JSONObject values = new JSONObject();
         Map<String, int[]> map = this.callable.call();
         if (map != null && !map.isEmpty()) {
            boolean allSkipped = true;

            for (Entry<String, int[]> entry : map.entrySet()) {
               if (entry.getValue().length != 0) {
                  allSkipped = false;
                  JSONArray categoryValues = new JSONArray();

                  for (int categoryValue : entry.getValue()) {
                     categoryValues.add(categoryValue);
                  }

                  values.put(entry.getKey(), categoryValues);
               }
            }

            if (allSkipped) {
               return null;
            }

            data.put("values", values);
            return data;
         } else {
            return null;
         }
      }
   }

   public static class AdvancedPie extends Metrics.CustomChart {
      private final Callable<Map<String, Integer>> callable;

      public AdvancedPie(String chartId, Callable<Map<String, Integer>> callable) {
         super(chartId);
         this.callable = callable;
      }

      @Override
      protected JSONObject getChartData() throws Exception {
         JSONObject data = new JSONObject();
         JSONObject values = new JSONObject();
         Map<String, Integer> map = this.callable.call();
         if (map != null && !map.isEmpty()) {
            boolean allSkipped = true;

            for (Entry<String, Integer> entry : map.entrySet()) {
               if (entry.getValue() != 0) {
                  allSkipped = false;
                  values.put(entry.getKey(), entry.getValue());
               }
            }

            if (allSkipped) {
               return null;
            }

            data.put("values", values);
            return data;
         } else {
            return null;
         }
      }
   }

   public abstract static class CustomChart {
      final String chartId;

      CustomChart(String chartId) {
         if (chartId != null && !chartId.isEmpty()) {
            this.chartId = chartId;
         } else {
            throw new IllegalArgumentException("ChartId cannot be null or empty!");
         }
      }

      private JSONObject getRequestJsonObject() {
         JSONObject chart = new JSONObject();
         chart.put("chartId", this.chartId);

         try {
            JSONObject data = this.getChartData();
            if (data == null) {
               return null;
            }

            chart.put("data", data);
            return chart;
         } catch (Throwable t) {
            if (Metrics.logFailedRequests) {
               Metrics.logger.log(Level.WARNING, "Failed to get data for custom chart with id " + this.chartId, t);
            }

            return null;
         }
      }

      protected abstract JSONObject getChartData() throws Exception;
   }

   public static class DrilldownPie extends Metrics.CustomChart {
      private final Callable<Map<String, Map<String, Integer>>> callable;

      public DrilldownPie(String chartId, Callable<Map<String, Map<String, Integer>>> callable) {
         super(chartId);
         this.callable = callable;
      }

      @Override
      public JSONObject getChartData() throws Exception {
         JSONObject data = new JSONObject();
         JSONObject values = new JSONObject();
         Map<String, Map<String, Integer>> map = this.callable.call();
         if (map != null && !map.isEmpty()) {
            boolean reallyAllSkipped = true;

            for (Entry<String, Map<String, Integer>> entryValues : map.entrySet()) {
               JSONObject value = new JSONObject();
               boolean allSkipped = true;

               for (Entry<String, Integer> valueEntry : map.get(entryValues.getKey()).entrySet()) {
                  value.put(valueEntry.getKey(), valueEntry.getValue());
                  allSkipped = false;
               }

               if (!allSkipped) {
                  reallyAllSkipped = false;
                  values.put(entryValues.getKey(), value);
               }
            }

            if (reallyAllSkipped) {
               return null;
            }

            data.put("values", values);
            return data;
         } else {
            return null;
         }
      }
   }

   public static class MultiLineChart extends Metrics.CustomChart {
      private final Callable<Map<String, Integer>> callable;

      public MultiLineChart(String chartId, Callable<Map<String, Integer>> callable) {
         super(chartId);
         this.callable = callable;
      }

      @Override
      protected JSONObject getChartData() throws Exception {
         JSONObject data = new JSONObject();
         JSONObject values = new JSONObject();
         Map<String, Integer> map = this.callable.call();
         if (map != null && !map.isEmpty()) {
            boolean allSkipped = true;

            for (Entry<String, Integer> entry : map.entrySet()) {
               if (entry.getValue() != 0) {
                  allSkipped = false;
                  values.put(entry.getKey(), entry.getValue());
               }
            }

            if (allSkipped) {
               return null;
            }

            data.put("values", values);
            return data;
         } else {
            return null;
         }
      }
   }

   public static class PaperMetrics {
      public static void startMetrics() {
         File configFile = new File(new File((File)MinecraftServer.getServer().options.valueOf("plugins"), "bStats"), "config.yml");
         YamlConfiguration config = YamlConfiguration.loadConfiguration(configFile);
         if (!config.isSet("serverUuid")) {
            config.addDefault("enabled", true);
            config.addDefault("serverUuid", UUID.randomUUID().toString());
            config.addDefault("logFailedRequests", false);
            config.options()
               .header(
                  "bStats collects some data for plugin authors like how many servers are using their plugins.\nTo honor their work, you should not disable it.\nThis has nearly no effect on the server performance!\nCheck out https://bStats.org/ to learn more :)"
               )
               .copyDefaults(true);

            try {
               config.save(configFile);
            } catch (IOException var8) {
            }
         }

         String serverUUID = config.getString("serverUuid");
         boolean logFailedRequests = config.getBoolean("logFailedRequests", false);
         Metrics metrics = new Metrics("UniverseSpigot", serverUUID, logFailedRequests, Bukkit.getLogger());
         metrics.addCustomChart(new Metrics.SimplePie("minecraft_version", () -> {
            String minecraftVersion = Bukkit.getVersion();
            return minecraftVersion.substring(minecraftVersion.indexOf("MC: ") + 4, minecraftVersion.length() - 1);
         }));
         metrics.addCustomChart(new Metrics.SingleLineChart("players", () -> Bukkit.getOnlinePlayers().size()));
         metrics.addCustomChart(new Metrics.SimplePie("online_mode", () -> Bukkit.getOnlineMode() ? "online" : "offline"));
         String implVersion = Main.class.getPackage().getImplementationVersion();
         String paperVersion;
         if (implVersion != null) {
            String buildOrHash = implVersion.substring(implVersion.lastIndexOf(45) + 1);
            paperVersion = "git-UniverseSpigot-%s-%s".formatted(Bukkit.getServer().getMinecraftVersion(), buildOrHash);
         } else {
            paperVersion = "unknown";
         }

         metrics.addCustomChart(new Metrics.SimplePie("universespigot_version", () -> paperVersion));
         metrics.addCustomChart(new Metrics.DrilldownPie("java_version", () -> {
            Map<String, Map<String, Integer>> map = new HashMap<>();
            String javaVersion = System.getProperty("java.version");
            Map<String, Integer> entry = new HashMap<>();
            entry.put(javaVersion, 1);
            String majorVersion = javaVersion.split("\\.")[0];
            int indexOf = javaVersion.lastIndexOf(46);
            String release;
            if (majorVersion.equals("1")) {
               release = "Java " + javaVersion.substring(0, indexOf);
            } else {
               Matcher versionMatcher = Pattern.compile("\\d+").matcher(majorVersion);
               if (versionMatcher.find()) {
                  majorVersion = versionMatcher.group(0);
               }

               release = "Java " + majorVersion;
            }

            map.put(release, entry);
            return map;
         }));
         metrics.addCustomChart(new Metrics.DrilldownPie("legacy_plugins", () -> {
            Map<String, Map<String, Integer>> map = new HashMap<>();
            int legacy = 0;

            for (Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
               if (CraftMagicNumbers.isLegacy(plugin.getDescription())) {
                  legacy++;
               }
            }

            Map<String, Integer> entry = new HashMap<>();
            entry.put(String.valueOf(legacy), 1);
            if (legacy == 0) {
               map.put("0 \ud83d\ude0e", entry);
            } else if (legacy <= 5) {
               map.put("1-5", entry);
            } else if (legacy <= 10) {
               map.put("6-10", entry);
            } else if (legacy <= 25) {
               map.put("11-25", entry);
            } else if (legacy <= 50) {
               map.put("26-50", entry);
            } else {
               map.put("50+ \ud83d\ude2d", entry);
            }

            return map;
         }));
      }
   }

   public static class SimpleBarChart extends Metrics.CustomChart {
      private final Callable<Map<String, Integer>> callable;

      public SimpleBarChart(String chartId, Callable<Map<String, Integer>> callable) {
         super(chartId);
         this.callable = callable;
      }

      @Override
      protected JSONObject getChartData() throws Exception {
         JSONObject data = new JSONObject();
         JSONObject values = new JSONObject();
         Map<String, Integer> map = this.callable.call();
         if (map != null && !map.isEmpty()) {
            for (Entry<String, Integer> entry : map.entrySet()) {
               JSONArray categoryValues = new JSONArray();
               categoryValues.add(entry.getValue());
               values.put(entry.getKey(), categoryValues);
            }

            data.put("values", values);
            return data;
         } else {
            return null;
         }
      }
   }

   public static class SimplePie extends Metrics.CustomChart {
      private final Callable<String> callable;

      public SimplePie(String chartId, Callable<String> callable) {
         super(chartId);
         this.callable = callable;
      }

      @Override
      protected JSONObject getChartData() throws Exception {
         JSONObject data = new JSONObject();
         String value = this.callable.call();
         if (value != null && !value.isEmpty()) {
            data.put("value", value);
            return data;
         } else {
            return null;
         }
      }
   }

   public static class SingleLineChart extends Metrics.CustomChart {
      private final Callable<Integer> callable;

      public SingleLineChart(String chartId, Callable<Integer> callable) {
         super(chartId);
         this.callable = callable;
      }

      @Override
      protected JSONObject getChartData() throws Exception {
         JSONObject data = new JSONObject();
         int value = this.callable.call();
         if (value == 0) {
            return null;
         }

         data.put("value", value);
         return data;
      }
   }
}
