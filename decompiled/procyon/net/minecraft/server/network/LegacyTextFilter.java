// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import net.minecraft.network.chat.FilterMask;
import com.google.gson.JsonArray;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.util.concurrent.Executor;
import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import com.google.gson.JsonObject;
import java.net.URI;
import net.minecraft.util.GsonHelper;
import java.util.concurrent.ExecutorService;
import java.net.URL;

public class LegacyTextFilter extends ServerTextFilter
{
    private static final String ENDPOINT = "v1/chat";
    final URL joinEndpoint;
    final JoinOrLeaveEncoder joinEncoder;
    final URL leaveEndpoint;
    final JoinOrLeaveEncoder leaveEncoder;
    private final String authKey;
    
    private LegacyTextFilter(final URL chatEndpoint, final MessageEncoder chatEncoder, final URL joinEndpoint, final JoinOrLeaveEncoder joinEncoder, final URL leaveEndpoint, final JoinOrLeaveEncoder leaveEncoder, final String authKey, final IgnoreStrategy chatIgnoreStrategy, final ExecutorService workerPool) {
        super(chatEndpoint, chatEncoder, chatIgnoreStrategy, workerPool);
        this.joinEndpoint = joinEndpoint;
        this.joinEncoder = joinEncoder;
        this.leaveEndpoint = leaveEndpoint;
        this.leaveEncoder = leaveEncoder;
        this.authKey = authKey;
    }
    
    public static ServerTextFilter createTextFilterFromConfig(final String config) {
        try {
            final JsonObject jsonObject = GsonHelper.parse(config);
            final URI uri = new URI(GsonHelper.getAsString(jsonObject, "apiServer"));
            final String asString = GsonHelper.getAsString(jsonObject, "apiKey");
            if (asString.isEmpty()) {
                throw new IllegalArgumentException("Missing API key");
            }
            final int asInt = GsonHelper.getAsInt(jsonObject, "ruleId", 1);
            final String asString2 = GsonHelper.getAsString(jsonObject, "serverId", "");
            final String asString3 = GsonHelper.getAsString(jsonObject, "roomId", "Java:Chat");
            final int asInt2 = GsonHelper.getAsInt(jsonObject, "hashesToDrop", -1);
            final int asInt3 = GsonHelper.getAsInt(jsonObject, "maxConcurrentRequests", 7);
            final JsonObject asJsonObject = GsonHelper.getAsJsonObject(jsonObject, "endpoints", null);
            final String endpointFromConfig = ServerTextFilter.getEndpointFromConfig(asJsonObject, "chat", "v1/chat");
            final boolean flag = endpointFromConfig.equals("v1/chat");
            final URL url = uri.resolve("/" + endpointFromConfig).toURL();
            final URL endpoint = ServerTextFilter.getEndpoint(uri, asJsonObject, "join", "v1/join");
            final URL endpoint2 = ServerTextFilter.getEndpoint(uri, asJsonObject, "leave", "v1/leave");
            final JoinOrLeaveEncoder joinOrLeaveEncoder = profile -> {
                final JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("server", asString1);
                jsonObject2.addProperty("room", asString2);
                jsonObject2.addProperty("user_id", profile.id().toString());
                jsonObject2.addProperty("user_display_name", profile.name());
                return jsonObject2;
            };
            MessageEncoder messageEncoder;
            if (flag) {
                messageEncoder = ((profile, message) -> {
                    final JsonObject jsonObject3 = new JsonObject();
                    jsonObject3.addProperty("rule", asInt);
                    jsonObject3.addProperty("server", asString1);
                    jsonObject3.addProperty("room", asString2);
                    jsonObject3.addProperty("player", profile.id().toString());
                    jsonObject3.addProperty("player_display_name", profile.name());
                    jsonObject3.addProperty("text", message);
                    jsonObject3.addProperty("language", "*");
                    return jsonObject3;
                });
            }
            else {
                final String string = String.valueOf(asInt);
                messageEncoder = ((profile, message) -> {
                    final JsonObject jsonObject4 = new JsonObject();
                    jsonObject4.addProperty("rule_id", string);
                    jsonObject4.addProperty("category", asString1);
                    jsonObject4.addProperty("subcategory", asString2);
                    jsonObject4.addProperty("user_id", profile.id().toString());
                    jsonObject4.addProperty("user_display_name", profile.name());
                    jsonObject4.addProperty("text", message);
                    jsonObject4.addProperty("language", "*");
                    return jsonObject4;
                });
            }
            final IgnoreStrategy ignoreStrategy = IgnoreStrategy.select(asInt2);
            final ExecutorService executorService = ServerTextFilter.createWorkerPool(asInt3);
            final String string2 = Base64.getEncoder().encodeToString(asString.getBytes(StandardCharsets.US_ASCII));
            return new LegacyTextFilter(url, messageEncoder, endpoint, joinOrLeaveEncoder, endpoint2, joinOrLeaveEncoder, string2, ignoreStrategy, executorService);
        }
        catch (final Exception var20) {
            ServerTextFilter.LOGGER.warn("Failed to parse chat filter config {}", config, var20);
            return null;
        }
    }
    
    @Override
    public TextFilter createContext(final GameProfile profile) {
        return new PlayerContext(profile) {
            @Override
            public void join() {
                LegacyTextFilter.this.processJoinOrLeave(super.profile, LegacyTextFilter.this.joinEndpoint, LegacyTextFilter.this.joinEncoder, super.streamExecutor);
            }
            
            @Override
            public void leave() {
                LegacyTextFilter.this.processJoinOrLeave(super.profile, LegacyTextFilter.this.leaveEndpoint, LegacyTextFilter.this.leaveEncoder, super.streamExecutor);
            }
        };
    }
    
    void processJoinOrLeave(final GameProfile profile, final URL endpoint, final JoinOrLeaveEncoder encoder, final Executor streamExecutor) {
        streamExecutor.execute(() -> {
            final JsonObject jsonObject = encoder.encode(profile);
            try {
                this.processRequest(jsonObject, endpoint);
            }
            catch (final Exception var6) {
                ServerTextFilter.LOGGER.warn("Failed to send join/leave packet to {} for player {}", endpoint, profile, var6);
            }
        });
    }
    
    private void processRequest(final JsonObject request, final URL endpoint) throws IOException {
        final HttpURLConnection httpUrlConnection = this.makeRequest(request, endpoint);
        try (final InputStream inputStream = httpUrlConnection.getInputStream()) {
            this.drainStream(inputStream);
        }
    }
    
    @Override
    protected void setAuthorizationProperty(final HttpURLConnection connection) {
        connection.setRequestProperty("Authorization", "Basic " + this.authKey);
    }
    
    @Override
    protected FilteredText filterText(final String text, final IgnoreStrategy ignoreStrategy, final JsonObject response) {
        final boolean asBoolean = GsonHelper.getAsBoolean(response, "response", false);
        if (asBoolean) {
            return FilteredText.passThrough(text);
        }
        final String asString = GsonHelper.getAsString(response, "hashed", null);
        if (asString == null) {
            return FilteredText.fullyFiltered(text);
        }
        final JsonArray asJsonArray = GsonHelper.getAsJsonArray(response, "hashes");
        final FilterMask filterMask = this.parseMask(text, asJsonArray, ignoreStrategy);
        return new FilteredText(text, filterMask);
    }
    
    @FunctionalInterface
    interface JoinOrLeaveEncoder
    {
        JsonObject encode(final GameProfile p0);
    }
}
