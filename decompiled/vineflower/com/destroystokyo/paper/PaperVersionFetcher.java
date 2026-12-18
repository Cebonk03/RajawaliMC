package com.destroystokyo.paper;

import com.destroystokyo.paper.util.VersionFetcher;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.logging.LogUtils;
import io.papermc.paper.ServerBuildInfo;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.StreamSupport;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.apache.logging.log4j.LogManager;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.slf4j.Logger;

@DefaultQualifier(NonNull.class)
public class PaperVersionFetcher implements VersionFetcher {
   private static final Logger LOGGER = LogUtils.getClassLogger();
   private static final ComponentLogger COMPONENT_LOGGER = ComponentLogger.logger(LogManager.getRootLogger().getName());
   private static final int DISTANCE_ERROR = -1;
   private static final int DISTANCE_UNKNOWN = -2;
   private static final String DOWNLOAD_PAGE = "https://papermc.io/downloads/paper";
   private static final String REPOSITORY = "PaperMC/Paper";
   private static final ServerBuildInfo BUILD_INFO = ServerBuildInfo.buildInfo();
   private static final String USER_AGENT = BUILD_INFO.brandName()
      + "/"
      + BUILD_INFO.asString(ServerBuildInfo.StringRepresentation.VERSION_SIMPLE)
      + " (https://papermc.io)";
   private static final Gson GSON = new Gson();

   @Override
   public long getCacheTime() {
      return 720000L;
   }

   @Override
   public Component getVersionMessage() {
      Component updateMessage;
      if (BUILD_INFO.buildNumber().isEmpty() && BUILD_INFO.gitCommit().isEmpty()) {
         updateMessage = Component.text("You are running a development version without access to version information", TextColor.color(16732928));
      } else {
         updateMessage = getUpdateStatusMessage();
      }

      Component history = this.getHistory();
      return history != null ? Component.textOfChildren(updateMessage, Component.newline(), history) : updateMessage;
   }

   public static void getUpdateStatusStartupMessage() {
      int distance = -1;
      OptionalInt buildNumber = BUILD_INFO.buildNumber();
      if (buildNumber.isEmpty() && BUILD_INFO.gitCommit().isEmpty()) {
         COMPONENT_LOGGER.warn(Component.text("*** You are running a development version without access to version information ***"));
      } else {
         Optional<PaperVersionFetcher.MinecraftVersionFetcher> apiResult = fetchMinecraftVersionList();
         if (buildNumber.isPresent()) {
            distance = fetchDistanceFromSiteApi(buildNumber.getAsInt());
         } else {
            Optional<String> gitBranch = BUILD_INFO.gitBranch();
            Optional<String> gitCommit = BUILD_INFO.gitCommit();
            if (gitBranch.isPresent() && gitCommit.isPresent()) {
               distance = fetchDistanceFromGitHub(gitBranch.get(), gitCommit.get());
            }
         }

         switch (distance) {
            case -2:
               COMPONENT_LOGGER.warn(Component.text("*** You are running an unknown version! Cannot fetch version info ***"));
               break;
            case -1:
               COMPONENT_LOGGER.error(Component.text("*** Error obtaining version information! Cannot fetch version info ***"));
               break;
            case 0:
               apiResult.ifPresent(
                  result -> {
                     COMPONENT_LOGGER.warn(Component.text("*************************************************************************************"));
                     COMPONENT_LOGGER.warn(
                        Component.text("You are running the latest build for your Minecraft version (" + BUILD_INFO.minecraftVersionId() + ")")
                     );
                     COMPONENT_LOGGER.warn(
                        Component.text(
                           "However, you are " + result.distance() + " release(s) behind the latest stable release (" + result.latestVersion() + ")!"
                        )
                     );
                     COMPONENT_LOGGER.warn(Component.text("It is recommended that you update as soon as possible"));
                     COMPONENT_LOGGER.warn(Component.text("https://papermc.io/downloads/paper"));
                     COMPONENT_LOGGER.warn(Component.text("*************************************************************************************"));
                  }
               );
               break;
            default:
               if (apiResult.isPresent()) {
                  COMPONENT_LOGGER.warn(
                     Component.text(
                        "*** You are running an outdated version of Minecraft, which is "
                           + apiResult.get().distance()
                           + " release(s) and "
                           + distance
                           + " build(s) behind!"
                     )
                  );
                  COMPONENT_LOGGER.warn(Component.text("*** Please update to the latest stable version on https://papermc.io/downloads/paper ***"));
               } else {
                  COMPONENT_LOGGER.info(Component.text("*** Currently you are " + distance + " build(s) behind ***"));
                  COMPONENT_LOGGER.info(Component.text("*** It is highly recommended to download the latest build from https://papermc.io/downloads/paper ***"));
               }
         }
      }
   }

   private static Component getUpdateStatusMessage() {
      int distance = -1;
      OptionalInt buildNumber = BUILD_INFO.buildNumber();
      if (buildNumber.isPresent()) {
         distance = fetchDistanceFromSiteApi(buildNumber.getAsInt());
      } else {
         Optional<String> gitBranch = BUILD_INFO.gitBranch();
         Optional<String> gitCommit = BUILD_INFO.gitCommit();
         if (gitBranch.isPresent() && gitCommit.isPresent()) {
            distance = fetchDistanceFromGitHub(gitBranch.get(), gitCommit.get());
         }
      }
      return switch (distance) {
         case -2 -> Component.text("Unknown version", NamedTextColor.YELLOW);
         case -1 -> Component.text("Error obtaining version information", NamedTextColor.YELLOW);
         case 0 -> Component.text("You are running the latest version", NamedTextColor.GREEN);
         default -> (TextComponent)((TextComponent)Component.text("You are " + distance + " version(s) behind", NamedTextColor.YELLOW)
               .append(Component.newline()))
            .append(
               Component.text("Download the new version at: ")
                  .append(
                     ((TextComponent)Component.text("https://papermc.io/downloads/paper", NamedTextColor.GOLD)
                           .hoverEvent(Component.text("Click to open", NamedTextColor.WHITE)))
                        .clickEvent(ClickEvent.openUrl("https://papermc.io/downloads/paper"))
                  )
            );
      };
   }

   private static Optional<PaperVersionFetcher.MinecraftVersionFetcher> fetchMinecraftVersionList() {
      String currentVersion = BUILD_INFO.minecraftVersionId();

      try {
         URL versionsUrl = URI.create("https://fill.papermc.io/v3/projects/paper").toURL();
         HttpURLConnection connection = (HttpURLConnection)versionsUrl.openConnection();
         connection.setConnectTimeout(5000);
         connection.setReadTimeout(5000);
         connection.setRequestProperty("User-Agent", USER_AGENT);
         connection.setRequestProperty("Accept", "application/json");

         try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            JsonObject versions = json.getAsJsonObject("versions");
            List<String> versionList = versions.keySet()
               .stream()
               .map(versions::getAsJsonArray)
               .flatMap(array -> StreamSupport.stream(array.spliterator(), false))
               .map(JsonElement::getAsString)
               .toList();

            for (String latestVersion : versionList) {
               if (latestVersion.equals(currentVersion)) {
                  return Optional.empty();
               }

               try {
                  URL buildsUrl = URI.create("https://fill.papermc.io/v3/projects/paper/versions/" + latestVersion + "/builds/latest").toURL();
                  HttpURLConnection connection2 = (HttpURLConnection)buildsUrl.openConnection();
                  connection2.setConnectTimeout(5000);
                  connection2.setReadTimeout(5000);
                  connection2.setRequestProperty("User-Agent", USER_AGENT);
                  connection2.setRequestProperty("Accept", "application/json");

                  try (BufferedReader buildReader = new BufferedReader(new InputStreamReader(connection2.getInputStream(), StandardCharsets.UTF_8))) {
                     JsonObject buildJson = GSON.fromJson(buildReader, JsonObject.class);
                     if ("STABLE".equals(buildJson.get("channel").getAsString())) {
                        int currentIndex = versionList.indexOf(currentVersion);
                        int latestIndex = versionList.indexOf(latestVersion);
                        int distance = currentIndex - latestIndex;
                        return Optional.of(new PaperVersionFetcher.MinecraftVersionFetcher(latestVersion, distance));
                     }
                  } catch (JsonSyntaxException ex) {
                     LOGGER.error("Error parsing json from Paper's downloads API", ex);
                  }
               } catch (IOException e) {
                  LOGGER.error("Error while parsing latest build", e);
               }
            }
         } catch (JsonSyntaxException ex) {
            LOGGER.error("Error parsing json from Paper's downloads API", ex);
         }
      } catch (IOException e) {
         LOGGER.error("Error while parsing version list", e);
      }

      return Optional.empty();
   }

   private static int fetchDistanceFromSiteApi(int jenkinsBuild) {
      try {
         URL buildsUrl = URI.create("https://fill.papermc.io/v3/projects/paper/versions/" + BUILD_INFO.minecraftVersionId() + "/builds").toURL();
         HttpURLConnection connection = (HttpURLConnection)buildsUrl.openConnection();
         connection.setConnectTimeout(5000);
         connection.setReadTimeout(5000);
         connection.setRequestProperty("User-Agent", USER_AGENT);
         connection.setRequestProperty("Accept", "application/json");

         try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            JsonArray builds = GSON.fromJson(reader, JsonArray.class);
            int latest = StreamSupport.stream(builds.spliterator(), false).mapToInt(build -> build.getAsJsonObject().get("id").getAsInt()).max().orElseThrow();
            return Math.max(latest - jenkinsBuild, 0);
         } catch (JsonSyntaxException ex) {
            LOGGER.error("Error parsing json from Paper's downloads API", ex);
            return -1;
         }
      } catch (IOException e) {
         LOGGER.error("Error while parsing version", e);
         return -1;
      }
   }

   private static int fetchDistanceFromGitHub(String branch, String hash) {
      try {
         HttpURLConnection connection = (HttpURLConnection)URI.create(
               "https://api.github.com/repos/%s/compare/%s...%s".formatted("PaperMC/Paper", branch, hash)
            )
            .toURL()
            .openConnection();
         connection.setConnectTimeout(5000);
         connection.setReadTimeout(5000);
         connection.setRequestProperty("User-Agent", USER_AGENT);
         connection.connect();
         if (connection.getResponseCode() == 404) {
            return -2;
         }

         try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            JsonObject obj = GSON.fromJson(reader, JsonObject.class);
            String status = obj.get("status").getAsString();

            return switch (status) {
               case "identical" -> 0;
               case "behind" -> obj.get("behind_by").getAsInt();
               default -> -1;
            };
         } catch (JsonSyntaxException | NumberFormatException e) {
            LOGGER.error("Error parsing json from GitHub's API", e);
            return -1;
         }
      } catch (IOException e) {
         LOGGER.error("Error while parsing version", e);
         return -1;
      }
   }

   private Component getHistory() {
      VersionHistoryManager.VersionData data = VersionHistoryManager.INSTANCE.getVersionData();
      if (data == null) {
         return null;
      }

      String oldVersion = data.getOldVersion();
      return oldVersion == null ? null : Component.text("Previous version: " + oldVersion, NamedTextColor.GRAY, TextDecoration.ITALIC);
   }

   private record MinecraftVersionFetcher(String latestVersion, int distance) {
   }
}
