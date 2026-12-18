// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import com.mojang.authlib.GameProfile;
import java.util.Iterator;
import com.google.gson.JsonElement;
import java.net.HttpURLConnection;
import com.microsoft.aad.msal4j.IAuthenticationResult;
import com.microsoft.aad.msal4j.IClientCertificate;
import java.io.InputStream;
import com.google.gson.JsonArray;
import java.util.Locale;
import com.microsoft.aad.msal4j.IClientCredential;
import com.microsoft.aad.msal4j.ClientCredentialFactory;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import com.google.gson.JsonObject;
import java.net.MalformedURLException;
import java.util.HashSet;
import java.net.URI;
import net.minecraft.util.GsonHelper;
import java.util.concurrent.ExecutorService;
import java.net.URL;
import java.util.Set;
import com.microsoft.aad.msal4j.ClientCredentialParameters;
import com.microsoft.aad.msal4j.ConfidentialClientApplication;

public class PlayerSafetyServiceTextFilter extends ServerTextFilter
{
    private final ConfidentialClientApplication client;
    private final ClientCredentialParameters clientParameters;
    private final Set<String> fullyFilteredEvents;
    private final int connectionReadTimeoutMs;
    
    private PlayerSafetyServiceTextFilter(final URL chatEndpoint, final MessageEncoder chatEncoder, final IgnoreStrategy chatIgnoreStrategy, final ExecutorService workerPool, final ConfidentialClientApplication client, final ClientCredentialParameters clientParameters, final Set<String> fullyFilteredEvents, final int connectionReadTimeoutMs) {
        super(chatEndpoint, chatEncoder, chatIgnoreStrategy, workerPool);
        this.client = client;
        this.clientParameters = clientParameters;
        this.fullyFilteredEvents = fullyFilteredEvents;
        this.connectionReadTimeoutMs = connectionReadTimeoutMs;
    }
    
    public static ServerTextFilter createTextFilterFromConfig(final String config) {
        final JsonObject jsonObject = GsonHelper.parse(config);
        final URI uri = URI.create(GsonHelper.getAsString(jsonObject, "apiServer"));
        final String asString = GsonHelper.getAsString(jsonObject, "apiPath");
        final String asString2 = GsonHelper.getAsString(jsonObject, "scope");
        final String asString3 = GsonHelper.getAsString(jsonObject, "serverId", "");
        final String asString4 = GsonHelper.getAsString(jsonObject, "applicationId");
        final String asString5 = GsonHelper.getAsString(jsonObject, "tenantId");
        final String asString6 = GsonHelper.getAsString(jsonObject, "roomId", "Java:Chat");
        final String asString7 = GsonHelper.getAsString(jsonObject, "certificatePath");
        final String asString8 = GsonHelper.getAsString(jsonObject, "certificatePassword", "");
        final int asInt = GsonHelper.getAsInt(jsonObject, "hashesToDrop", -1);
        final int asInt2 = GsonHelper.getAsInt(jsonObject, "maxConcurrentRequests", 7);
        final JsonArray asJsonArray = GsonHelper.getAsJsonArray(jsonObject, "fullyFilteredEvents");
        final Set<String> set = new HashSet<String>();
        asJsonArray.forEach(jsonElement -> set.add(GsonHelper.convertToString(jsonElement, "filteredEvent")));
        final int asInt3 = GsonHelper.getAsInt(jsonObject, "connectionReadTimeoutMs", 2000);
        URL url;
        try {
            url = uri.resolve(asString).toURL();
        }
        catch (final MalformedURLException var26) {
            throw new RuntimeException(var26);
        }
        final MessageEncoder messageEncoder = (profile, message) -> {
            final JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("userId", profile.id().toString());
            jsonObject2.addProperty("userDisplayName", profile.name());
            jsonObject2.addProperty("server", asString2);
            jsonObject2.addProperty("room", asString5);
            jsonObject2.addProperty("area", "JavaChatRealms");
            jsonObject2.addProperty("data", message);
            jsonObject2.addProperty("language", "*");
            return jsonObject2;
        };
        final IgnoreStrategy ignoreStrategy = IgnoreStrategy.select(asInt);
        final ExecutorService executorService = ServerTextFilter.createWorkerPool(asInt2);
        IClientCertificate iClientCertificate;
        try (final InputStream inputStream = Files.newInputStream(Path.of(asString7, new String[0]), new OpenOption[0])) {
            iClientCertificate = ClientCredentialFactory.createFromCertificate(inputStream, asString8);
        }
        catch (final Exception var27) {
            ServerTextFilter.LOGGER.warn("Failed to open certificate file");
            return null;
        }
        ConfidentialClientApplication confidentialClientApplication;
        try {
            confidentialClientApplication = ((ConfidentialClientApplication.Builder)((ConfidentialClientApplication.Builder)ConfidentialClientApplication.builder(asString4, (IClientCredential)iClientCertificate).sendX5c(true).executorService(executorService)).authority(String.format(Locale.ROOT, "https://login.microsoftonline.com/%s/", asString5))).build();
        }
        catch (final Exception var28) {
            ServerTextFilter.LOGGER.warn("Failed to create confidential client application");
            return null;
        }
        final ClientCredentialParameters clientCredentialParameters = ClientCredentialParameters.builder((Set)Set.of(asString2)).build();
        return new PlayerSafetyServiceTextFilter(url, messageEncoder, ignoreStrategy, executorService, confidentialClientApplication, clientCredentialParameters, set, asInt3);
    }
    
    private IAuthenticationResult aquireIAuthenticationResult() {
        return this.client.acquireToken(this.clientParameters).join();
    }
    
    @Override
    protected void setAuthorizationProperty(final HttpURLConnection connection) {
        final IAuthenticationResult iAuthenticationResult = this.aquireIAuthenticationResult();
        connection.setRequestProperty("Authorization", "Bearer " + iAuthenticationResult.accessToken());
    }
    
    @Override
    protected FilteredText filterText(final String text, final IgnoreStrategy ignoreStrategy, final JsonObject response) {
        final JsonObject asJsonObject = GsonHelper.getAsJsonObject(response, "result", null);
        if (asJsonObject == null) {
            return FilteredText.fullyFiltered(text);
        }
        final boolean asBoolean = GsonHelper.getAsBoolean(asJsonObject, "filtered", true);
        if (!asBoolean) {
            return FilteredText.passThrough(text);
        }
        for (final JsonElement jsonElement : GsonHelper.getAsJsonArray(asJsonObject, "events", new JsonArray())) {
            final JsonObject asJsonObject2 = jsonElement.getAsJsonObject();
            final String asString = GsonHelper.getAsString(asJsonObject2, "id", "");
            if (this.fullyFilteredEvents.contains(asString)) {
                return FilteredText.fullyFiltered(text);
            }
        }
        final JsonArray asJsonArray1 = GsonHelper.getAsJsonArray(asJsonObject, "redactedTextIndex", new JsonArray());
        return new FilteredText(text, this.parseMask(text, asJsonArray1, ignoreStrategy));
    }
    
    @Override
    protected int connectionReadTimeout() {
        return this.connectionReadTimeoutMs;
    }
}
