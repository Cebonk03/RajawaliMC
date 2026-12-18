// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import org.apache.logging.log4j.LogManager;
import com.mojang.logging.LogUtils;
import net.kyori.adventure.text.format.TextDecoration;
import com.google.gson.JsonArray;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import java.net.URL;
import java.io.IOException;
import com.google.gson.JsonSyntaxException;
import com.google.gson.JsonElement;
import java.util.stream.StreamSupport;
import java.util.function.Function;
import java.util.Objects;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.net.HttpURLConnection;
import java.net.URI;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.NamedTextColor;
import java.util.Optional;
import java.util.OptionalInt;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import com.google.gson.Gson;
import io.papermc.paper.ServerBuildInfo;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.slf4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import com.destroystokyo.paper.util.VersionFetcher;

@DefaultQualifier(NonNull.class)
public class PaperVersionFetcher implements VersionFetcher
{
    private static final Logger LOGGER;
    private static final ComponentLogger COMPONENT_LOGGER;
    private static final int DISTANCE_ERROR = -1;
    private static final int DISTANCE_UNKNOWN = -2;
    private static final String DOWNLOAD_PAGE = "https://papermc.io/downloads/paper";
    private static final String REPOSITORY = "PaperMC/Paper";
    private static final ServerBuildInfo BUILD_INFO;
    private static final String USER_AGENT;
    private static final Gson GSON;
    
    @Override
    public long getCacheTime() {
        return 720000L;
    }
    
    @Override
    public Component getVersionMessage() {
        Component updateMessage;
        if (PaperVersionFetcher.BUILD_INFO.buildNumber().isEmpty() && PaperVersionFetcher.BUILD_INFO.gitCommit().isEmpty()) {
            updateMessage = Component.text("You are running a development version without access to version information", TextColor.color(16732928));
        }
        else {
            updateMessage = getUpdateStatusMessage();
        }
        final Component history = this.getHistory();
        return (history != null) ? Component.textOfChildren(updateMessage, Component.newline(), history) : updateMessage;
    }
    
    public static void getUpdateStatusStartupMessage() {
        int distance = -1;
        final OptionalInt buildNumber = PaperVersionFetcher.BUILD_INFO.buildNumber();
        if (buildNumber.isEmpty() && PaperVersionFetcher.BUILD_INFO.gitCommit().isEmpty()) {
            PaperVersionFetcher.COMPONENT_LOGGER.warn(Component.text("*** You are running a development version without access to version information ***"));
        }
        else {
            final Optional<MinecraftVersionFetcher> apiResult = fetchMinecraftVersionList();
            if (buildNumber.isPresent()) {
                distance = fetchDistanceFromSiteApi(buildNumber.getAsInt());
            }
            else {
                final Optional<String> gitBranch = PaperVersionFetcher.BUILD_INFO.gitBranch();
                final Optional<String> gitCommit = PaperVersionFetcher.BUILD_INFO.gitCommit();
                if (gitBranch.isPresent() && gitCommit.isPresent()) {
                    distance = fetchDistanceFromGitHub(gitBranch.get(), gitCommit.get());
                }
            }
            switch (distance) {
                case -1: {
                    PaperVersionFetcher.COMPONENT_LOGGER.error(Component.text("*** Error obtaining version information! Cannot fetch version info ***"));
                    break;
                }
                case 0: {
                    apiResult.ifPresent(result -> {
                        PaperVersionFetcher.COMPONENT_LOGGER.warn(Component.text("*************************************************************************************"));
                        PaperVersionFetcher.COMPONENT_LOGGER.warn(Component.text("You are running the latest build for your Minecraft version (" + PaperVersionFetcher.BUILD_INFO.minecraftVersionId()));
                        PaperVersionFetcher.COMPONENT_LOGGER.warn(Component.text("However, you are " + result.distance() + " release(s) behind the latest stable release (" + result.latestVersion() + ")!"));
                        PaperVersionFetcher.COMPONENT_LOGGER.warn(Component.text("It is recommended that you update as soon as possible"));
                        PaperVersionFetcher.COMPONENT_LOGGER.warn(Component.text("https://papermc.io/downloads/paper"));
                        PaperVersionFetcher.COMPONENT_LOGGER.warn(Component.text("*************************************************************************************"));
                        return;
                    });
                    break;
                }
                case -2: {
                    PaperVersionFetcher.COMPONENT_LOGGER.warn(Component.text("*** You are running an unknown version! Cannot fetch version info ***"));
                    break;
                }
                default: {
                    if (apiResult.isPresent()) {
                        PaperVersionFetcher.COMPONENT_LOGGER.warn(Component.text("*** You are running an outdated version of Minecraft, which is " + apiResult.get().distance() + " release(s) and " + distance + " build(s) behind!"));
                        PaperVersionFetcher.COMPONENT_LOGGER.warn(Component.text("*** Please update to the latest stable version on https://papermc.io/downloads/paper ***"));
                        break;
                    }
                    PaperVersionFetcher.COMPONENT_LOGGER.info(Component.text("*** Currently you are " + distance + " build(s) behind ***"));
                    PaperVersionFetcher.COMPONENT_LOGGER.info(Component.text("*** It is highly recommended to download the latest build from https://papermc.io/downloads/paper ***"));
                    break;
                }
            }
        }
    }
    
    private static Component getUpdateStatusMessage() {
        int distance = -1;
        final OptionalInt buildNumber = PaperVersionFetcher.BUILD_INFO.buildNumber();
        if (buildNumber.isPresent()) {
            distance = fetchDistanceFromSiteApi(buildNumber.getAsInt());
        }
        else {
            final Optional<String> gitBranch = PaperVersionFetcher.BUILD_INFO.gitBranch();
            final Optional<String> gitCommit = PaperVersionFetcher.BUILD_INFO.gitCommit();
            if (gitBranch.isPresent() && gitCommit.isPresent()) {
                distance = fetchDistanceFromGitHub(gitBranch.get(), gitCommit.get());
            }
        }
        return switch (distance) {
            case -1 -> Component.text("Error obtaining version information", NamedTextColor.YELLOW);
            case 0 -> Component.text("You are running the latest version", NamedTextColor.GREEN);
            case -2 -> Component.text("Unknown version", NamedTextColor.YELLOW);
            default -> Component.text("You are " + distance + " version(s) behind", (TextColor)NamedTextColor.YELLOW).append(Component.newline()).append(Component.text("Download the new version at: ").append(Component.text("https://papermc.io/downloads/paper", NamedTextColor.GOLD).hoverEvent((HoverEventSource<?>)Component.text("Click to open", NamedTextColor.WHITE)).clickEvent(ClickEvent.openUrl("https://papermc.io/downloads/paper"))));
        };
    }
    
    private static Optional<MinecraftVersionFetcher> fetchMinecraftVersionList() {
        final String currentVersion = PaperVersionFetcher.BUILD_INFO.minecraftVersionId();
        try {
            final URL versionsUrl = URI.create("https://fill.papermc.io/v3/projects/paper").toURL();
            final HttpURLConnection connection = (HttpURLConnection)versionsUrl.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", PaperVersionFetcher.USER_AGENT);
            connection.setRequestProperty("Accept", "application/json");
            try {
                final BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                try {
                    final JsonObject json = PaperVersionFetcher.GSON.fromJson(reader, JsonObject.class);
                    final JsonObject versions = json.getAsJsonObject("versions");
                    final Stream<Object> stream = versions.keySet().stream();
                    final JsonObject obj = versions;
                    Objects.requireNonNull(obj);
                    final List<String> versionList = stream.map((Function<? super Object, ?>)obj::getAsJsonArray).flatMap(array -> StreamSupport.stream(array.spliterator(), false)).map((Function<? super Object, ?>)JsonElement::getAsString).toList();
                    for (String latestVersion : versionList) {
                        if (latestVersion.equals(currentVersion)) {
                            final Optional<Object> empty = Optional.empty();
                            reader.close();
                            return (Optional<MinecraftVersionFetcher>)empty;
                        }
                        try {
                            final URL buildsUrl = URI.create("https://fill.papermc.io/v3/projects/paper/versions/" + latestVersion + "/builds/latest").toURL();
                            final HttpURLConnection connection2 = (HttpURLConnection)buildsUrl.openConnection();
                            connection2.setConnectTimeout(5000);
                            connection2.setReadTimeout(5000);
                            connection2.setRequestProperty("User-Agent", PaperVersionFetcher.USER_AGENT);
                            connection2.setRequestProperty("Accept", "application/json");
                            try (final BufferedReader buildReader = new BufferedReader(new InputStreamReader(connection2.getInputStream(), StandardCharsets.UTF_8))) {
                                final JsonObject buildJson = PaperVersionFetcher.GSON.fromJson(buildReader, JsonObject.class);
                                if ("STABLE".equals(buildJson.get("channel").getAsString())) {
                                    final int currentIndex = versionList.indexOf(currentVersion);
                                    final int latestIndex = versionList.indexOf(latestVersion);
                                    final int distance = currentIndex - latestIndex;
                                    final Optional<MinecraftVersionFetcher> of = Optional.of(new MinecraftVersionFetcher(latestVersion, distance));
                                    buildReader.close();
                                    reader.close();
                                    return of;
                                }
                            }
                            catch (final JsonSyntaxException ex) {
                                PaperVersionFetcher.LOGGER.error("Error parsing json from Paper's downloads API", ex);
                            }
                        }
                        catch (final IOException e) {
                            PaperVersionFetcher.LOGGER.error("Error while parsing latest build", e);
                        }
                    }
                    reader.close();
                }
                catch (final Throwable t2) {
                    try {
                        reader.close();
                    }
                    catch (final Throwable exception2) {
                        t2.addSuppressed(exception2);
                    }
                    throw t2;
                }
            }
            catch (final JsonSyntaxException ex2) {
                PaperVersionFetcher.LOGGER.error("Error parsing json from Paper's downloads API", ex2);
            }
        }
        catch (final IOException e2) {
            PaperVersionFetcher.LOGGER.error("Error while parsing version list", e2);
        }
        return Optional.empty();
    }
    
    private static int fetchDistanceFromSiteApi(final int jenkinsBuild) {
        try {
            final URL buildsUrl = URI.create("https://fill.papermc.io/v3/projects/paper/versions/" + PaperVersionFetcher.BUILD_INFO.minecraftVersionId() + "/builds").toURL();
            final HttpURLConnection connection = (HttpURLConnection)buildsUrl.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", PaperVersionFetcher.USER_AGENT);
            connection.setRequestProperty("Accept", "application/json");
            try (final BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                final JsonArray builds = PaperVersionFetcher.GSON.fromJson(reader, JsonArray.class);
                final int latest = StreamSupport.stream(builds.spliterator(), false).mapToInt(build -> build.getAsJsonObject().get("id").getAsInt()).max().orElseThrow();
                return Math.max(latest - jenkinsBuild, 0);
            }
            catch (final JsonSyntaxException ex) {
                PaperVersionFetcher.LOGGER.error("Error parsing json from Paper's downloads API", ex);
                return -1;
            }
        }
        catch (final IOException e) {
            PaperVersionFetcher.LOGGER.error("Error while parsing version", e);
            return -1;
        }
    }
    
    private static int fetchDistanceFromGitHub(final String branch, final String hash) {
        try {
            final HttpURLConnection connection = (HttpURLConnection)URI.create("https://api.github.com/repos/%s/compare/%s...%s".formatted("PaperMC/Paper", branch, hash)).toURL().openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", PaperVersionFetcher.USER_AGENT);
            connection.connect();
            if (connection.getResponseCode() == 404) {
                return -2;
            }
            try (final BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                final JsonObject obj = PaperVersionFetcher.GSON.fromJson(reader, JsonObject.class);
                final String asString;
                final String status = asString = obj.get("status").getAsString();
                return switch (asString) {
                    case "identical" -> 0;
                    case "behind" -> obj.get("behind_by").getAsInt();
                    default -> -1;
                };
            }
            catch (final JsonSyntaxException | NumberFormatException e) {
                PaperVersionFetcher.LOGGER.error("Error parsing json from GitHub's API", e);
                return -1;
            }
        }
        catch (final IOException e2) {
            PaperVersionFetcher.LOGGER.error("Error while parsing version", e2);
            return -1;
        }
    }
    
    private Component getHistory() {
        final VersionHistoryManager.VersionData data = VersionHistoryManager.INSTANCE.getVersionData();
        if (data == null) {
            return null;
        }
        final String oldVersion = data.getOldVersion();
        if (oldVersion == null) {
            return null;
        }
        return Component.text("Previous version: " + oldVersion, (TextColor)NamedTextColor.GRAY, TextDecoration.ITALIC);
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
        COMPONENT_LOGGER = ComponentLogger.logger(LogManager.getRootLogger().getName());
        BUILD_INFO = ServerBuildInfo.buildInfo();
        USER_AGENT = PaperVersionFetcher.BUILD_INFO.brandName() + "/" + PaperVersionFetcher.BUILD_INFO.asString(ServerBuildInfo.StringRepresentation.VERSION_SIMPLE) + " (https://papermc.io)";
        GSON = new Gson();
    }
    
    record MinecraftVersionFetcher(String latestVersion, int distance) {}
}
