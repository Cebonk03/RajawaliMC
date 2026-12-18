// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import com.mojang.logging.LogUtils;
import java.text.ParseException;
import com.google.gson.JsonObject;
import java.util.Comparator;
import java.util.stream.Stream;
import java.io.Writer;
import io.papermc.paper.util.MCUtil;
import com.google.gson.JsonElement;
import java.io.Reader;
import java.io.IOException;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.io.FileNotFoundException;
import java.util.Objects;
import com.google.gson.JsonArray;
import com.google.common.io.Files;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.text.SimpleDateFormat;
import java.text.DateFormat;
import javax.annotation.Nullable;
import org.spigotmc.SpigotConfig;
import java.util.Date;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.function.Function;
import io.papermc.paper.configuration.GlobalConfiguration;
import org.apache.commons.lang3.StringUtils;
import net.minecraft.util.StringUtil;
import java.util.Optional;
import java.util.Locale;
import java.util.function.Consumer;
import com.google.common.collect.Lists;
import com.google.gson.GsonBuilder;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.atomic.AtomicLong;
import java.io.File;
import com.google.gson.Gson;
import com.mojang.authlib.GameProfileRepository;
import java.util.UUID;
import java.util.Map;
import org.slf4j.Logger;

public class CachedUserNameToIdResolver implements UserNameToIdResolver
{
    private static final Logger LOGGER;
    private static final int GAMEPROFILES_MRU_LIMIT = 1000;
    private static final int GAMEPROFILES_EXPIRATION_MONTHS = 1;
    private boolean resolveOfflineUsers;
    private final Map<String, GameProfileInfo> profilesByName;
    private final Map<UUID, GameProfileInfo> profilesByUUID;
    private final GameProfileRepository profileRepository;
    private final Gson gson;
    private final File file;
    private final AtomicLong operationCount;
    protected final ReentrantLock stateLock;
    protected final ReentrantLock lookupLock;
    
    public CachedUserNameToIdResolver(final GameProfileRepository profileRepository, final File file) {
        this.resolveOfflineUsers = true;
        this.profilesByName = new ConcurrentHashMap<String, GameProfileInfo>();
        this.profilesByUUID = new ConcurrentHashMap<UUID, GameProfileInfo>();
        this.gson = new GsonBuilder().create();
        this.operationCount = new AtomicLong();
        this.stateLock = new ReentrantLock();
        this.lookupLock = new ReentrantLock();
        this.profileRepository = profileRepository;
        this.file = file;
        Lists.reverse(this.load()).forEach(this::safeAdd);
    }
    
    private void safeAdd(final GameProfileInfo profileInfo) {
        try {
            this.stateLock.lock();
            final NameAndId nameAndId = profileInfo.nameAndId();
            profileInfo.setLastAccess(this.getNextOperation());
            this.profilesByName.put(nameAndId.name().toLowerCase(Locale.ROOT), profileInfo);
            this.profilesByUUID.put(nameAndId.id(), profileInfo);
        }
        finally {
            this.stateLock.unlock();
        }
    }
    
    private Optional<NameAndId> lookupGameProfile(final GameProfileRepository profileRepository, final String name) {
        if (!StringUtil.isValidPlayerName(name)) {
            return this.createUnknownProfile(name);
        }
        final boolean shouldLookup = !StringUtils.isBlank(name) && GlobalConfiguration.get().proxies.isProxyOnlineMode();
        final Optional<NameAndId> optional = shouldLookup ? profileRepository.findProfileByName(name).map((Function<? super com.mojang.authlib.yggdrasil.response.NameAndId, ? extends NameAndId>)NameAndId::new) : Optional.empty();
        return optional.isEmpty() ? this.createUnknownProfile(name) : optional;
    }
    
    private Optional<NameAndId> createUnknownProfile(final String name) {
        return GlobalConfiguration.get().proxies.isProxyOnlineMode() ? Optional.empty() : Optional.of(NameAndId.createOffline(name));
    }
    
    @Override
    public void resolveOfflineUsers(final boolean resolveOfflineUsers) {
        this.resolveOfflineUsers = resolveOfflineUsers;
    }
    
    @Override
    public void add(final NameAndId nameAndId) {
        this.addInternal(nameAndId);
    }
    
    private GameProfileInfo addInternal(final NameAndId nameAndId) {
        final Calendar instance = Calendar.getInstance(TimeZone.getDefault(), Locale.ROOT);
        instance.setTime(new Date());
        instance.add(2, 1);
        final Date time = instance.getTime();
        final GameProfileInfo gameProfileInfo = new GameProfileInfo(nameAndId, time);
        this.safeAdd(gameProfileInfo);
        if (!SpigotConfig.saveUserCacheOnStopOnly) {
            this.save(true);
        }
        return gameProfileInfo;
    }
    
    private long getNextOperation() {
        return this.operationCount.incrementAndGet();
    }
    
    @Nullable
    @Override
    public NameAndId getIfCached(final String name) {
        try {
            this.stateLock.lock();
            final GameProfileInfo entry = this.profilesByName.get(name.toLowerCase(Locale.ROOT));
            if (entry == null) {
                return null;
            }
            entry.setLastAccess(this.getNextOperation());
            return entry.nameAndId();
        }
        finally {
            this.stateLock.unlock();
        }
    }
    
    @Override
    public Optional<NameAndId> get(final String name) {
        final String string = name.toLowerCase(Locale.ROOT);
        boolean stateLocked = true;
        try {
            this.stateLock.lock();
            GameProfileInfo gameProfileInfo = this.profilesByName.get(string);
            boolean flag = false;
            if (gameProfileInfo != null && new Date().getTime() >= gameProfileInfo.expirationDate.getTime()) {
                this.profilesByUUID.remove(gameProfileInfo.nameAndId().id());
                this.profilesByName.remove(gameProfileInfo.nameAndId().name().toLowerCase(Locale.ROOT));
                flag = true;
                gameProfileInfo = null;
            }
            Optional<NameAndId> optional;
            if (gameProfileInfo != null) {
                gameProfileInfo.setLastAccess(this.getNextOperation());
                optional = Optional.of(gameProfileInfo.nameAndId());
                stateLocked = false;
                this.stateLock.unlock();
            }
            else {
                stateLocked = false;
                this.stateLock.unlock();
                Optional<NameAndId> optional2;
                try {
                    this.lookupLock.lock();
                    optional2 = this.lookupGameProfile(this.profileRepository, name);
                }
                finally {
                    this.lookupLock.unlock();
                }
                if (optional2.isPresent()) {
                    optional = Optional.of(this.addInternal(optional2.get()).nameAndId());
                    flag = false;
                }
                else {
                    optional = Optional.empty();
                }
            }
            if (flag && !SpigotConfig.saveUserCacheOnStopOnly) {
                this.save(true);
            }
            return optional;
        }
        finally {
            if (stateLocked) {
                this.stateLock.unlock();
            }
        }
    }
    
    @Override
    public Optional<NameAndId> get(final UUID uuid) {
        try {
            this.stateLock.lock();
            final GameProfileInfo gameProfileInfo = this.profilesByUUID.get(uuid);
            if (gameProfileInfo == null) {
                return Optional.empty();
            }
            gameProfileInfo.setLastAccess(this.getNextOperation());
            return Optional.of(gameProfileInfo.nameAndId());
        }
        finally {
            this.stateLock.unlock();
        }
    }
    
    private static DateFormat createDateFormat() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.ROOT);
    }
    
    private List<GameProfileInfo> load() {
        final List<GameProfileInfo> list = (List<GameProfileInfo>)Lists.newArrayList();
        try {
            Object var9;
            try (final Reader reader = Files.newReader(this.file, StandardCharsets.UTF_8)) {
                final JsonArray jsonArray = this.gson.fromJson(reader, JsonArray.class);
                if (jsonArray != null) {
                    final DateFormat dateFormat = createDateFormat();
                    jsonArray.forEach(jsonElement -> {
                        readGameProfile(jsonElement, dateFormat);
                        Objects.requireNonNull(list);
                        final Optional<GameProfileInfo> optional;
                        optional.ifPresent(list::add);
                        return;
                    });
                    final List<GameProfileInfo> list2 = list;
                    if (reader != null) {
                        reader.close();
                    }
                    return list2;
                }
                var9 = list;
            }
            return (List)var9;
        }
        catch (final FileNotFoundException ex2) {}
        catch (final JsonSyntaxException | NullPointerException ex) {
            CachedUserNameToIdResolver.LOGGER.warn("Usercache.json is corrupted or has bad formatting. Deleting it to prevent further issues.");
            this.file.delete();
        }
        catch (final JsonParseException | IOException var10) {
            CachedUserNameToIdResolver.LOGGER.warn("Failed to load profile cache {}", this.file, var10);
        }
        return list;
    }
    
    @Override
    public void save() {
        this.save(false);
    }
    
    @Override
    public void save(final boolean asyncSave) {
        final JsonArray jsonArray = new JsonArray();
        final DateFormat dateFormat = createDateFormat();
        this.listTopMRUProfiles(SpigotConfig.userCacheCap).forEach(gameProfileInfo -> jsonArray.add(writeGameProfile(gameProfileInfo, dateFormat)));
        final String string = this.gson.toJson(jsonArray);
        final Runnable save = () -> {
            try (final Writer writer = Files.newWriter(this.file, StandardCharsets.UTF_8)) {
                writer.write(string);
            }
            catch (final IOException ex) {}
            return;
        };
        if (asyncSave) {
            MCUtil.scheduleAsyncTask(save);
        }
        else {
            save.run();
        }
    }
    
    private Stream<GameProfileInfo> getTopMRUProfiles(final int limit) {
        return this.listTopMRUProfiles(limit).stream();
    }
    
    private List<GameProfileInfo> listTopMRUProfiles(final int limit) {
        try {
            this.stateLock.lock();
            return this.profilesByUUID.values().stream().sorted(Comparator.comparing((Function<? super Object, ? extends Comparable>)GameProfileInfo::lastAccess).reversed()).limit(limit).toList();
        }
        finally {
            this.stateLock.unlock();
        }
    }
    
    private static JsonElement writeGameProfile(final GameProfileInfo profileInfo, final DateFormat format) {
        final JsonObject jsonObject = new JsonObject();
        profileInfo.nameAndId().appendTo(jsonObject);
        jsonObject.addProperty("expiresOn", format.format(profileInfo.expirationDate()));
        return jsonObject;
    }
    
    private static Optional<GameProfileInfo> readGameProfile(final JsonElement element, final DateFormat format) {
        if (element.isJsonObject()) {
            final JsonObject asJsonObject = element.getAsJsonObject();
            final NameAndId nameAndId = NameAndId.fromJson(asJsonObject);
            if (nameAndId != null) {
                final JsonElement jsonElement = asJsonObject.get("expiresOn");
                if (jsonElement != null) {
                    final String asString = jsonElement.getAsString();
                    try {
                        final Date date = format.parse(asString);
                        return Optional.of(new GameProfileInfo(nameAndId, date));
                    }
                    catch (final ParseException var7) {
                        CachedUserNameToIdResolver.LOGGER.warn("Failed to parse date {}", asString, var7);
                    }
                }
            }
        }
        return Optional.empty();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    static class GameProfileInfo
    {
        private final NameAndId nameAndId;
        final Date expirationDate;
        private volatile long lastAccess;
        
        GameProfileInfo(final NameAndId nameAndId, final Date expirationDate) {
            this.nameAndId = nameAndId;
            this.expirationDate = expirationDate;
        }
        
        public NameAndId nameAndId() {
            return this.nameAndId;
        }
        
        public Date expirationDate() {
            return this.expirationDate;
        }
        
        public void setLastAccess(final long lastAccess) {
            this.lastAccess = lastAccess;
        }
        
        public long lastAccess() {
            return this.lastAccess;
        }
    }
}
