// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import com.mojang.logging.LogUtils;
import java.text.ParseException;
import net.minecraft.world.level.storage.LevelResource;
import java.io.OutputStream;
import java.io.FileOutputStream;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import com.destroystokyo.paper.exception.ServerInternalException;
import io.papermc.paper.util.StacktraceDeobfuscator;
import java.io.InputStream;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtAccounter;
import java.io.FileInputStream;
import net.minecraft.server.dedicated.DedicatedServer;
import java.util.Optional;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.function.Function;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import java.util.Date;
import java.util.UUID;
import com.google.common.collect.Maps;
import net.minecraft.server.notifications.NotificationService;
import net.minecraft.server.notifications.EmptyNotificationService;
import net.minecraft.core.UUIDUtil;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.util.StringUtil;
import com.mojang.authlib.ProfileLookupCallback;
import java.util.Collection;
import net.minecraft.server.MinecraftServer;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import com.google.common.io.Files;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.io.File;
import org.slf4j.Logger;

public class OldUsersConverter
{
    static final Logger LOGGER;
    public static final File OLD_IPBANLIST;
    public static final File OLD_USERBANLIST;
    public static final File OLD_OPLIST;
    public static final File OLD_WHITELIST;
    
    static List<String> readOldListFormat(final File inFile, final Map<String, String[]> read) throws IOException {
        final List<String> lines = Files.readLines(inFile, StandardCharsets.UTF_8);
        for (String string : lines) {
            string = string.trim();
            if (!string.startsWith("#") && !string.isEmpty()) {
                final String[] parts = string.split("\\|");
                read.put(parts[0].toLowerCase(Locale.ROOT), parts);
            }
        }
        return lines;
    }
    
    private static void lookupPlayers(final MinecraftServer server, final Collection<String> names, final ProfileLookupCallback callback) {
        final String[] strings = names.stream().filter(name -> !StringUtil.isNullOrEmpty(name)).toArray(String[]::new);
        if (server.usesAuthentication() || GlobalConfiguration.get().proxies.isProxyOnlineMode()) {
            server.services().profileRepository().findProfilesByNames(strings, callback);
        }
        else {
            for (final String string : strings) {
                callback.onProfileLookupSucceeded(string, UUIDUtil.createOfflinePlayerUUID(string));
            }
        }
    }
    
    public static boolean convertUserBanlist(final MinecraftServer server) {
        final UserBanList userBanList = new UserBanList(PlayerList.USERBANLIST_FILE, new EmptyNotificationService());
        if (OldUsersConverter.OLD_USERBANLIST.exists() && OldUsersConverter.OLD_USERBANLIST.isFile()) {
            if (userBanList.getFile().exists()) {
                try {
                    userBanList.load();
                }
                catch (final IOException var6) {
                    OldUsersConverter.LOGGER.warn("Could not load existing file {}", userBanList.getFile().getName());
                }
            }
            try {
                final Map<String, String[]> map = (Map<String, String[]>)Maps.newHashMap();
                readOldListFormat(OldUsersConverter.OLD_USERBANLIST, map);
                final ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
                    @Override
                    public void onProfileLookupSucceeded(final String profileName, final UUID profileId) {
                        final NameAndId nameAndId = new NameAndId(profileId, profileName);
                        server.services().nameToIdCache().add(nameAndId);
                        final String[] strings = map.get(nameAndId.name().toLowerCase(Locale.ROOT));
                        if (strings == null) {
                            OldUsersConverter.LOGGER.warn("Could not convert user banlist entry for {}", nameAndId.name());
                            throw new ConversionError("Profile not in the conversionlist");
                        }
                        final Date date = (strings.length > 1) ? OldUsersConverter.parseDate(strings[1], null) : null;
                        final String string = (strings.length > 2) ? strings[2] : null;
                        final Date date2 = (strings.length > 3) ? OldUsersConverter.parseDate(strings[3], null) : null;
                        final String string2 = (strings.length > 4) ? strings[4] : null;
                        userBanList.add(new UserBanListEntry(nameAndId, date, string, date2, string2));
                    }
                    
                    @Override
                    public void onProfileLookupFailed(final String profileName, final Exception exception) {
                        OldUsersConverter.LOGGER.warn("Could not lookup user banlist entry for {}", profileName, exception);
                        if (!(exception instanceof ProfileNotFoundException)) {
                            throw new ConversionError("Could not request user " + profileName + " from backend systems", (Throwable)exception);
                        }
                    }
                };
                lookupPlayers(server, map.keySet(), profileLookupCallback);
                userBanList.save();
                renameOldFile(OldUsersConverter.OLD_USERBANLIST);
                return true;
            }
            catch (final IOException var7) {
                OldUsersConverter.LOGGER.warn("Could not read old user banlist to convert it!", var7);
                return false;
            }
            catch (final ConversionError var8) {
                OldUsersConverter.LOGGER.error("Conversion failed, please try again later", var8);
                return false;
            }
        }
        return true;
    }
    
    public static boolean convertIpBanlist(final MinecraftServer server) {
        final IpBanList ipBanList = new IpBanList(PlayerList.IPBANLIST_FILE, new EmptyNotificationService());
        if (OldUsersConverter.OLD_IPBANLIST.exists() && OldUsersConverter.OLD_IPBANLIST.isFile()) {
            if (ipBanList.getFile().exists()) {
                try {
                    ipBanList.load();
                }
                catch (final IOException var11) {
                    OldUsersConverter.LOGGER.warn("Could not load existing file {}", ipBanList.getFile().getName());
                }
            }
            try {
                final Map<String, String[]> map = (Map<String, String[]>)Maps.newHashMap();
                readOldListFormat(OldUsersConverter.OLD_IPBANLIST, map);
                for (final String string : map.keySet()) {
                    final String[] strings = map.get(string);
                    final Date date = (strings.length > 1) ? parseDate(strings[1], null) : null;
                    final String string2 = (strings.length > 2) ? strings[2] : null;
                    final Date date2 = (strings.length > 3) ? parseDate(strings[3], null) : null;
                    final String string3 = (strings.length > 4) ? strings[4] : null;
                    ipBanList.add(new IpBanListEntry(string, date, string2, date2, string3));
                }
                ipBanList.save();
                renameOldFile(OldUsersConverter.OLD_IPBANLIST);
                return true;
            }
            catch (final IOException var12) {
                OldUsersConverter.LOGGER.warn("Could not parse old ip banlist to convert it!", var12);
                return false;
            }
        }
        return true;
    }
    
    public static boolean convertOpsList(final MinecraftServer server) {
        final ServerOpList serverOpList = new ServerOpList(PlayerList.OPLIST_FILE, new EmptyNotificationService());
        if (OldUsersConverter.OLD_OPLIST.exists() && OldUsersConverter.OLD_OPLIST.isFile()) {
            if (serverOpList.getFile().exists()) {
                try {
                    serverOpList.load();
                }
                catch (final IOException var6) {
                    OldUsersConverter.LOGGER.warn("Could not load existing file {}", serverOpList.getFile().getName());
                }
            }
            try {
                final List<String> lines = Files.readLines(OldUsersConverter.OLD_OPLIST, StandardCharsets.UTF_8);
                final ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
                    @Override
                    public void onProfileLookupSucceeded(final String profileName, final UUID profileId) {
                        final NameAndId nameAndId = new NameAndId(profileId, profileName);
                        server.services().nameToIdCache().add(nameAndId);
                        serverOpList.add(new ServerOpListEntry(nameAndId, server.operatorUserPermissions(), false));
                    }
                    
                    @Override
                    public void onProfileLookupFailed(final String profileName, final Exception exception) {
                        OldUsersConverter.LOGGER.warn("Could not lookup oplist entry for {}", profileName, exception);
                        if (!(exception instanceof ProfileNotFoundException)) {
                            throw new ConversionError("Could not request user " + profileName + " from backend systems", (Throwable)exception);
                        }
                    }
                };
                lookupPlayers(server, lines, profileLookupCallback);
                serverOpList.save();
                renameOldFile(OldUsersConverter.OLD_OPLIST);
                return true;
            }
            catch (final IOException var7) {
                OldUsersConverter.LOGGER.warn("Could not read old oplist to convert it!", var7);
                return false;
            }
            catch (final ConversionError var8) {
                OldUsersConverter.LOGGER.error("Conversion failed, please try again later", var8);
                return false;
            }
        }
        return true;
    }
    
    public static boolean convertWhiteList(final MinecraftServer server) {
        final UserWhiteList userWhiteList = new UserWhiteList(PlayerList.WHITELIST_FILE, new EmptyNotificationService());
        if (OldUsersConverter.OLD_WHITELIST.exists() && OldUsersConverter.OLD_WHITELIST.isFile()) {
            if (userWhiteList.getFile().exists()) {
                try {
                    userWhiteList.load();
                }
                catch (final IOException var6) {
                    OldUsersConverter.LOGGER.warn("Could not load existing file {}", userWhiteList.getFile().getName());
                }
            }
            try {
                final List<String> lines = Files.readLines(OldUsersConverter.OLD_WHITELIST, StandardCharsets.UTF_8);
                final ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
                    @Override
                    public void onProfileLookupSucceeded(final String profileName, final UUID profileId) {
                        final NameAndId nameAndId = new NameAndId(profileId, profileName);
                        server.services().nameToIdCache().add(nameAndId);
                        userWhiteList.add(new UserWhiteListEntry(nameAndId));
                    }
                    
                    @Override
                    public void onProfileLookupFailed(final String profileName, final Exception exception) {
                        OldUsersConverter.LOGGER.warn("Could not lookup user whitelist entry for {}", profileName, exception);
                        if (!(exception instanceof ProfileNotFoundException)) {
                            throw new ConversionError("Could not request user " + profileName + " from backend systems", (Throwable)exception);
                        }
                    }
                };
                lookupPlayers(server, lines, profileLookupCallback);
                userWhiteList.save();
                renameOldFile(OldUsersConverter.OLD_WHITELIST);
                return true;
            }
            catch (final IOException var7) {
                OldUsersConverter.LOGGER.warn("Could not read old whitelist to convert it!", var7);
                return false;
            }
            catch (final ConversionError var8) {
                OldUsersConverter.LOGGER.error("Conversion failed, please try again later", var8);
                return false;
            }
        }
        return true;
    }
    
    public static UUID convertMobOwnerIfNecessary(final MinecraftServer server, final String username) {
        if (!StringUtil.isNullOrEmpty(username) && username.length() <= 16) {
            final Optional<UUID> optional = server.services().nameToIdCache().get(username).map((Function<? super NameAndId, ? extends UUID>)NameAndId::id);
            if (optional.isPresent()) {
                return optional.get();
            }
            if (!server.isSingleplayer() && server.usesAuthentication()) {
                final List<NameAndId> list = new ArrayList<NameAndId>();
                final ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
                    @Override
                    public void onProfileLookupSucceeded(final String profileName, final UUID profileId) {
                        final NameAndId nameAndId = new NameAndId(profileId, profileName);
                        server.services().nameToIdCache().add(nameAndId);
                        list.add(nameAndId);
                    }
                    
                    @Override
                    public void onProfileLookupFailed(final String profileName, final Exception exception) {
                        OldUsersConverter.LOGGER.warn("Could not lookup user whitelist entry for {}", profileName, exception);
                    }
                };
                lookupPlayers(server, Lists.newArrayList(username), profileLookupCallback);
                return list.isEmpty() ? null : list.getFirst().id();
            }
            return UUIDUtil.createOfflinePlayerUUID(username);
        }
        else {
            try {
                return UUID.fromString(username);
            }
            catch (final IllegalArgumentException var5) {
                return null;
            }
        }
    }
    
    public static boolean convertPlayers(final DedicatedServer server) {
        final File worldPlayersDirectory = getWorldPlayersDirectory(server);
        final File file = new File(worldPlayersDirectory.getParentFile(), "playerdata");
        final File file2 = new File(worldPlayersDirectory.getParentFile(), "unknownplayers");
        if (worldPlayersDirectory.exists() && worldPlayersDirectory.isDirectory()) {
            final File[] files = worldPlayersDirectory.listFiles();
            final List<String> list = (List<String>)Lists.newArrayList();
            for (final File file3 : files) {
                final String name = file3.getName();
                if (name.toLowerCase(Locale.ROOT).endsWith(".dat")) {
                    final String sub = name.substring(0, name.length() - ".dat".length());
                    if (!sub.isEmpty()) {
                        list.add(sub);
                    }
                }
            }
            try {
                final String[] strings = list.toArray(new String[list.size()]);
                final ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
                    @Override
                    public void onProfileLookupSucceeded(final String profileName, final UUID profileId) {
                        final NameAndId nameAndId = new NameAndId(profileId, profileName);
                        server.services().nameToIdCache().add(nameAndId);
                        this.movePlayerFile(file, this.getFileNameForProfile(profileName), profileId.toString());
                    }
                    
                    @Override
                    public void onProfileLookupFailed(final String profileName, final Exception exception) {
                        OldUsersConverter.LOGGER.warn("Could not lookup user uuid for {}", profileName, exception);
                        if (exception instanceof ProfileNotFoundException) {
                            final String fileNameForProfile = this.getFileNameForProfile(profileName);
                            this.movePlayerFile(file2, fileNameForProfile, fileNameForProfile);
                            return;
                        }
                        throw new ConversionError("Could not request user " + profileName + " from backend systems", (Throwable)exception);
                    }
                    
                    private void movePlayerFile(final File file3, final String oldFileName, final String newFileName) {
                        final File file4 = new File(worldPlayersDirectory, oldFileName + ".dat");
                        final File file5 = new File(file3, newFileName + ".dat");
                        CompoundTag root = null;
                        try {
                            root = NbtIo.readCompressed(new FileInputStream(file4), NbtAccounter.unlimitedHeap());
                        }
                        catch (final Exception exception) {
                            StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(exception);
                            exception.printStackTrace();
                            ServerInternalException.reportInternalException(exception);
                        }
                        if (root != null) {
                            if (!root.contains("bukkit")) {
                                root.put("bukkit", new CompoundTag());
                            }
                            final CompoundTag data = root.getCompoundOrEmpty("bukkit");
                            data.putString("lastKnownName", oldFileName);
                            try {
                                NbtIo.writeCompressed(root, new FileOutputStream(file2));
                            }
                            catch (final Exception exception2) {
                                StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(exception2);
                                exception2.printStackTrace();
                                ServerInternalException.reportInternalException(exception2);
                            }
                        }
                        OldUsersConverter.ensureDirectoryExists(file3);
                        if (!file4.renameTo(file5)) {
                            throw new ConversionError("Could not convert file for " + oldFileName);
                        }
                    }
                    
                    private String getFileNameForProfile(final String profileName) {
                        String string = null;
                        for (final String string2 : strings) {
                            if (string2 != null && string2.equalsIgnoreCase(profileName)) {
                                string = string2;
                                break;
                            }
                        }
                        if (string == null) {
                            throw new ConversionError("Could not find the filename for " + profileName + " anymore");
                        }
                        return string;
                    }
                };
                lookupPlayers(server, Lists.newArrayList(strings), profileLookupCallback);
                return true;
            }
            catch (final ConversionError var12) {
                OldUsersConverter.LOGGER.error("Conversion failed, please try again later", var12);
                return false;
            }
        }
        return true;
    }
    
    static void ensureDirectoryExists(final File dir) {
        if (dir.exists()) {
            if (!dir.isDirectory()) {
                throw new ConversionError("Can't create directory " + dir.getName() + " in world save directory.");
            }
        }
        else if (!dir.mkdirs()) {
            throw new ConversionError("Can't create directory " + dir.getName() + " in world save directory.");
        }
    }
    
    public static boolean serverReadyAfterUserconversion(final MinecraftServer server) {
        final boolean flag = areOldUserlistsRemoved();
        return flag && areOldPlayersConverted(server);
    }
    
    private static boolean areOldUserlistsRemoved() {
        boolean flag = false;
        if (OldUsersConverter.OLD_USERBANLIST.exists() && OldUsersConverter.OLD_USERBANLIST.isFile()) {
            flag = true;
        }
        boolean flag2 = false;
        if (OldUsersConverter.OLD_IPBANLIST.exists() && OldUsersConverter.OLD_IPBANLIST.isFile()) {
            flag2 = true;
        }
        boolean flag3 = false;
        if (OldUsersConverter.OLD_OPLIST.exists() && OldUsersConverter.OLD_OPLIST.isFile()) {
            flag3 = true;
        }
        boolean flag4 = false;
        if (OldUsersConverter.OLD_WHITELIST.exists() && OldUsersConverter.OLD_WHITELIST.isFile()) {
            flag4 = true;
        }
        if (!flag && !flag2 && !flag3 && !flag4) {
            return true;
        }
        OldUsersConverter.LOGGER.warn("**** FAILED TO START THE SERVER AFTER ACCOUNT CONVERSION!");
        OldUsersConverter.LOGGER.warn("** please remove the following files and restart the server:");
        if (flag) {
            OldUsersConverter.LOGGER.warn("* {}", OldUsersConverter.OLD_USERBANLIST.getName());
        }
        if (flag2) {
            OldUsersConverter.LOGGER.warn("* {}", OldUsersConverter.OLD_IPBANLIST.getName());
        }
        if (flag3) {
            OldUsersConverter.LOGGER.warn("* {}", OldUsersConverter.OLD_OPLIST.getName());
        }
        if (flag4) {
            OldUsersConverter.LOGGER.warn("* {}", OldUsersConverter.OLD_WHITELIST.getName());
        }
        return false;
    }
    
    private static boolean areOldPlayersConverted(final MinecraftServer server) {
        final File worldPlayersDirectory = getWorldPlayersDirectory(server);
        if (!worldPlayersDirectory.exists() || !worldPlayersDirectory.isDirectory() || (worldPlayersDirectory.list().length <= 0 && worldPlayersDirectory.delete())) {
            return true;
        }
        OldUsersConverter.LOGGER.warn("**** DETECTED OLD PLAYER DIRECTORY IN THE WORLD SAVE");
        OldUsersConverter.LOGGER.warn("**** THIS USUALLY HAPPENS WHEN THE AUTOMATIC CONVERSION FAILED IN SOME WAY");
        OldUsersConverter.LOGGER.warn("** please restart the server and if the problem persists, remove the directory '{}'", worldPlayersDirectory.getPath());
        return false;
    }
    
    private static File getWorldPlayersDirectory(final MinecraftServer server) {
        return server.getWorldPath(LevelResource.PLAYER_OLD_DATA_DIR).toFile();
    }
    
    private static void renameOldFile(final File convertedFile) {
        final File file = new File(convertedFile.getName() + ".converted");
        convertedFile.renameTo(file);
    }
    
    static Date parseDate(final String input, final Date defaultValue) {
        Date date;
        try {
            date = BanListEntry.DATE_FORMAT.parse(input);
        }
        catch (final ParseException var4) {
            date = defaultValue;
        }
        return date;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        OLD_IPBANLIST = new File("banned-ips.txt");
        OLD_USERBANLIST = new File("banned-players.txt");
        OLD_OPLIST = new File("ops.txt");
        OLD_WHITELIST = new File("white-list.txt");
    }
    
    static class ConversionError extends RuntimeException
    {
        ConversionError(final String message, final Throwable cause) {
            super(message, cause);
        }
        
        ConversionError(final String message) {
            super(message);
        }
    }
}
