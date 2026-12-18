// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import org.bukkit.plugin.Plugin;
import java.util.regex.Matcher;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import java.util.regex.Pattern;
import java.util.HashMap;
import org.bukkit.craftbukkit.Main;
import org.bukkit.Bukkit;
import java.util.UUID;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.util.Map;
import java.util.concurrent.Callable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.io.OutputStream;
import java.util.zip.GZIPOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import java.util.logging.Level;
import java.util.Iterator;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import java.util.concurrent.TimeUnit;
import net.minecraft.server.MinecraftServer;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.List;
import java.util.logging.Logger;
import java.util.concurrent.ScheduledExecutorService;

public class Metrics
{
    private final ScheduledExecutorService scheduler;
    public static final int B_STATS_VERSION = 1;
    private static final String URL = "https://bstats.org/submitData/server-implementation";
    private static boolean logFailedRequests;
    private static Logger logger;
    private final String name;
    private final String serverUUID;
    private final List<CustomChart> charts;
    
    public Metrics(final String name, final String serverUUID, final boolean logFailedRequests, final Logger logger) {
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.charts = new ArrayList<CustomChart>();
        this.name = name;
        this.serverUUID = serverUUID;
        Metrics.logFailedRequests = logFailedRequests;
        Metrics.logger = logger;
        this.startSubmitting();
    }
    
    public void addCustomChart(final CustomChart chart) {
        if (chart == null) {
            throw new IllegalArgumentException("Chart cannot be null!");
        }
        this.charts.add(chart);
    }
    
    private void startSubmitting() {
        final Runnable submitTask = () -> {
            if (!MinecraftServer.getServer().hasStopped()) {
                this.submitData();
            }
            return;
        };
        final long initialDelay = (long)(60000.0 * (3.0 + Math.random() * 3.0));
        final long secondDelay = (long)(60000.0 * (Math.random() * 30.0));
        this.scheduler.schedule(submitTask, initialDelay, TimeUnit.MILLISECONDS);
        this.scheduler.scheduleAtFixedRate(submitTask, initialDelay + secondDelay, 1800000L, TimeUnit.MILLISECONDS);
    }
    
    private JSONObject getPluginData() {
        final JSONObject data = new JSONObject();
        data.put((Object)"pluginName", (Object)this.name);
        final JSONArray customCharts = new JSONArray();
        for (final CustomChart customChart : this.charts) {
            final JSONObject chart = customChart.getRequestJsonObject();
            if (chart == null) {
                continue;
            }
            customCharts.add((Object)chart);
        }
        data.put((Object)"customCharts", (Object)customCharts);
        return data;
    }
    
    private JSONObject getServerData() {
        final String osName = System.getProperty("os.name");
        final String osArch = System.getProperty("os.arch");
        final String osVersion = System.getProperty("os.version");
        final int coreCount = Runtime.getRuntime().availableProcessors();
        final JSONObject data = new JSONObject();
        data.put((Object)"serverUUID", (Object)this.serverUUID);
        data.put((Object)"osName", (Object)osName);
        data.put((Object)"osArch", (Object)osArch);
        data.put((Object)"osVersion", (Object)osVersion);
        data.put((Object)"coreCount", (Object)coreCount);
        return data;
    }
    
    private void submitData() {
        final JSONObject data = this.getServerData();
        final JSONArray pluginData = new JSONArray();
        pluginData.add((Object)this.getPluginData());
        data.put((Object)"plugins", (Object)pluginData);
        try {
            sendData(data);
        }
        catch (final Exception e) {
            if (Metrics.logFailedRequests) {
                Metrics.logger.log(Level.WARNING, "Could not submit stats of " + this.name, (Throwable)e);
            }
        }
    }
    
    private static void sendData(final JSONObject data) throws Exception {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null!");
        }
        final HttpsURLConnection connection = (HttpsURLConnection)new URL("https://bstats.org/submitData/server-implementation").openConnection();
        final byte[] compressedData = compress(data.toString());
        connection.setRequestMethod("POST");
        connection.addRequestProperty("Accept", "application/json");
        connection.addRequestProperty("Connection", "close");
        connection.addRequestProperty("Content-Encoding", "gzip");
        connection.addRequestProperty("Content-Length", String.valueOf(compressedData.length));
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("User-Agent", "MC-Server/1");
        connection.setDoOutput(true);
        final DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());
        outputStream.write(compressedData);
        outputStream.flush();
        outputStream.close();
        connection.getInputStream().close();
    }
    
    private static byte[] compress(final String str) throws IOException {
        if (str == null) {
            return null;
        }
        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        final GZIPOutputStream gzip = new GZIPOutputStream(outputStream);
        gzip.write(str.getBytes(StandardCharsets.UTF_8));
        gzip.close();
        return outputStream.toByteArray();
    }
    
    static {
        Metrics.logFailedRequests = false;
        Metrics.logger = Logger.getLogger("bStats");
    }
    
    public abstract static class CustomChart
    {
        final String chartId;
        
        CustomChart(final String chartId) {
            if (chartId == null || chartId.isEmpty()) {
                throw new IllegalArgumentException("ChartId cannot be null or empty!");
            }
            this.chartId = chartId;
        }
        
        private JSONObject getRequestJsonObject() {
            final JSONObject chart = new JSONObject();
            chart.put((Object)"chartId", (Object)this.chartId);
            try {
                final JSONObject data = this.getChartData();
                if (data == null) {
                    return null;
                }
                chart.put((Object)"data", (Object)data);
            }
            catch (final Throwable t) {
                if (Metrics.logFailedRequests) {
                    Metrics.logger.log(Level.WARNING, "Failed to get data for custom chart with id " + this.chartId, t);
                }
                return null;
            }
            return chart;
        }
        
        protected abstract JSONObject getChartData() throws Exception;
    }
    
    public static class SimplePie extends CustomChart
    {
        private final Callable<String> callable;
        
        public SimplePie(final String chartId, final Callable<String> callable) {
            super(chartId);
            this.callable = callable;
        }
        
        @Override
        protected JSONObject getChartData() throws Exception {
            final JSONObject data = new JSONObject();
            final String value = this.callable.call();
            if (value == null || value.isEmpty()) {
                return null;
            }
            data.put((Object)"value", (Object)value);
            return data;
        }
    }
    
    public static class AdvancedPie extends CustomChart
    {
        private final Callable<Map<String, Integer>> callable;
        
        public AdvancedPie(final String chartId, final Callable<Map<String, Integer>> callable) {
            super(chartId);
            this.callable = callable;
        }
        
        @Override
        protected JSONObject getChartData() throws Exception {
            final JSONObject data = new JSONObject();
            final JSONObject values = new JSONObject();
            final Map<String, Integer> map = this.callable.call();
            if (map == null || map.isEmpty()) {
                return null;
            }
            boolean allSkipped = true;
            for (final Map.Entry<String, Integer> entry : map.entrySet()) {
                if (entry.getValue() == 0) {
                    continue;
                }
                allSkipped = false;
                values.put((Object)entry.getKey(), (Object)entry.getValue());
            }
            if (allSkipped) {
                return null;
            }
            data.put((Object)"values", (Object)values);
            return data;
        }
    }
    
    public static class DrilldownPie extends CustomChart
    {
        private final Callable<Map<String, Map<String, Integer>>> callable;
        
        public DrilldownPie(final String chartId, final Callable<Map<String, Map<String, Integer>>> callable) {
            super(chartId);
            this.callable = callable;
        }
        
        public JSONObject getChartData() throws Exception {
            final JSONObject data = new JSONObject();
            final JSONObject values = new JSONObject();
            final Map<String, Map<String, Integer>> map = this.callable.call();
            if (map == null || map.isEmpty()) {
                return null;
            }
            boolean reallyAllSkipped = true;
            for (final Map.Entry<String, Map<String, Integer>> entryValues : map.entrySet()) {
                final JSONObject value = new JSONObject();
                boolean allSkipped = true;
                for (final Map.Entry<String, Integer> valueEntry : map.get(entryValues.getKey()).entrySet()) {
                    value.put((Object)valueEntry.getKey(), (Object)valueEntry.getValue());
                    allSkipped = false;
                }
                if (!allSkipped) {
                    reallyAllSkipped = false;
                    values.put((Object)entryValues.getKey(), (Object)value);
                }
            }
            if (reallyAllSkipped) {
                return null;
            }
            data.put((Object)"values", (Object)values);
            return data;
        }
    }
    
    public static class SingleLineChart extends CustomChart
    {
        private final Callable<Integer> callable;
        
        public SingleLineChart(final String chartId, final Callable<Integer> callable) {
            super(chartId);
            this.callable = callable;
        }
        
        @Override
        protected JSONObject getChartData() throws Exception {
            final JSONObject data = new JSONObject();
            final int value = this.callable.call();
            if (value == 0) {
                return null;
            }
            data.put((Object)"value", (Object)value);
            return data;
        }
    }
    
    public static class MultiLineChart extends CustomChart
    {
        private final Callable<Map<String, Integer>> callable;
        
        public MultiLineChart(final String chartId, final Callable<Map<String, Integer>> callable) {
            super(chartId);
            this.callable = callable;
        }
        
        @Override
        protected JSONObject getChartData() throws Exception {
            final JSONObject data = new JSONObject();
            final JSONObject values = new JSONObject();
            final Map<String, Integer> map = this.callable.call();
            if (map == null || map.isEmpty()) {
                return null;
            }
            boolean allSkipped = true;
            for (final Map.Entry<String, Integer> entry : map.entrySet()) {
                if (entry.getValue() == 0) {
                    continue;
                }
                allSkipped = false;
                values.put((Object)entry.getKey(), (Object)entry.getValue());
            }
            if (allSkipped) {
                return null;
            }
            data.put((Object)"values", (Object)values);
            return data;
        }
    }
    
    public static class SimpleBarChart extends CustomChart
    {
        private final Callable<Map<String, Integer>> callable;
        
        public SimpleBarChart(final String chartId, final Callable<Map<String, Integer>> callable) {
            super(chartId);
            this.callable = callable;
        }
        
        @Override
        protected JSONObject getChartData() throws Exception {
            final JSONObject data = new JSONObject();
            final JSONObject values = new JSONObject();
            final Map<String, Integer> map = this.callable.call();
            if (map == null || map.isEmpty()) {
                return null;
            }
            for (final Map.Entry<String, Integer> entry : map.entrySet()) {
                final JSONArray categoryValues = new JSONArray();
                categoryValues.add((Object)entry.getValue());
                values.put((Object)entry.getKey(), (Object)categoryValues);
            }
            data.put((Object)"values", (Object)values);
            return data;
        }
    }
    
    public static class AdvancedBarChart extends CustomChart
    {
        private final Callable<Map<String, int[]>> callable;
        
        public AdvancedBarChart(final String chartId, final Callable<Map<String, int[]>> callable) {
            super(chartId);
            this.callable = callable;
        }
        
        @Override
        protected JSONObject getChartData() throws Exception {
            final JSONObject data = new JSONObject();
            final JSONObject values = new JSONObject();
            final Map<String, int[]> map = this.callable.call();
            if (map == null || map.isEmpty()) {
                return null;
            }
            boolean allSkipped = true;
            for (final Map.Entry<String, int[]> entry : map.entrySet()) {
                if (entry.getValue().length == 0) {
                    continue;
                }
                allSkipped = false;
                final JSONArray categoryValues = new JSONArray();
                for (final int categoryValue : entry.getValue()) {
                    categoryValues.add((Object)categoryValue);
                }
                values.put((Object)entry.getKey(), (Object)categoryValues);
            }
            if (allSkipped) {
                return null;
            }
            data.put((Object)"values", (Object)values);
            return data;
        }
    }
    
    public static class PaperMetrics
    {
        public static void startMetrics() {
            final File configFile = new File(new File((File)MinecraftServer.getServer().options.valueOf("plugins"), "bStats"), "config.yml");
            final YamlConfiguration config = YamlConfiguration.loadConfiguration(configFile);
            if (!config.isSet("serverUuid")) {
                config.addDefault("enabled", true);
                config.addDefault("serverUuid", UUID.randomUUID().toString());
                config.addDefault("logFailedRequests", false);
                config.options().header("""
                                        bStats collects some data for plugin authors like how many servers are using their plugins.
                                        To honor their work, you should not disable it.
                                        This has nearly no effect on the server performance!
                                        Check out https://bStats.org/ to learn more :)""").copyDefaults(true);
                try {
                    config.save(configFile);
                }
                catch (final IOException ex) {}
            }
            final String serverUUID = config.getString("serverUuid");
            final boolean logFailedRequests = config.getBoolean("logFailedRequests", false);
            final Metrics metrics = new Metrics("UniverseSpigot", serverUUID, logFailedRequests, Bukkit.getLogger());
            metrics.addCustomChart(new SimplePie("minecraft_version", () -> {
                final String minecraftVersion = Bukkit.getVersion();
                final String minecraftVersion2 = minecraftVersion.substring(minecraftVersion.indexOf("MC: ") + 4, minecraftVersion.length() - 1);
                return minecraftVersion2;
            }));
            metrics.addCustomChart(new SingleLineChart("players", () -> Bukkit.getOnlinePlayers().size()));
            metrics.addCustomChart(new SimplePie("online_mode", () -> Bukkit.getOnlineMode() ? "online" : "offline"));
            final String implVersion = Main.class.getPackage().getImplementationVersion();
            String paperVersion;
            if (implVersion != null) {
                final String buildOrHash = implVersion.substring(implVersion.lastIndexOf(45) + 1);
                paperVersion = "git-UniverseSpigot-%s-%s".formatted(Bukkit.getServer().getMinecraftVersion(), buildOrHash);
            }
            else {
                paperVersion = "unknown";
            }
            metrics.addCustomChart(new SimplePie("universespigot_version", () -> paperVersion));
            metrics.addCustomChart(new DrilldownPie("java_version", () -> {
                final HashMap<String, HashMap<String, Integer>> map = new HashMap<String, HashMap<String, Integer>>();
                final String javaVersion = System.getProperty("java.version");
                final HashMap<String, Integer> entry = new HashMap<String, Integer>();
                entry.put(javaVersion, 1);
                String majorVersion = javaVersion.split("\\.")[0];
                final int indexOf = javaVersion.lastIndexOf(46);
                String release;
                if (majorVersion.equals("1")) {
                    release = "Java " + javaVersion.substring(0, indexOf);
                }
                else {
                    final Matcher versionMatcher = Pattern.compile("\\d+").matcher(majorVersion);
                    if (versionMatcher.find()) {
                        majorVersion = versionMatcher.group(0);
                    }
                    release = "Java " + majorVersion;
                }
                map.put(release, entry);
                return map;
            }));
            metrics.addCustomChart(new DrilldownPie("legacy_plugins", () -> {
                final HashMap<String, HashMap<String, Integer>> map2 = new HashMap<String, HashMap<String, Integer>>();
                int legacy = 0;
                Bukkit.getPluginManager().getPlugins();
                final Plugin[] array;
                int i = 0;
                for (int length = array.length; i < length; ++i) {
                    final Plugin plugin = array[i];
                    if (CraftMagicNumbers.isLegacy(plugin.getDescription())) {
                        ++legacy;
                    }
                }
                final HashMap<String, Integer> entry2 = new HashMap<String, Integer>();
                entry2.put(String.valueOf(legacy), 1);
                if (legacy == 0) {
                    map2.put("0 \ud83d\ude0e", entry2);
                }
                else if (legacy <= 5) {
                    map2.put("1-5", entry2);
                }
                else if (legacy <= 10) {
                    map2.put("6-10", entry2);
                }
                else if (legacy <= 25) {
                    map2.put("11-25", entry2);
                }
                else if (legacy <= 50) {
                    map2.put("26-50", entry2);
                }
                else {
                    map2.put("50+ \ud83d\ude2d", entry2);
                }
                return map2;
            }));
        }
    }
}
