// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr;

import java.time.ZoneId;
import java.time.format.DateTimeFormatterBuilder;
import com.mojang.logging.LogUtils;
import net.minecraft.util.profiling.jfr.event.StructureGenerationEvent;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.core.Holder;
import net.minecraft.util.profiling.jfr.event.ChunkGenerationEvent;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.profiling.jfr.event.WorldLoadFinishedEvent;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.util.profiling.jfr.event.ChunkRegionWriteEvent;
import net.minecraft.util.profiling.jfr.event.ChunkRegionReadEvent;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import java.util.function.Function;
import net.minecraft.util.profiling.jfr.event.PacketSentEvent;
import net.minecraft.util.profiling.jfr.event.PacketReceivedEvent;
import java.net.SocketAddress;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.ConnectionProtocol;
import java.text.ParseException;
import net.minecraft.util.FileUtil;
import java.nio.file.Paths;
import net.minecraft.util.Util;
import net.minecraft.SharedConstants;
import java.util.Locale;
import java.util.Objects;
import java.time.temporal.TemporalAccessor;
import java.time.Instant;
import jdk.jfr.Configuration;
import java.nio.file.Path;
import java.net.URL;
import java.io.IOException;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import jdk.jfr.FlightRecorderListener;
import java.util.function.Consumer;
import jdk.jfr.FlightRecorder;
import net.minecraft.util.profiling.jfr.event.ServerTickTimeEvent;
import net.minecraft.util.profiling.jfr.event.ClientFpsEvent;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.profiling.jfr.event.NetworkSummaryEvent;
import java.util.Map;
import jdk.jfr.Recording;
import java.time.format.DateTimeFormatter;
import jdk.jfr.Event;
import java.util.List;
import org.slf4j.Logger;

public class JfrProfiler implements JvmProfiler
{
    private static final Logger LOGGER;
    public static final String ROOT_CATEGORY = "Minecraft";
    public static final String WORLD_GEN_CATEGORY = "World Generation";
    public static final String TICK_CATEGORY = "Ticking";
    public static final String NETWORK_CATEGORY = "Network";
    public static final String STORAGE_CATEGORY = "Storage";
    private static final List<Class<? extends Event>> CUSTOM_EVENTS;
    private static final String FLIGHT_RECORDER_CONFIG = "/flightrecorder-config.jfc";
    private static final DateTimeFormatter DATE_TIME_FORMATTER;
    private static final JfrProfiler INSTANCE;
    Recording recording;
    private int currentFPS;
    private float currentAverageTickTimeServer;
    private final Map<String, NetworkSummaryEvent.SumAggregation> networkTrafficByAddress;
    private final Runnable periodicClientFps;
    private final Runnable periodicServerTickTime;
    private final Runnable periodicNetworkSummary;
    
    private JfrProfiler() {
        this.networkTrafficByAddress = new ConcurrentHashMap<String, NetworkSummaryEvent.SumAggregation>();
        this.periodicClientFps = (() -> new ClientFpsEvent(this.currentFPS).commit());
        this.periodicServerTickTime = (() -> new ServerTickTimeEvent(this.currentAverageTickTimeServer).commit());
        this.periodicNetworkSummary = (() -> {
            final Iterator<NetworkSummaryEvent.SumAggregation> iterator = this.networkTrafficByAddress.values().iterator();
            while (iterator.hasNext()) {
                iterator.next().commitEvent();
                iterator.remove();
            }
            return;
        });
        JfrProfiler.CUSTOM_EVENTS.forEach(FlightRecorder::register);
        this.registerPeriodicEvents();
        FlightRecorder.addListener(new FlightRecorderListener() {
            @Override
            public void recordingStateChanged(final Recording recording) {
                switch (recording.getState()) {
                    case STOPPED: {
                        JfrProfiler.this.registerPeriodicEvents();
                        break;
                    }
                }
            }
        });
    }
    
    void registerPeriodicEvents() {
        addPeriodicEvent(ClientFpsEvent.class, this.periodicClientFps);
        addPeriodicEvent(ServerTickTimeEvent.class, this.periodicServerTickTime);
        addPeriodicEvent(NetworkSummaryEvent.class, this.periodicNetworkSummary);
    }
    
    private static void addPeriodicEvent(final Class<? extends Event> eventType, final Runnable event) {
        FlightRecorder.removePeriodicEvent(event);
        FlightRecorder.addPeriodicEvent(eventType, event);
    }
    
    public static JfrProfiler getInstance() {
        return JfrProfiler.INSTANCE;
    }
    
    @Override
    public boolean start(final Environment environment) {
        final URL resource = JfrProfiler.class.getResource("/flightrecorder-config.jfc");
        if (resource == null) {
            JfrProfiler.LOGGER.warn("Could not find default flight recorder config at {}", "/flightrecorder-config.jfc");
            return false;
        }
        try {
            boolean var4;
            try (final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8))) {
                var4 = this.start(bufferedReader, environment);
            }
            return var4;
        }
        catch (final IOException var5) {
            JfrProfiler.LOGGER.warn("Failed to start flight recorder using configuration at {}", resource, var5);
            return false;
        }
    }
    
    @Override
    public Path stop() {
        if (this.recording == null) {
            throw new IllegalStateException("Not currently profiling");
        }
        this.networkTrafficByAddress.clear();
        final Path destination = this.recording.getDestination();
        this.recording.stop();
        return destination;
    }
    
    @Override
    public boolean isRunning() {
        return this.recording != null;
    }
    
    @Override
    public boolean isAvailable() {
        return FlightRecorder.isAvailable();
    }
    
    private boolean start(final Reader reader, final Environment environment) {
        if (this.isRunning()) {
            JfrProfiler.LOGGER.warn("Profiling already in progress");
            return false;
        }
        try {
            final Configuration configuration = Configuration.create(reader);
            final String string = JfrProfiler.DATE_TIME_FORMATTER.format(Instant.now());
            this.recording = Util.make(new Recording(configuration), recording -> {
                final List<Class<? extends Event>> custom_EVENTS = JfrProfiler.CUSTOM_EVENTS;
                Objects.requireNonNull(recording);
                custom_EVENTS.forEach(recording::enable);
                recording.setDumpOnExit(true);
                recording.setToDisk(true);
                recording.setName(String.format(Locale.ROOT, "%s-%s-%s", environment.getDescription(), SharedConstants.getCurrentVersion().name(), string));
                return;
            });
            final Path path = Paths.get(String.format(Locale.ROOT, "debug/%s-%s.jfr", environment.getDescription(), string), new String[0]);
            FileUtil.createDirectoriesSafe(path.getParent());
            this.recording.setDestination(path);
            this.recording.start();
            this.setupSummaryListener();
        }
        catch (final ParseException | IOException var6) {
            JfrProfiler.LOGGER.warn("Failed to start jfr profiling", var6);
            return false;
        }
        JfrProfiler.LOGGER.info("Started flight recorder profiling id({}):name({}) - will dump to {} on exit or stop command", this.recording.getId(), this.recording.getName(), this.recording.getDestination());
        return true;
    }
    
    private void setupSummaryListener() {
        FlightRecorder.addListener(new FlightRecorderListener() {
            final SummaryReporter summaryReporter = new SummaryReporter(() -> JfrProfiler.this.recording = null);
            
            @Override
            public void recordingStateChanged(final Recording recording) {
                if (recording == JfrProfiler.this.recording) {
                    switch (recording.getState()) {
                        case STOPPED: {
                            this.summaryReporter.recordingStopped(recording.getDestination());
                            FlightRecorder.removeListener(this);
                            break;
                        }
                    }
                }
            }
        });
    }
    
    @Override
    public void onClientTick(final int fps) {
        if (ClientFpsEvent.TYPE.isEnabled()) {
            this.currentFPS = fps;
        }
    }
    
    @Override
    public void onServerTick(final float currentAverageTickTime) {
        if (ServerTickTimeEvent.TYPE.isEnabled()) {
            this.currentAverageTickTimeServer = currentAverageTickTime;
        }
    }
    
    @Override
    public void onPacketReceived(final ConnectionProtocol protocol, final PacketType<?> packetType, final SocketAddress address, final int size) {
        if (PacketReceivedEvent.TYPE.isEnabled()) {
            new PacketReceivedEvent(protocol.id(), packetType.flow().id(), packetType.id().toString(), address, size).commit();
        }
        if (NetworkSummaryEvent.TYPE.isEnabled()) {
            this.networkStatFor(address).trackReceivedPacket(size);
        }
    }
    
    @Override
    public void onPacketSent(final ConnectionProtocol protocol, final PacketType<?> packetType, final SocketAddress address, final int size) {
        if (PacketSentEvent.TYPE.isEnabled()) {
            new PacketSentEvent(protocol.id(), packetType.flow().id(), packetType.id().toString(), address, size).commit();
        }
        if (NetworkSummaryEvent.TYPE.isEnabled()) {
            this.networkStatFor(address).trackSentPacket(size);
        }
    }
    
    private NetworkSummaryEvent.SumAggregation networkStatFor(final SocketAddress remoteAddress) {
        return this.networkTrafficByAddress.computeIfAbsent(remoteAddress.toString(), NetworkSummaryEvent.SumAggregation::new);
    }
    
    @Override
    public void onRegionFileRead(final RegionStorageInfo regionStorageInfo, final ChunkPos chunkPos, final RegionFileVersion version, final int bytes) {
        if (ChunkRegionReadEvent.TYPE.isEnabled()) {
            new ChunkRegionReadEvent(regionStorageInfo, chunkPos, version, bytes).commit();
        }
    }
    
    @Override
    public void onRegionFileWrite(final RegionStorageInfo regionStorageInfo, final ChunkPos chunkPos, final RegionFileVersion version, final int bytes) {
        if (ChunkRegionWriteEvent.TYPE.isEnabled()) {
            new ChunkRegionWriteEvent(regionStorageInfo, chunkPos, version, bytes).commit();
        }
    }
    
    @Override
    public ProfiledDuration onWorldLoadedStarted() {
        if (!WorldLoadFinishedEvent.TYPE.isEnabled()) {
            return null;
        }
        final WorldLoadFinishedEvent worldLoadFinishedEvent = new WorldLoadFinishedEvent();
        worldLoadFinishedEvent.begin();
        return success -> worldLoadFinishedEvent.commit();
    }
    
    @Override
    public ProfiledDuration onChunkGenerate(final ChunkPos chunkPos, final ResourceKey<Level> level, final String name) {
        if (!ChunkGenerationEvent.TYPE.isEnabled()) {
            return null;
        }
        final ChunkGenerationEvent chunkGenerationEvent = new ChunkGenerationEvent(chunkPos, level, name);
        chunkGenerationEvent.begin();
        return success -> chunkGenerationEvent.commit();
    }
    
    @Override
    public ProfiledDuration onStructureGenerate(final ChunkPos chunkPos, final ResourceKey<Level> level, final Holder<Structure> structure) {
        if (!StructureGenerationEvent.TYPE.isEnabled()) {
            return null;
        }
        final StructureGenerationEvent structureGenerationEvent = new StructureGenerationEvent(chunkPos, structure, level);
        structureGenerationEvent.begin();
        return success -> {
            structureGenerationEvent.success = success;
            structureGenerationEvent.commit();
        };
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CUSTOM_EVENTS = List.of(ChunkGenerationEvent.class, (Class<ChunkGenerationEvent>)ChunkRegionReadEvent.class, (Class<ChunkGenerationEvent>)ChunkRegionWriteEvent.class, (Class<ChunkGenerationEvent>)PacketReceivedEvent.class, (Class<ChunkGenerationEvent>)PacketSentEvent.class, (Class<ChunkGenerationEvent>)NetworkSummaryEvent.class, (Class<ChunkGenerationEvent>)ServerTickTimeEvent.class, (Class<ChunkGenerationEvent>)ClientFpsEvent.class, (Class<ChunkGenerationEvent>)StructureGenerationEvent.class, (Class<ChunkGenerationEvent>)WorldLoadFinishedEvent.class);
        DATE_TIME_FORMATTER = new DateTimeFormatterBuilder().appendPattern("yyyy-MM-dd-HHmmss").toFormatter(Locale.ROOT).withZone(ZoneId.systemDefault());
        INSTANCE = new JfrProfiler();
    }
}
