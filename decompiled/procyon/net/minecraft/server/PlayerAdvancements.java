// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import java.util.function.Function;
import java.util.function.BiConsumer;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;
import net.minecraft.network.protocol.game.ClientboundSelectAdvancementsTabPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import java.util.Collection;
import java.util.TreeSet;
import java.util.Comparator;
import java.util.HashMap;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.Criterion;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import java.util.Optional;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent;
import net.minecraft.resources.Identifier;
import java.io.Writer;
import java.nio.file.OpenOption;
import net.minecraft.util.FileUtil;
import org.spigotmc.SpigotConfig;
import java.io.Reader;
import java.io.IOException;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParseException;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.util.StrictJsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import com.ngxdev.fake.FakeEntityPlayer;
import net.minecraft.advancements.Advancement;
import java.util.Iterator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.datafix.DataFixTypes;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.util.concurrent.ConcurrentHashMap;
import com.universeprojects.config.UniverseConfig;
import java.util.HashSet;
import java.util.LinkedHashMap;
import com.mojang.datafixers.DataFixer;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import com.mojang.serialization.Codec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.advancements.AdvancementNode;
import java.util.Set;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementHolder;
import java.util.Map;
import net.minecraft.advancements.AdvancementTree;
import java.nio.file.Path;
import net.minecraft.server.players.PlayerList;
import com.google.gson.Gson;
import org.slf4j.Logger;

public class PlayerAdvancements
{
    private static final Logger LOGGER;
    private static final Gson GSON;
    private final PlayerList playerList;
    private final Path playerSavePath;
    private AdvancementTree tree;
    private final Map<AdvancementHolder, AdvancementProgress> progress;
    private final Set<AdvancementHolder> visible;
    private final Set<AdvancementHolder> progressChanged;
    private final Set<AdvancementNode> rootsToUpdate;
    private ServerPlayer player;
    private AdvancementHolder lastSelectedTab;
    private boolean isFirstPacket;
    private final Codec<Data> codec;
    public final Map<SimpleCriterionTrigger<?>, Set<CriterionTrigger.Listener<?>>> criterionData;
    
    public PlayerAdvancements(final DataFixer dataFixer, final PlayerList playerList, final ServerAdvancementManager manager, final Path playerSavePath, final ServerPlayer player) {
        this.progress = new LinkedHashMap<AdvancementHolder, AdvancementProgress>();
        this.visible = new HashSet<AdvancementHolder>();
        this.progressChanged = (Set<AdvancementHolder>)(UniverseConfig.enableParallelWorldTicking ? ConcurrentHashMap.newKeySet() : new HashSet<Object>());
        this.rootsToUpdate = new HashSet<AdvancementNode>();
        this.isFirstPacket = true;
        this.criterionData = new Reference2ReferenceOpenHashMap<SimpleCriterionTrigger<?>, Set<CriterionTrigger.Listener<?>>>();
        this.playerList = playerList;
        this.playerSavePath = playerSavePath;
        this.player = player;
        this.tree = manager.tree();
        final int i = 1343;
        this.codec = DataFixTypes.ADVANCEMENTS.wrapCodec(Data.CODEC, dataFixer, 1343);
        this.load(manager);
    }
    
    public void setPlayer(final ServerPlayer player) {
        this.player = player;
    }
    
    public void stopListening() {
        for (final CriterionTrigger<?> criterionTrigger : BuiltInRegistries.TRIGGER_TYPES) {
            criterionTrigger.removePlayerListeners(this);
        }
    }
    
    public void reload(final ServerAdvancementManager manager) {
        this.stopListening();
        this.progress.clear();
        this.visible.clear();
        this.rootsToUpdate.clear();
        this.progressChanged.clear();
        this.isFirstPacket = true;
        this.lastSelectedTab = null;
        this.tree = manager.tree();
        this.load(manager);
    }
    
    private void registerListeners(final ServerAdvancementManager manager) {
        for (final AdvancementHolder advancementHolder : manager.getAllAdvancements()) {
            this.registerListeners(advancementHolder);
        }
    }
    
    private void checkForAutomaticTriggers(final ServerAdvancementManager manager) {
        for (final AdvancementHolder advancementHolder : manager.getAllAdvancements()) {
            final Advancement advancement = advancementHolder.value();
            if (advancement.criteria().isEmpty()) {
                this.award(advancementHolder, "");
                advancement.rewards().grant(this.player);
            }
        }
    }
    
    private void load(final ServerAdvancementManager manager) {
        if (this.player instanceof FakeEntityPlayer) {
            return;
        }
        if (Files.isRegularFile(this.playerSavePath, new LinkOption[0])) {
            try (final Reader bufferedReader = Files.newBufferedReader(this.playerSavePath, StandardCharsets.UTF_8)) {
                final JsonElement jsonElement = StrictJsonParser.parse(bufferedReader);
                final Data data = this.codec.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(JsonParseException::new);
                this.applyFrom(manager, data);
            }
            catch (final JsonIOException | IOException var7) {
                PlayerAdvancements.LOGGER.error("Couldn't access player advancements in {}", this.playerSavePath, var7);
            }
            catch (final JsonParseException var8) {
                PlayerAdvancements.LOGGER.error("Couldn't parse player advancements in {}", this.playerSavePath, var8);
            }
        }
        this.checkForAutomaticTriggers(manager);
        this.registerListeners(manager);
    }
    
    public void save() {
        if (SpigotConfig.disableAdvancementSaving) {
            return;
        }
        final JsonElement jsonElement = this.codec.encodeStart((DynamicOps<JsonElement>)JsonOps.INSTANCE, this.asData()).getOrThrow();
        try {
            FileUtil.createDirectoriesSafe(this.playerSavePath.getParent());
            try (final Writer bufferedWriter = Files.newBufferedWriter(this.playerSavePath, StandardCharsets.UTF_8, new OpenOption[0])) {
                PlayerAdvancements.GSON.toJson(jsonElement, PlayerAdvancements.GSON.newJsonWriter(bufferedWriter));
            }
        }
        catch (final JsonIOException | IOException var7) {
            PlayerAdvancements.LOGGER.error("Couldn't save player advancements to {}", this.playerSavePath, var7);
        }
    }
    
    private void applyFrom(final ServerAdvancementManager advancementManager, final Data data) {
        data.forEach((path, progress) -> {
            final AdvancementHolder advancementHolder = advancementManager.get(path);
            if (advancementHolder == null) {
                if (!(!path.getNamespace().equals("minecraft"))) {
                    PlayerAdvancements.LOGGER.warn("Ignored advancement '{}' in progress file {} - it doesn't exist anymore?", path, this.playerSavePath);
                }
            }
            else {
                this.startProgress(advancementHolder, progress);
                this.progressChanged.add(advancementHolder);
                this.markForVisibilityUpdate(advancementHolder);
            }
        });
    }
    
    private Data asData() {
        final Map<Identifier, AdvancementProgress> map = new LinkedHashMap<Identifier, AdvancementProgress>();
        this.progress.forEach((advancementHolder, progress) -> {
            if (progress.hasProgress()) {
                map.put(advancementHolder.id(), progress);
            }
            return;
        });
        return new Data(map);
    }
    
    public boolean award(final AdvancementHolder advancement, final String criterionKey) {
        boolean flag = false;
        final AdvancementProgress orStartProgress = this.getOrStartProgress(advancement);
        final boolean isDone = orStartProgress.isDone();
        if (orStartProgress.grantProgress(criterionKey)) {
            if (!new PlayerAdvancementCriterionGrantEvent(this.player.getBukkitEntity(), advancement.toBukkit(), criterionKey).callEvent()) {
                orStartProgress.revokeProgress(criterionKey);
                return false;
            }
            this.unregisterListeners(advancement);
            this.progressChanged.add(advancement);
            flag = true;
            if (!isDone && orStartProgress.isDone()) {
                final Component message = advancement.value().display().flatMap(info -> Optional.ofNullable(info.shouldAnnounceChat() ? PaperAdventure.asAdventure(info.getType().createAnnouncement(advancement, this.player)) : null)).orElse(null);
                final PlayerAdvancementDoneEvent event = new PlayerAdvancementDoneEvent(this.player.getBukkitEntity(), advancement.toBukkit(), message);
                this.player.level().getCraftServer().getPluginManager().callEvent(event);
                advancement.value().rewards().grant(this.player);
                advancement.value().display().ifPresent(displayInfo -> {
                    if (event.message() != null && this.player.level().getGameRules().get(GameRules.SHOW_ADVANCEMENT_MESSAGES)) {
                        this.playerList.broadcastSystemMessage(PaperAdventure.asVanilla(event.message()), false);
                    }
                    return;
                });
            }
        }
        if (!isDone && orStartProgress.isDone()) {
            this.markForVisibilityUpdate(advancement);
        }
        return flag;
    }
    
    public boolean revoke(final AdvancementHolder advancement, final String criterionKey) {
        boolean flag = false;
        final AdvancementProgress orStartProgress = this.getOrStartProgress(advancement);
        final boolean isDone = orStartProgress.isDone();
        if (orStartProgress.revokeProgress(criterionKey)) {
            this.registerListeners(advancement);
            this.progressChanged.add(advancement);
            flag = true;
        }
        if (isDone && !orStartProgress.isDone()) {
            this.markForVisibilityUpdate(advancement);
        }
        return flag;
    }
    
    private void markForVisibilityUpdate(final AdvancementHolder advancement) {
        final AdvancementNode advancementNode = this.tree.get(advancement);
        if (advancementNode != null) {
            this.rootsToUpdate.add(advancementNode.root());
        }
    }
    
    private void registerListeners(final AdvancementHolder advancement) {
        final AdvancementProgress orStartProgress = this.getOrStartProgress(advancement);
        if (!orStartProgress.isDone()) {
            for (final Map.Entry<String, Criterion<?>> entry : advancement.value().criteria().entrySet()) {
                final CriterionProgress criterion = orStartProgress.getCriterion(entry.getKey());
                if (criterion != null && !criterion.isDone()) {
                    this.registerListener(advancement, entry.getKey(), entry.getValue());
                }
            }
        }
    }
    
    private <T extends CriterionTriggerInstance> void registerListener(final AdvancementHolder advancement, final String criterionKey, final Criterion<T> criterion) {
        criterion.trigger().addPlayerListener(this, new CriterionTrigger.Listener<T>(criterion.triggerInstance(), advancement, criterionKey));
    }
    
    private void unregisterListeners(final AdvancementHolder advancement) {
        final AdvancementProgress orStartProgress = this.getOrStartProgress(advancement);
        for (final Map.Entry<String, Criterion<?>> entry : advancement.value().criteria().entrySet()) {
            final CriterionProgress criterion = orStartProgress.getCriterion(entry.getKey());
            if (criterion != null && (criterion.isDone() || orStartProgress.isDone())) {
                this.removeListener(advancement, entry.getKey(), entry.getValue());
            }
        }
    }
    
    private <T extends CriterionTriggerInstance> void removeListener(final AdvancementHolder advancement, final String criterionKey, final Criterion<T> criterion) {
        criterion.trigger().removePlayerListener(this, new CriterionTrigger.Listener<T>(criterion.triggerInstance(), advancement, criterionKey));
    }
    
    public void flushDirty(final ServerPlayer player, final boolean showAdvancements) {
        if (this.isFirstPacket || !this.rootsToUpdate.isEmpty() || !this.progressChanged.isEmpty()) {
            final Map<Identifier, AdvancementProgress> map = new HashMap<Identifier, AdvancementProgress>();
            final Set<AdvancementHolder> set = new TreeSet<AdvancementHolder>(Comparator.comparing(adv -> adv.id().toString()));
            final Set<Identifier> set2 = new HashSet<Identifier>();
            for (final AdvancementNode advancementNode : this.rootsToUpdate) {
                this.updateTreeVisibility(advancementNode, set, set2);
            }
            this.rootsToUpdate.clear();
            if (!this.progressChanged.isEmpty()) {
                final Set<AdvancementHolder> visibleCopy = UniverseConfig.enableParallelWorldTicking ? new HashSet<AdvancementHolder>(this.progressChanged) : this.progressChanged;
                for (final AdvancementHolder advancementHolder : visibleCopy) {
                    if (this.visible.contains(advancementHolder)) {
                        map.put(advancementHolder.id(), this.progress.get(advancementHolder));
                    }
                }
                if (UniverseConfig.enableParallelWorldTicking) {
                    this.progressChanged.clear();
                }
                else {
                    this.progressChanged.removeAll(visibleCopy);
                }
            }
            if (!map.isEmpty() || !set.isEmpty() || !set2.isEmpty()) {
                player.connection.send(new ClientboundUpdateAdvancementsPacket(this.isFirstPacket, set, set2, map, showAdvancements));
            }
        }
        this.isFirstPacket = false;
    }
    
    public void setSelectedTab(final AdvancementHolder advancement) {
        final AdvancementHolder advancementHolder = this.lastSelectedTab;
        if (advancement != null && advancement.value().isRoot() && advancement.value().display().isPresent()) {
            this.lastSelectedTab = advancement;
        }
        else {
            this.lastSelectedTab = null;
        }
        if (advancementHolder != this.lastSelectedTab) {
            this.player.connection.send(new ClientboundSelectAdvancementsTabPacket((this.lastSelectedTab == null) ? null : this.lastSelectedTab.id()));
        }
    }
    
    public AdvancementProgress getOrStartProgress(final AdvancementHolder advancement) {
        AdvancementProgress advancementProgress = this.progress.get(advancement);
        if (advancementProgress == null) {
            advancementProgress = new AdvancementProgress();
            this.startProgress(advancement, advancementProgress);
        }
        return advancementProgress;
    }
    
    private void startProgress(final AdvancementHolder advancement, final AdvancementProgress advancementProgress) {
        advancementProgress.update(advancement.value().requirements());
        this.progress.put(advancement, advancementProgress);
    }
    
    private void updateTreeVisibility(final AdvancementNode root, final Set<AdvancementHolder> advancementOutput, final Set<Identifier> idOutput) {
        AdvancementVisibilityEvaluator.evaluateVisibility(root, advancementNode -> this.getOrStartProgress(advancementNode.holder()).isDone(), (node, visible) -> {
            final AdvancementHolder advancementHolder = node.holder();
            if (visible) {
                if (this.visible.add(advancementHolder)) {
                    advancementOutput.add(advancementHolder);
                    if (this.progress.containsKey(advancementHolder)) {
                        this.progressChanged.add(advancementHolder);
                    }
                }
            }
            else if (this.visible.remove(advancementHolder)) {
                idOutput.add(advancementHolder.id());
            }
        });
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        GSON = new GsonBuilder().create();
    }
    
    record Data(Map<Identifier, AdvancementProgress> map) {
        public static final Codec<Data> CODEC;
        
        public void forEach(final BiConsumer<Identifier, AdvancementProgress> action) {
            this.map.entrySet().stream().sorted((Comparator<? super Object>)Map.Entry.comparingByValue()).forEach(entry -> action.accept(entry.getKey(), entry.getValue()));
        }
        
        static {
            CODEC = Codec.unboundedMap(Identifier.CODEC, AdvancementProgress.CODEC).xmap((Function<? super Object, ? extends Data>)Data::new, (Function<? super Data, ?>)Data::map);
        }
    }
}
