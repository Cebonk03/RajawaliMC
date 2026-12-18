// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.kinds.Applicative;
import io.papermc.paper.util.PaperCodecs;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.CommonComponents;
import com.google.common.collect.Sets;
import net.minecraft.network.chat.Style;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import java.util.Set;

public class PlayerTeam extends Team
{
    private static final int BIT_FRIENDLY_FIRE = 0;
    private static final int BIT_SEE_INVISIBLES = 1;
    private final Scoreboard scoreboard;
    private final String name;
    private final Set<String> players;
    private Component displayName;
    private Component playerPrefix;
    private Component playerSuffix;
    private boolean allowFriendlyFire;
    private boolean seeFriendlyInvisibles;
    private Visibility nameTagVisibility;
    private Visibility deathMessageVisibility;
    private ChatFormatting color;
    private CollisionRule collisionRule;
    private final Style displayNameStyle;
    
    public PlayerTeam(final Scoreboard scoreboard, final String name) {
        this.players = (Set<String>)Sets.newHashSet();
        this.playerPrefix = CommonComponents.EMPTY;
        this.playerSuffix = CommonComponents.EMPTY;
        this.allowFriendlyFire = true;
        this.seeFriendlyInvisibles = true;
        this.nameTagVisibility = Visibility.ALWAYS;
        this.deathMessageVisibility = Visibility.ALWAYS;
        this.color = ChatFormatting.RESET;
        this.collisionRule = CollisionRule.ALWAYS;
        this.scoreboard = scoreboard;
        this.name = name;
        this.displayName = Component.literal(name);
        this.displayNameStyle = Style.EMPTY.withInsertion(name).withHoverEvent(new HoverEvent.ShowText(Component.literal(name)));
    }
    
    public Packed pack() {
        return new Packed(this.name, Optional.of(this.displayName), (this.color != ChatFormatting.RESET) ? Optional.of(this.color) : Optional.empty(), this.allowFriendlyFire, this.seeFriendlyInvisibles, this.playerPrefix, this.playerSuffix, this.nameTagVisibility, this.deathMessageVisibility, this.collisionRule, List.copyOf((Collection<? extends String>)this.players));
    }
    
    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }
    
    @Override
    public String getName() {
        return this.name;
    }
    
    public Component getDisplayName() {
        return this.displayName;
    }
    
    public MutableComponent getFormattedDisplayName() {
        final MutableComponent mutableComponent = ComponentUtils.wrapInSquareBrackets(this.displayName.copy().withStyle(this.displayNameStyle));
        final ChatFormatting color = this.getColor();
        if (color != ChatFormatting.RESET) {
            mutableComponent.withStyle(color);
        }
        return mutableComponent;
    }
    
    public void setDisplayName(final Component name) {
        if (name == null) {
            throw new IllegalArgumentException("Name cannot be null");
        }
        this.displayName = name;
        this.scoreboard.onTeamChanged(this);
    }
    
    public void setPlayerPrefix(final Component playerPrefix) {
        this.playerPrefix = ((playerPrefix == null) ? CommonComponents.EMPTY : playerPrefix);
        this.scoreboard.onTeamChanged(this);
    }
    
    public Component getPlayerPrefix() {
        return this.playerPrefix;
    }
    
    public void setPlayerSuffix(final Component playerSuffix) {
        this.playerSuffix = ((playerSuffix == null) ? CommonComponents.EMPTY : playerSuffix);
        this.scoreboard.onTeamChanged(this);
    }
    
    public Component getPlayerSuffix() {
        return this.playerSuffix;
    }
    
    @Override
    public Collection<String> getPlayers() {
        return this.players;
    }
    
    @Override
    public MutableComponent getFormattedName(final Component name) {
        final MutableComponent mutableComponent = Component.empty().append(this.playerPrefix).append(name).append(this.playerSuffix);
        final ChatFormatting color = this.getColor();
        if (color != ChatFormatting.RESET) {
            mutableComponent.withStyle(color);
        }
        return mutableComponent;
    }
    
    public static MutableComponent formatNameForTeam(final Team team, final Component playerName) {
        return (team == null) ? playerName.copy() : team.getFormattedName(playerName);
    }
    
    @Override
    public boolean isAllowFriendlyFire() {
        return this.allowFriendlyFire;
    }
    
    public void setAllowFriendlyFire(final boolean friendlyFire) {
        this.allowFriendlyFire = friendlyFire;
        this.scoreboard.onTeamChanged(this);
    }
    
    @Override
    public boolean canSeeFriendlyInvisibles() {
        return this.seeFriendlyInvisibles;
    }
    
    public void setSeeFriendlyInvisibles(final boolean friendlyInvisibles) {
        this.seeFriendlyInvisibles = friendlyInvisibles;
        this.scoreboard.onTeamChanged(this);
    }
    
    @Override
    public Visibility getNameTagVisibility() {
        return this.nameTagVisibility;
    }
    
    @Override
    public Visibility getDeathMessageVisibility() {
        return this.deathMessageVisibility;
    }
    
    public void setNameTagVisibility(final Visibility visibility) {
        this.nameTagVisibility = visibility;
        this.scoreboard.onTeamChanged(this);
    }
    
    public void setDeathMessageVisibility(final Visibility visibility) {
        this.deathMessageVisibility = visibility;
        this.scoreboard.onTeamChanged(this);
    }
    
    @Override
    public CollisionRule getCollisionRule() {
        return this.collisionRule;
    }
    
    public void setCollisionRule(final CollisionRule rule) {
        this.collisionRule = rule;
        this.scoreboard.onTeamChanged(this);
    }
    
    public int packOptions() {
        int i = 0;
        if (this.isAllowFriendlyFire()) {
            i |= 0x1;
        }
        if (this.canSeeFriendlyInvisibles()) {
            i |= 0x2;
        }
        return i;
    }
    
    public void unpackOptions(final int flags) {
        this.setAllowFriendlyFire((flags & 0x1) > 0);
        this.setSeeFriendlyInvisibles((flags & 0x2) > 0);
    }
    
    public void setColor(final ChatFormatting color) {
        this.color = color;
        this.scoreboard.onTeamChanged(this);
    }
    
    @Override
    public ChatFormatting getColor() {
        return this.color;
    }
    
    record Packed(String name, Optional<Component> displayName, Optional<ChatFormatting> color, boolean allowFriendlyFire, boolean seeFriendlyInvisibles, Component memberNamePrefix, Component memberNameSuffix, Visibility nameTagVisibility, Visibility deathMessageVisibility, CollisionRule collisionRule, List<String> players) {
        public static final Codec<Packed> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.fieldOf("Name").forGetter(Packed::name), ComponentSerialization.CODEC.optionalFieldOf("DisplayName").forGetter(Packed::displayName), PaperCodecs.lenientCodec("TeamColor", ChatFormatting.COLOR_CODEC).forGetter(Packed::color), Codec.BOOL.optionalFieldOf("AllowFriendlyFire", true).forGetter(Packed::allowFriendlyFire), Codec.BOOL.optionalFieldOf("SeeFriendlyInvisibles", true).forGetter(Packed::seeFriendlyInvisibles), ComponentSerialization.CODEC.optionalFieldOf("MemberNamePrefix", CommonComponents.EMPTY).forGetter(Packed::memberNamePrefix), ComponentSerialization.CODEC.optionalFieldOf("MemberNameSuffix", CommonComponents.EMPTY).forGetter(Packed::memberNameSuffix), Visibility.CODEC.optionalFieldOf("NameTagVisibility", Visibility.ALWAYS).forGetter(Packed::nameTagVisibility), Visibility.CODEC.optionalFieldOf("DeathMessageVisibility", Visibility.ALWAYS).forGetter(Packed::deathMessageVisibility), CollisionRule.CODEC.optionalFieldOf("CollisionRule", CollisionRule.ALWAYS).forGetter(Packed::collisionRule), Codec.STRING.listOf().optionalFieldOf("Players", List.of()).forGetter(Packed::players)).apply(instance, Packed::new));
        }
    }
}
