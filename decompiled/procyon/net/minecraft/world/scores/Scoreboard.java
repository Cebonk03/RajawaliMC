// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.mojang.logging.LogUtils;
import java.util.stream.Stream;
import java.util.EnumMap;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import java.util.function.Function;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import org.apache.commons.lang3.mutable.MutableBoolean;
import java.util.Collections;
import java.util.function.Consumer;
import com.google.common.collect.Lists;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.Component;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.List;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.slf4j.Logger;

public class Scoreboard
{
    public static final String HIDDEN_SCORE_PREFIX = "#";
    private static final Logger LOGGER;
    private final Object2ObjectMap<String, Objective> objectivesByName;
    private final Reference2ObjectMap<ObjectiveCriteria, List<Objective>> objectivesByCriteria;
    private final Map<String, PlayerScores> playerScores;
    private final Objective[] displayObjectives;
    private final Object2ObjectMap<String, PlayerTeam> teamsByName;
    private final Object2ObjectMap<String, PlayerTeam> teamsByPlayer;
    public int playerTeamSnapshotVersion;
    
    public Scoreboard() {
        this.objectivesByName = new Object2ObjectOpenHashMap<String, Objective>(16, 0.5f);
        this.objectivesByCriteria = new Reference2ObjectOpenHashMap<ObjectiveCriteria, List<Objective>>();
        this.playerScores = new Object2ObjectOpenHashMap<String, PlayerScores>(16, 0.5f);
        this.displayObjectives = new Objective[DisplaySlot.values().length];
        this.teamsByName = new Object2ObjectOpenHashMap<String, PlayerTeam>();
        this.teamsByPlayer = new Object2ObjectOpenHashMap<String, PlayerTeam>();
        this.playerTeamSnapshotVersion = 0;
    }
    
    public Objective getObjective(final String name) {
        return this.objectivesByName.get(name);
    }
    
    public Objective addObjective(final String name, final ObjectiveCriteria criteria, final Component displayName, final ObjectiveCriteria.RenderType renderType, final boolean displayAutoUpdate, final NumberFormat numberFormat) {
        if (this.objectivesByName.containsKey(name)) {
            throw new IllegalArgumentException("An objective with the name '" + name + "' already exists!");
        }
        final Objective objective = new Objective(this, name, criteria, displayName, renderType, displayAutoUpdate, numberFormat);
        this.objectivesByCriteria.computeIfAbsent(criteria, object -> Lists.newArrayList()).add(objective);
        this.objectivesByName.put(name, objective);
        this.onObjectiveAdded(objective);
        return objective;
    }
    
    public final void forAllObjectives(final ObjectiveCriteria criteria, final ScoreHolder scoreHolder, final Consumer<ScoreAccess> action) {
        this.objectivesByCriteria.getOrDefault(criteria, Collections.emptyList()).forEach(objective -> action.accept(this.getOrCreatePlayerScore(scoreHolder, objective, true)));
    }
    
    private PlayerScores getOrCreatePlayerInfo(final String playerName) {
        return this.playerScores.computeIfAbsent(playerName, string -> new PlayerScores());
    }
    
    public ScoreAccess getOrCreatePlayerScore(final ScoreHolder scoreHolder, final Objective objective) {
        return this.getOrCreatePlayerScore(scoreHolder, objective, false);
    }
    
    public ScoreAccess getOrCreatePlayerScore(final ScoreHolder scoreHolder, final Objective objective, final boolean readOnly) {
        final boolean flag = readOnly || !objective.getCriteria().isReadOnly();
        final PlayerScores playerInfo = this.getOrCreatePlayerInfo(scoreHolder.getScoreboardName());
        final MutableBoolean mutableBoolean = new MutableBoolean();
        final Score score = playerInfo.getOrCreate(objective, score1 -> mutableBoolean.setTrue());
        return new ScoreAccess() {
            @Override
            public int get() {
                return score.value();
            }
            
            @Override
            public void set(final int value) {
                if (!flag) {
                    throw new IllegalStateException("Cannot modify read-only score");
                }
                boolean isTrue = mutableBoolean.isTrue();
                if (objective.displayAutoUpdate()) {
                    final Component displayName = scoreHolder.getDisplayName();
                    if (displayName != null && !displayName.equals(score.display())) {
                        score.display(displayName);
                        isTrue = true;
                    }
                }
                if (value != score.value()) {
                    score.value(value);
                    isTrue = true;
                }
                if (isTrue) {
                    this.sendScoreToPlayers();
                }
            }
            
            @Override
            public Component display() {
                return score.display();
            }
            
            @Override
            public void display(final Component value) {
                if (mutableBoolean.isTrue() || !Objects.equals(value, score.display())) {
                    score.display(value);
                    this.sendScoreToPlayers();
                }
            }
            
            @Override
            public void numberFormatOverride(final NumberFormat format) {
                score.numberFormat(format);
                this.sendScoreToPlayers();
            }
            
            @Override
            public boolean locked() {
                return score.isLocked();
            }
            
            @Override
            public void unlock() {
                this.setLocked(false);
            }
            
            @Override
            public void lock() {
                this.setLocked(true);
            }
            
            private void setLocked(final boolean locked) {
                score.setLocked(locked);
                if (mutableBoolean.isTrue()) {
                    this.sendScoreToPlayers();
                }
                Scoreboard.this.onScoreLockChanged(scoreHolder, objective);
            }
            
            private void sendScoreToPlayers() {
                Scoreboard.this.onScoreChanged(scoreHolder, objective, score);
                mutableBoolean.setFalse();
            }
        };
    }
    
    public ReadOnlyScoreInfo getPlayerScoreInfo(final ScoreHolder scoreHolder, final Objective objective) {
        final PlayerScores playerScores = this.playerScores.get(scoreHolder.getScoreboardName());
        return (playerScores != null) ? playerScores.get(objective) : null;
    }
    
    public Collection<PlayerScoreEntry> listPlayerScores(final Objective objective) {
        final List<PlayerScoreEntry> list = new ArrayList<PlayerScoreEntry>();
        this.playerScores.forEach((string, playerScores) -> {
            final Score score = playerScores.get(objective);
            if (score != null) {
                list.add(new PlayerScoreEntry(string, score.value(), score.display(), score.numberFormat()));
            }
            return;
        });
        return list;
    }
    
    public Collection<Objective> getObjectives() {
        return this.objectivesByName.values();
    }
    
    public Collection<String> getObjectiveNames() {
        return this.objectivesByName.keySet();
    }
    
    public List<ScoreHolder> getTrackedPlayers() {
        final List<ScoreHolder> result = new ArrayList<ScoreHolder>(this.playerScores.size());
        for (final String name : this.playerScores.keySet()) {
            result.add(ScoreHolder.forNameOnly(name));
        }
        return result;
    }
    
    public void resetAllPlayerScores(final ScoreHolder scoreHolder) {
        final PlayerScores playerScores = this.playerScores.remove(scoreHolder.getScoreboardName());
        if (playerScores != null) {
            this.onPlayerRemoved(scoreHolder);
        }
    }
    
    public void resetSinglePlayerScore(final ScoreHolder scoreHolder, final Objective objective) {
        final PlayerScores playerScores = this.playerScores.get(scoreHolder.getScoreboardName());
        if (playerScores != null) {
            final boolean flag = playerScores.remove(objective);
            if (!playerScores.hasScores()) {
                final PlayerScores playerScores2 = this.playerScores.remove(scoreHolder.getScoreboardName());
                if (playerScores2 != null) {
                    this.onPlayerRemoved(scoreHolder);
                }
            }
            else if (flag) {
                this.onPlayerScoreRemoved(scoreHolder, objective);
            }
        }
    }
    
    public Object2IntMap<Objective> listPlayerScores(final ScoreHolder scoreHolder) {
        final PlayerScores playerScores = this.playerScores.get(scoreHolder.getScoreboardName());
        return (playerScores != null) ? playerScores.listScores() : Object2IntMaps.emptyMap();
    }
    
    public void removeObjective(final Objective objective) {
        this.objectivesByName.remove(objective.getName());
        for (final DisplaySlot displaySlot : DisplaySlot.values()) {
            if (this.getDisplayObjective(displaySlot) == objective) {
                this.setDisplayObjective(displaySlot, null);
            }
        }
        final List<Objective> list = this.objectivesByCriteria.get(objective.getCriteria());
        if (list != null) {
            list.remove(objective);
        }
        for (final PlayerScores playerScores : this.playerScores.values()) {
            playerScores.remove(objective);
        }
        this.onObjectiveRemoved(objective);
    }
    
    public void setDisplayObjective(final DisplaySlot slot, final Objective objective) {
        this.displayObjectives[slot.ordinal()] = objective;
    }
    
    public Objective getDisplayObjective(final DisplaySlot slot) {
        return this.displayObjectives[slot.ordinal()];
    }
    
    public PlayerTeam getPlayerTeam(final String name) {
        return this.teamsByName.get(name);
    }
    
    public PlayerTeam addPlayerTeam(final String name) {
        PlayerTeam playerTeam = this.getPlayerTeam(name);
        if (playerTeam != null) {
            Scoreboard.LOGGER.warn("Requested creation of existing team '{}'", name);
            return playerTeam;
        }
        playerTeam = new PlayerTeam(this, name);
        this.teamsByName.put(name, playerTeam);
        this.onTeamAdded(playerTeam);
        return playerTeam;
    }
    
    public void removePlayerTeam(final PlayerTeam team) {
        this.teamsByName.remove(team.getName());
        for (final String string : team.getPlayers()) {
            this.teamsByPlayer.remove(string);
        }
        ++this.playerTeamSnapshotVersion;
        this.onTeamRemoved(team);
    }
    
    public boolean addPlayerToTeam(final String playerName, final PlayerTeam team) {
        if (this.getPlayersTeam(playerName) != null) {
            this.removePlayerFromTeam(playerName);
        }
        this.teamsByPlayer.put(playerName, team);
        ++this.playerTeamSnapshotVersion;
        return team.getPlayers().add(playerName);
    }
    
    public boolean removePlayerFromTeam(final String playerName) {
        final PlayerTeam playersTeam = this.getPlayersTeam(playerName);
        if (playersTeam != null) {
            this.removePlayerFromTeam(playerName, playersTeam);
            return true;
        }
        return false;
    }
    
    public void removePlayerFromTeam(final String playerName, final PlayerTeam team) {
        if (this.getPlayersTeam(playerName) != team) {
            throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + team.getName() + "'.");
        }
        this.teamsByPlayer.remove(playerName);
        ++this.playerTeamSnapshotVersion;
        team.getPlayers().remove(playerName);
    }
    
    public Collection<String> getTeamNames() {
        return this.teamsByName.keySet();
    }
    
    public Collection<PlayerTeam> getPlayerTeams() {
        return this.teamsByName.values();
    }
    
    public PlayerTeam getPlayersTeam(final String playerName) {
        return this.teamsByPlayer.get(playerName);
    }
    
    public void onObjectiveAdded(final Objective objective) {
    }
    
    public void onObjectiveChanged(final Objective objective) {
    }
    
    public void onObjectiveRemoved(final Objective objective) {
    }
    
    protected void onScoreChanged(final ScoreHolder scoreHolder, final Objective objective, final Score score) {
    }
    
    protected void onScoreLockChanged(final ScoreHolder scoreHolder, final Objective objective) {
    }
    
    public void onPlayerRemoved(final ScoreHolder scoreHolder) {
    }
    
    public void onPlayerScoreRemoved(final ScoreHolder scoreHolder, final Objective objective) {
    }
    
    public void onTeamAdded(final PlayerTeam team) {
    }
    
    public void onTeamChanged(final PlayerTeam team) {
    }
    
    public void onTeamRemoved(final PlayerTeam team) {
    }
    
    public void entityRemoved(final Entity entity) {
        if (!(entity instanceof Player) && !entity.isAlive()) {
            this.resetAllPlayerScores(entity);
            this.removePlayerFromTeam(entity.getScoreboardName());
        }
    }
    
    protected List<PackedScore> packPlayerScores() {
        return this.playerScores.entrySet().stream().flatMap(entry -> {
            final String string = entry.getKey();
            return entry.getValue().listRawScores().entrySet().stream().map(entry1 -> new PackedScore(string, entry1.getKey().getName(), entry1.getValue().pack()));
        }).toList();
    }
    
    protected void loadPlayerScore(final PackedScore score) {
        final Objective objective = this.getObjective(score.objective);
        if (objective == null) {
            Scoreboard.LOGGER.error("Unknown objective {} for name {}, ignoring", score.objective, score.owner);
        }
        else {
            this.getOrCreatePlayerInfo(score.owner).setScore(objective, new Score(score.score));
        }
    }
    
    protected List<PlayerTeam.Packed> packPlayerTeams() {
        return this.getPlayerTeams().stream().filter(p -> GlobalConfiguration.get().scoreboards.saveEmptyScoreboardTeams || !p.getPlayers().isEmpty()).map((Function<? super PlayerTeam, ? extends PlayerTeam.Packed>)PlayerTeam::pack).toList();
    }
    
    protected void loadPlayerTeam(final PlayerTeam.Packed packed) {
        final PlayerTeam playerTeam = this.addPlayerTeam(packed.name());
        final Optional<Component> displayName = packed.displayName();
        final PlayerTeam obj = playerTeam;
        Objects.requireNonNull(obj);
        displayName.ifPresent(obj::setDisplayName);
        final Optional<ChatFormatting> color = packed.color();
        final PlayerTeam obj2 = playerTeam;
        Objects.requireNonNull(obj2);
        color.ifPresent(obj2::setColor);
        playerTeam.setAllowFriendlyFire(packed.allowFriendlyFire());
        playerTeam.setSeeFriendlyInvisibles(packed.seeFriendlyInvisibles());
        playerTeam.setPlayerPrefix(packed.memberNamePrefix());
        playerTeam.setPlayerSuffix(packed.memberNameSuffix());
        playerTeam.setNameTagVisibility(packed.nameTagVisibility());
        playerTeam.setDeathMessageVisibility(packed.deathMessageVisibility());
        playerTeam.setCollisionRule(packed.collisionRule());
        for (final String string : packed.players()) {
            this.addPlayerToTeam(string, playerTeam);
        }
    }
    
    protected List<Objective.Packed> packObjectives() {
        return this.getObjectives().stream().map((Function<? super Objective, ? extends Objective.Packed>)Objective::pack).toList();
    }
    
    protected void loadObjective(final Objective.Packed packed) {
        this.addObjective(packed.name(), packed.criteria(), packed.displayName(), packed.renderType(), packed.displayAutoUpdate(), packed.numberFormat().orElse(null));
    }
    
    protected Map<DisplaySlot, String> packDisplaySlots() {
        final Map<DisplaySlot, String> map = new EnumMap<DisplaySlot, String>(DisplaySlot.class);
        for (final DisplaySlot displaySlot : DisplaySlot.values()) {
            final Objective displayObjective = this.getDisplayObjective(displaySlot);
            if (displayObjective != null) {
                map.put(displaySlot, displayObjective.getName());
            }
        }
        return map;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record PackedScore(String owner, String objective, Score.Packed score) {
        public static final Codec<PackedScore> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.fieldOf("Name").forGetter(PackedScore::owner), Codec.STRING.fieldOf("Objective").forGetter(PackedScore::objective), Score.Packed.MAP_CODEC.forGetter(PackedScore::score)).apply(instance, PackedScore::new));
        }
    }
}
