/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.rcon.thread;

import com.destroystokyo.paper.event.server.GS4QueryEvent;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.PortUnreachableException;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.rcon.NetworkDataOutputStream;
import net.minecraft.server.rcon.PktUtils;
import net.minecraft.server.rcon.thread.GenericThread;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class QueryThreadGs4
extends GenericThread {
    private static final Logger LOGGER = LogUtils.getLogger();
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
    private final byte[] buffer = new byte[1460];
    private String hostIp;
    private String serverIp;
    private final Map<SocketAddress, RequestChallenge> validChallenges;
    private final NetworkDataOutputStream rulesResponse;
    private long lastRulesResponse;
    private final ServerInterface serverInterface;
    private static transient /* synthetic */ String JaYTOhKJfE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private QueryThreadGs4(ServerInterface serverInterface, int port) {
        super("Query Listener");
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
        } else {
            this.serverIp = "0.0.0.0";
            try {
                InetAddress localHost = InetAddress.getLocalHost();
                this.hostIp = localHost.getHostAddress();
            }
            catch (UnknownHostException var4) {
                LOGGER.warn("Unable to determine local host IP, please set server-ip in server.properties", var4);
            }
        }
        this.rulesResponse = new NetworkDataOutputStream(1460);
        this.validChallenges = Maps.newHashMap();
    }

    public static @Nullable QueryThreadGs4 create(ServerInterface serverInterface) {
        int i = serverInterface.getProperties().queryPort;
        if (0 < i && 65535 >= i) {
            QueryThreadGs4 queryThreadGs4 = new QueryThreadGs4(serverInterface, i);
            return !queryThreadGs4.start() ? null : queryThreadGs4;
        }
        LOGGER.warn("Invalid query port {} found in server.properties (queries disabled)", (Object)i);
        return null;
    }

    private void sendTo(byte[] data, DatagramPacket requestPacket) throws IOException {
        this.socket.send(new DatagramPacket(data, data.length, requestPacket.getSocketAddress()));
    }

    private boolean processPacket(DatagramPacket requestPacket) throws IOException {
        byte[] data = requestPacket.getData();
        int length = requestPacket.getLength();
        SocketAddress socketAddress = requestPacket.getSocketAddress();
        LOGGER.debug("Packet len {} [{}]", (Object)length, (Object)socketAddress);
        if (3 <= length && -2 == data[0] && -3 == data[1]) {
            LOGGER.debug("Packet '{}' [{}]", (Object)PktUtils.toHexString(data[2]), (Object)socketAddress);
            switch (data[2]) {
                case 0: {
                    if (!this.validChallenge(requestPacket).booleanValue()) {
                        LOGGER.debug("Invalid challenge [{}]", (Object)socketAddress);
                        return false;
                    }
                    if (15 == length) {
                        this.sendTo(this.buildRuleResponse(requestPacket), requestPacket);
                        LOGGER.debug("Rules [{}]", (Object)socketAddress);
                    } else {
                        NetworkDataOutputStream networkDataOutputStream = new NetworkDataOutputStream(1460);
                        networkDataOutputStream.write(0);
                        networkDataOutputStream.writeBytes(this.getIdentBytes(requestPacket.getSocketAddress()));
                        GS4QueryEvent.QueryType queryType = GS4QueryEvent.QueryType.BASIC;
                        GS4QueryEvent.QueryResponse queryResponse = GS4QueryEvent.QueryResponse.builder().motd(this.serverName).map(this.worldName).currentPlayers(this.serverInterface.getPlayerCount()).maxPlayers(this.maxPlayers).port(this.serverPort).hostname(this.hostIp).gameVersion(this.serverInterface.getServerVersion()).serverVersion(Bukkit.getServer().getName() + " on " + Bukkit.getServer().getBukkitVersion()).build();
                        GS4QueryEvent queryEvent = new GS4QueryEvent(queryType, requestPacket.getAddress(), queryResponse);
                        queryEvent.callEvent();
                        queryResponse = queryEvent.getResponse();
                        networkDataOutputStream.writeString(queryResponse.getMotd());
                        networkDataOutputStream.writeString(GAME_TYPE);
                        networkDataOutputStream.writeString(queryResponse.getMap());
                        networkDataOutputStream.writeString(Integer.toString(queryResponse.getCurrentPlayers()));
                        networkDataOutputStream.writeString(Integer.toString(queryResponse.getMaxPlayers()));
                        networkDataOutputStream.writeShort((short)queryResponse.getPort());
                        networkDataOutputStream.writeString(queryResponse.getHostname());
                        this.sendTo(networkDataOutputStream.toByteArray(), requestPacket);
                        LOGGER.debug("Status [{}]", (Object)socketAddress);
                    }
                }
                default: {
                    return true;
                }
                case 9: 
            }
            this.sendChallenge(requestPacket);
            LOGGER.debug("Challenge [{}]", (Object)socketAddress);
            return true;
        }
        LOGGER.debug("Invalid packet [{}]", (Object)socketAddress);
        return false;
    }

    private byte[] buildRuleResponse(DatagramPacket requestPacket) throws IOException {
        String[] playerNames;
        Plugin[] bukkitPlugins;
        long millis = Util.getMillis();
        if (millis < this.lastRulesResponse + 5000L) {
            byte[] bytes = this.rulesResponse.toByteArray();
            byte[] identBytes = this.getIdentBytes(requestPacket.getSocketAddress());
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
        if (((DedicatedServer)this.serverInterface).server.getQueryPlugins() && (bukkitPlugins = Bukkit.getPluginManager().getPlugins()).length > 0) {
            plugins = Stream.of(bukkitPlugins).map(plugin -> GS4QueryEvent.QueryResponse.PluginInformation.of(plugin.getName(), plugin.getDescription().getVersion())).collect(Collectors.toList());
        }
        GS4QueryEvent.QueryResponse queryResponse = GS4QueryEvent.QueryResponse.builder().motd(this.serverName).map(this.worldName).currentPlayers(this.serverInterface.getPlayerCount()).maxPlayers(this.maxPlayers).port(this.serverPort).hostname(this.hostIp).plugins(plugins).players(this.serverInterface.getPlayerNames()).gameVersion(this.serverInterface.getServerVersion()).serverVersion(Bukkit.getServer().getName() + " on " + Bukkit.getServer().getBukkitVersion()).build();
        GS4QueryEvent.QueryType queryType = GS4QueryEvent.QueryType.FULL;
        GS4QueryEvent queryEvent = new GS4QueryEvent(queryType, requestPacket.getAddress(), queryResponse);
        queryEvent.callEvent();
        queryResponse = queryEvent.getResponse();
        this.rulesResponse.writeString("hostname");
        this.rulesResponse.writeString(queryResponse.getMotd());
        this.rulesResponse.writeString("gametype");
        this.rulesResponse.writeString(GAME_TYPE);
        this.rulesResponse.writeString("game_id");
        this.rulesResponse.writeString(GAME_ID);
        this.rulesResponse.writeString("version");
        this.rulesResponse.writeString(queryResponse.getGameVersion());
        this.rulesResponse.writeString("plugins");
        StringBuilder pluginsString = new StringBuilder();
        pluginsString.append(queryResponse.getServerVersion());
        if (!queryResponse.getPlugins().isEmpty()) {
            pluginsString.append(": ");
            Iterator<GS4QueryEvent.QueryResponse.PluginInformation> iter = queryResponse.getPlugins().iterator();
            while (iter.hasNext()) {
                GS4QueryEvent.QueryResponse.PluginInformation info = iter.next();
                pluginsString.append(info.getName());
                if (info.getVersion() != null) {
                    pluginsString.append(' ').append(info.getVersion().replace(";", ","));
                }
                if (!iter.hasNext()) continue;
                pluginsString.append(';').append(' ');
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
        for (String string : playerNames = (String[])queryResponse.getPlayers().toArray(String[]::new)) {
            this.rulesResponse.writeString(string);
        }
        this.rulesResponse.write(0);
        return this.rulesResponse.toByteArray();
    }

    private byte[] getIdentBytes(SocketAddress address) {
        return this.validChallenges.get(address).getIdentBytes();
    }

    private Boolean validChallenge(DatagramPacket requestPacket) {
        SocketAddress socketAddress = requestPacket.getSocketAddress();
        if (!this.validChallenges.containsKey(socketAddress)) {
            return false;
        }
        byte[] data = requestPacket.getData();
        return this.validChallenges.get(socketAddress).getChallenge() == PktUtils.intFromNetworkByteArray(data, 7, requestPacket.getLength());
    }

    private void sendChallenge(DatagramPacket requestPacket) throws IOException {
        RequestChallenge requestChallenge = new RequestChallenge(requestPacket);
        this.validChallenges.put(requestPacket.getSocketAddress(), requestChallenge);
        this.sendTo(requestChallenge.getChallengeBytes(), requestPacket);
    }

    private void pruneChallenges() {
        long millis;
        if (this.running && (millis = Util.getMillis()) >= this.lastChallengeCheck + 30000L) {
            this.lastChallengeCheck = millis;
            this.validChallenges.values().removeIf(challenge -> challenge.before(millis));
        }
    }

    @Override
    public void run() {
        LOGGER.info("Query running on {}:{}", (Object)this.serverIp, (Object)this.port);
        this.lastChallengeCheck = Util.getMillis();
        DatagramPacket datagramPacket = new DatagramPacket(this.buffer, this.buffer.length);
        try {
            while (this.running) {
                try {
                    this.socket.receive(datagramPacket);
                    this.pruneChallenges();
                    this.processPacket(datagramPacket);
                }
                catch (SocketTimeoutException var8) {
                    this.pruneChallenges();
                }
                catch (PortUnreachableException var8) {
                }
                catch (IOException var10) {
                    this.recoverSocketError(var10);
                }
            }
        }
        finally {
            LOGGER.debug("closeSocket: {}:{}", (Object)this.serverIp, (Object)this.port);
            this.socket.close();
        }
    }

    @Override
    public boolean start() {
        return this.running || this.initSocket() && super.start();
    }

    private void recoverSocketError(Exception exception) {
        if (this.running) {
            LOGGER.warn("Unexpected exception", exception);
            if (!this.initSocket()) {
                LOGGER.error("Failed to recover from exception, shutting down!");
                this.running = false;
            }
        }
    }

    private boolean initSocket() {
        try {
            this.socket = new DatagramSocket(this.port, InetAddress.getByName(this.serverIp));
            this.socket.setSoTimeout(500);
            return true;
        }
        catch (Exception var2) {
            LOGGER.warn("Unable to initialise query system on {}:{}", this.serverIp, this.port, var2);
            return false;
        }
    }

    static class RequestChallenge {
        private final long time = new Date().getTime();
        private final int challenge;
        private final byte[] identBytes;
        private final byte[] challengeBytes;
        private final String ident;
        private static transient /* synthetic */ String XGPwPXtblT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public RequestChallenge(DatagramPacket datagramPacket) {
            byte[] data = datagramPacket.getData();
            this.identBytes = new byte[4];
            this.identBytes[0] = data[3];
            this.identBytes[1] = data[4];
            this.identBytes[2] = data[5];
            this.identBytes[3] = data[6];
            this.ident = new String(this.identBytes, StandardCharsets.UTF_8);
            this.challenge = RandomSource.create().nextInt(0x1000000);
            this.challengeBytes = String.format(Locale.ROOT, "\t%s%d\u0000", this.ident, this.challenge).getBytes(StandardCharsets.UTF_8);
        }

        public Boolean before(long currentTime) {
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

