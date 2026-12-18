// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.rcon.thread;

import java.util.Locale;
import net.minecraft.util.RandomSource;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import com.mojang.logging.LogUtils;
import java.net.PortUnreachableException;
import java.net.SocketTimeoutException;
import java.util.Iterator;
import org.bukkit.plugin.Plugin;
import java.util.Collection;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.List;
import net.minecraft.server.dedicated.DedicatedServer;
import java.util.Collections;
import net.minecraft.util.Util;
import org.bukkit.Bukkit;
import com.destroystokyo.paper.event.server.GS4QueryEvent;
import net.minecraft.server.rcon.PktUtils;
import java.io.IOException;
import java.net.DatagramPacket;
import com.google.common.collect.Maps;
import java.net.UnknownHostException;
import java.net.InetAddress;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.rcon.NetworkDataOutputStream;
import java.net.SocketAddress;
import java.util.Map;
import java.net.DatagramSocket;
import org.slf4j.Logger;

public class QueryThreadGs4 extends GenericThread
{
    private static final Logger LOGGER;
    private static final String GAME_TYPE = "SMP";
    private static final String GAME_ID = "MINECRAFT";
    private static final long CHALLENGE_CHECK_INTERVAL = 30000L;
    private static final long RESPONSE_CACHE_TIME = 5000L;
    private long lastChallengeCheck;
    private final int port;
    private final int serverPort;
    private final int maxPlayers;
    private final String serverName;
    private final String worldName;
    private DatagramSocket socket;
    private final byte[] buffer;
    private String hostIp;
    private String serverIp;
    private final Map<SocketAddress, RequestChallenge> validChallenges;
    private final NetworkDataOutputStream rulesResponse;
    private long lastRulesResponse;
    private final ServerInterface serverInterface;
    
    private QueryThreadGs4(final ServerInterface serverInterface, final int port) {
        super("Query Listener");
        this.buffer = new byte[1460];
        this.serverInterface = serverInterface;
        this.port = port;
        this.serverIp = serverInterface.getServerIp();
        this.serverPort = serverInterface.getServerPort();
        this.serverName = serverInterface.getServerName();
        this.maxPlayers = serverInterface.getMaxPlayers();
        this.worldName = serverInterface.getLevelIdName();
        this.lastRulesResponse = 0L;
        this.hostIp = "0.0.0.0";
        if (!this.serverIp.isEmpty() && !this.hostIp.equals(this.serverIp)) {
            this.hostIp = this.serverIp;
        }
        else {
            this.serverIp = "0.0.0.0";
            try {
                final InetAddress localHost = InetAddress.getLocalHost();
                this.hostIp = localHost.getHostAddress();
            }
            catch (final UnknownHostException var4) {
                QueryThreadGs4.LOGGER.warn("Unable to determine local host IP, please set server-ip in server.properties", var4);
            }
        }
        this.rulesResponse = new NetworkDataOutputStream(1460);
        this.validChallenges = (Map<SocketAddress, RequestChallenge>)Maps.newHashMap();
    }
    
    public static QueryThreadGs4 create(final ServerInterface serverInterface) {
        final int i = serverInterface.getProperties().queryPort;
        if (0 < i && 65535 >= i) {
            final QueryThreadGs4 queryThreadGs4 = new QueryThreadGs4(serverInterface, i);
            return queryThreadGs4.start() ? queryThreadGs4 : null;
        }
        QueryThreadGs4.LOGGER.warn("Invalid query port {} found in server.properties (queries disabled)", (Object)i);
        return null;
    }
    
    private void sendTo(final byte[] data, final DatagramPacket requestPacket) throws IOException {
        this.socket.send(new DatagramPacket(data, data.length, requestPacket.getSocketAddress()));
    }
    
    private boolean processPacket(final DatagramPacket requestPacket) throws IOException {
        final byte[] data = requestPacket.getData();
        final int length = requestPacket.getLength();
        final SocketAddress socketAddress = requestPacket.getSocketAddress();
        QueryThreadGs4.LOGGER.debug("Packet len {} [{}]", (Object)length, socketAddress);
        if (3 <= length && -2 == data[0] && -3 == data[1]) {
            QueryThreadGs4.LOGGER.debug("Packet '{}' [{}]", PktUtils.toHexString(data[2]), socketAddress);
            switch (data[2]) {
                case 0: {
                    if (!this.validChallenge(requestPacket)) {
                        QueryThreadGs4.LOGGER.debug("Invalid challenge [{}]", socketAddress);
                        return false;
                    }
                    if (15 == length) {
                        this.sendTo(this.buildRuleResponse(requestPacket), requestPacket);
                        QueryThreadGs4.LOGGER.debug("Rules [{}]", socketAddress);
                        break;
                    }
                    final NetworkDataOutputStream networkDataOutputStream = new NetworkDataOutputStream(1460);
                    networkDataOutputStream.write(0);
                    networkDataOutputStream.writeBytes(this.getIdentBytes(requestPacket.getSocketAddress()));
                    final GS4QueryEvent.QueryType queryType = GS4QueryEvent.QueryType.BASIC;
                    GS4QueryEvent.QueryResponse queryResponse = GS4QueryEvent.QueryResponse.builder().motd(this.serverName).map(this.worldName).currentPlayers(this.serverInterface.getPlayerCount()).maxPlayers(this.maxPlayers).port(this.serverPort).hostname(this.hostIp).gameVersion(this.serverInterface.getServerVersion()).serverVersion(Bukkit.getServer().getName() + " on " + Bukkit.getServer().getBukkitVersion()).build();
                    final GS4QueryEvent queryEvent = new GS4QueryEvent(queryType, requestPacket.getAddress(), queryResponse);
                    queryEvent.callEvent();
                    queryResponse = queryEvent.getResponse();
                    networkDataOutputStream.writeString(queryResponse.getMotd());
                    networkDataOutputStream.writeString("SMP");
                    networkDataOutputStream.writeString(queryResponse.getMap());
                    networkDataOutputStream.writeString(Integer.toString(queryResponse.getCurrentPlayers()));
                    networkDataOutputStream.writeString(Integer.toString(queryResponse.getMaxPlayers()));
                    networkDataOutputStream.writeShort((short)queryResponse.getPort());
                    networkDataOutputStream.writeString(queryResponse.getHostname());
                    this.sendTo(networkDataOutputStream.toByteArray(), requestPacket);
                    QueryThreadGs4.LOGGER.debug("Status [{}]", socketAddress);
                    break;
                }
                case 9: {
                    this.sendChallenge(requestPacket);
                    QueryThreadGs4.LOGGER.debug("Challenge [{}]", socketAddress);
                    return true;
                }
            }
            return true;
        }
        QueryThreadGs4.LOGGER.debug("Invalid packet [{}]", socketAddress);
        return false;
    }
    
    private byte[] buildRuleResponse(final DatagramPacket requestPacket) throws IOException {
        final long millis = Util.getMillis();
        if (millis < this.lastRulesResponse + 5000L) {
            final byte[] bytes = this.rulesResponse.toByteArray();
            final byte[] identBytes = this.getIdentBytes(requestPacket.getSocketAddress());
            bytes[1] = identBytes[0];
            bytes[2] = identBytes[1];
            bytes[3] = identBytes[2];
            bytes[4] = identBytes[3];
            return bytes;
        }
        this.lastRulesResponse = millis;
        this.rulesResponse.reset();
        this.rulesResponse.write(0);
        this.rulesResponse.writeBytes(this.getIdentBytes(requestPacket.getSocketAddress()));
        this.rulesResponse.writeString("splitnum");
        this.rulesResponse.write(128);
        this.rulesResponse.write(0);
        List<GS4QueryEvent.QueryResponse.PluginInformation> plugins = Collections.emptyList();
        final Plugin[] bukkitPlugins;
        if (((DedicatedServer)this.serverInterface).server.getQueryPlugins() && (bukkitPlugins = Bukkit.getPluginManager().getPlugins()).length > 0) {
            plugins = Stream.of(bukkitPlugins).map(plugin -> GS4QueryEvent.QueryResponse.PluginInformation.of(plugin.getName(), plugin.getDescription().getVersion())).collect((Collector<? super Object, ?, List<GS4QueryEvent.QueryResponse.PluginInformation>>)Collectors.toList());
        }
        GS4QueryEvent.QueryResponse queryResponse = GS4QueryEvent.QueryResponse.builder().motd(this.serverName).map(this.worldName).currentPlayers(this.serverInterface.getPlayerCount()).maxPlayers(this.maxPlayers).port(this.serverPort).hostname(this.hostIp).plugins(plugins).players(this.serverInterface.getPlayerNames()).gameVersion(this.serverInterface.getServerVersion()).serverVersion(Bukkit.getServer().getName() + " on " + Bukkit.getServer().getBukkitVersion()).build();
        final GS4QueryEvent.QueryType queryType = GS4QueryEvent.QueryType.FULL;
        final GS4QueryEvent queryEvent = new GS4QueryEvent(queryType, requestPacket.getAddress(), queryResponse);
        queryEvent.callEvent();
        queryResponse = queryEvent.getResponse();
        this.rulesResponse.writeString("hostname");
        this.rulesResponse.writeString(queryResponse.getMotd());
        this.rulesResponse.writeString("gametype");
        this.rulesResponse.writeString("SMP");
        this.rulesResponse.writeString("game_id");
        this.rulesResponse.writeString("MINECRAFT");
        this.rulesResponse.writeString("version");
        this.rulesResponse.writeString(queryResponse.getGameVersion());
        this.rulesResponse.writeString("plugins");
        final StringBuilder pluginsString = new StringBuilder();
        pluginsString.append(queryResponse.getServerVersion());
        if (!queryResponse.getPlugins().isEmpty()) {
            pluginsString.append(": ");
            final Iterator<GS4QueryEvent.QueryResponse.PluginInformation> iter = queryResponse.getPlugins().iterator();
            while (iter.hasNext()) {
                final GS4QueryEvent.QueryResponse.PluginInformation info = iter.next();
                pluginsString.append(info.getName());
                if (info.getVersion() != null) {
                    pluginsString.append(' ').append(info.getVersion().replace(";", ","));
                }
                if (iter.hasNext()) {
                    pluginsString.append(';').append(' ');
                }
            }
        }
        this.rulesResponse.writeString(pluginsString.toString());
        this.rulesResponse.writeString("map");
        this.rulesResponse.writeString(queryResponse.getMap());
        this.rulesResponse.writeString("numplayers");
        this.rulesResponse.writeString(Integer.toString(queryResponse.getCurrentPlayers()));
        this.rulesResponse.writeString("maxplayers");
        this.rulesResponse.writeString(Integer.toString(queryResponse.getMaxPlayers()));
        this.rulesResponse.writeString("hostport");
        this.rulesResponse.writeString(Integer.toString(queryResponse.getPort()));
        this.rulesResponse.writeString("hostip");
        this.rulesResponse.writeString(queryResponse.getHostname());
        this.rulesResponse.write(0);
        this.rulesResponse.write(1);
        this.rulesResponse.writeString("player_");
        this.rulesResponse.write(0);
        final String[] array;
        final String[] playerNames = array = queryResponse.getPlayers().toArray(String[]::new);
        for (final String string : array) {
            this.rulesResponse.writeString(string);
        }
        this.rulesResponse.write(0);
        return this.rulesResponse.toByteArray();
    }
    
    private byte[] getIdentBytes(final SocketAddress address) {
        return this.validChallenges.get(address).getIdentBytes();
    }
    
    private Boolean validChallenge(final DatagramPacket requestPacket) {
        final SocketAddress socketAddress = requestPacket.getSocketAddress();
        if (!this.validChallenges.containsKey(socketAddress)) {
            return false;
        }
        final byte[] data = requestPacket.getData();
        return this.validChallenges.get(socketAddress).getChallenge() == PktUtils.intFromNetworkByteArray(data, 7, requestPacket.getLength());
    }
    
    private void sendChallenge(final DatagramPacket requestPacket) throws IOException {
        final RequestChallenge requestChallenge = new RequestChallenge(requestPacket);
        this.validChallenges.put(requestPacket.getSocketAddress(), requestChallenge);
        this.sendTo(requestChallenge.getChallengeBytes(), requestPacket);
    }
    
    private void pruneChallenges() {
        if (super.running) {
            final long millis = Util.getMillis();
            if (millis >= this.lastChallengeCheck + 30000L) {
                this.lastChallengeCheck = millis;
                this.validChallenges.values().removeIf(challenge -> challenge.before(millis));
            }
        }
    }
    
    @Override
    public void run() {
        QueryThreadGs4.LOGGER.info("Query running on {}:{}", this.serverIp, this.port);
        this.lastChallengeCheck = Util.getMillis();
        final DatagramPacket datagramPacket = new DatagramPacket(this.buffer, this.buffer.length);
        try {
            while (super.running) {
                try {
                    this.socket.receive(datagramPacket);
                    this.pruneChallenges();
                    this.processPacket(datagramPacket);
                }
                catch (final SocketTimeoutException var8) {
                    this.pruneChallenges();
                }
                catch (final PortUnreachableException ex) {}
                catch (final IOException var9) {
                    this.recoverSocketError(var9);
                }
            }
        }
        finally {
            QueryThreadGs4.LOGGER.debug("closeSocket: {}:{}", this.serverIp, this.port);
            this.socket.close();
        }
    }
    
    @Override
    public boolean start() {
        return super.running || (this.initSocket() && super.start());
    }
    
    private void recoverSocketError(final Exception exception) {
        if (super.running) {
            QueryThreadGs4.LOGGER.warn("Unexpected exception", exception);
            if (!this.initSocket()) {
                QueryThreadGs4.LOGGER.error("Failed to recover from exception, shutting down!");
                super.running = false;
            }
        }
    }
    
    private boolean initSocket() {
        try {
            (this.socket = new DatagramSocket(this.port, InetAddress.getByName(this.serverIp))).setSoTimeout(500);
            return true;
        }
        catch (final Exception var2) {
            QueryThreadGs4.LOGGER.warn("Unable to initialise query system on {}:{}", this.serverIp, this.port, var2);
            return false;
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    static class RequestChallenge
    {
        private final long time;
        private final int challenge;
        private final byte[] identBytes;
        private final byte[] challengeBytes;
        private final String ident;
        
        public RequestChallenge(final DatagramPacket datagramPacket) {
            this.time = new Date().getTime();
            final byte[] data = datagramPacket.getData();
            (this.identBytes = new byte[4])[0] = data[3];
            this.identBytes[1] = data[4];
            this.identBytes[2] = data[5];
            this.identBytes[3] = data[6];
            this.ident = new String(this.identBytes, StandardCharsets.UTF_8);
            this.challenge = RandomSource.create().nextInt(16777216);
            this.challengeBytes = String.format(Locale.ROOT, "\t%s%d\u0000", this.ident, this.challenge).getBytes(StandardCharsets.UTF_8);
        }
        
        public Boolean before(final long currentTime) {
            return this.time < currentTime;
        }
        
        public int getChallenge() {
            return this.challenge;
        }
        
        public byte[] getChallengeBytes() {
            return this.challengeBytes;
        }
        
        public byte[] getIdentBytes() {
            return this.identBytes;
        }
        
        public String getIdent() {
            return this.ident;
        }
    }
}
