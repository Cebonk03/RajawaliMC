// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores.criteria;

import net.minecraft.util.StringRepresentable;
import net.minecraft.ChatFormatting;
import com.google.common.collect.Maps;
import com.mojang.serialization.DataResult;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.stats.StatType;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Optional;
import java.util.Collection;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import com.mojang.serialization.Codec;
import java.util.Map;

public class ObjectiveCriteria
{
    private static final Map<String, ObjectiveCriteria> CUSTOM_CRITERIA;
    public static final Map<String, ObjectiveCriteria> CRITERIA_CACHE;
    public static final Codec<ObjectiveCriteria> CODEC;
    public static final ObjectiveCriteria DUMMY;
    public static final ObjectiveCriteria TRIGGER;
    public static final ObjectiveCriteria DEATH_COUNT;
    public static final ObjectiveCriteria KILL_COUNT_PLAYERS;
    public static final ObjectiveCriteria KILL_COUNT_ALL;
    public static final ObjectiveCriteria HEALTH;
    public static final ObjectiveCriteria FOOD;
    public static final ObjectiveCriteria AIR;
    public static final ObjectiveCriteria ARMOR;
    public static final ObjectiveCriteria EXPERIENCE;
    public static final ObjectiveCriteria LEVEL;
    public static final ObjectiveCriteria[] TEAM_KILL;
    public static final ObjectiveCriteria[] KILLED_BY_TEAM;
    private final String name;
    private final boolean readOnly;
    private final RenderType renderType;
    
    private static ObjectiveCriteria registerCustom(final String name, final boolean readOnly, final RenderType renderType) {
        final ObjectiveCriteria objectiveCriteria = new ObjectiveCriteria(name, readOnly, renderType);
        ObjectiveCriteria.CUSTOM_CRITERIA.put(name, objectiveCriteria);
        return objectiveCriteria;
    }
    
    private static ObjectiveCriteria registerCustom(final String name) {
        return registerCustom(name, false, RenderType.INTEGER);
    }
    
    protected ObjectiveCriteria(final String name) {
        this(name, false, RenderType.INTEGER);
    }
    
    protected ObjectiveCriteria(final String name, final boolean readOnly, final RenderType renderType) {
        this.name = name;
        this.readOnly = readOnly;
        this.renderType = renderType;
        ObjectiveCriteria.CRITERIA_CACHE.put(name, this);
    }
    
    public static Set<String> getCustomCriteriaNames() {
        return (Set<String>)ImmutableSet.copyOf((Collection<?>)ObjectiveCriteria.CUSTOM_CRITERIA.keySet());
    }
    
    public static Optional<ObjectiveCriteria> byName(final String name) {
        final ObjectiveCriteria objectiveCriteria = ObjectiveCriteria.CRITERIA_CACHE.get(name);
        if (objectiveCriteria != null) {
            return Optional.of(objectiveCriteria);
        }
        final int index = name.indexOf(58);
        return (index < 0) ? Optional.empty() : BuiltInRegistries.STAT_TYPE.getOptional(Identifier.bySeparator(name.substring(0, index), '.')).flatMap(statType -> getStat((StatType<Object>)statType, Identifier.bySeparator(name.substring(index + 1), '.')));
    }
    
    private static <T> Optional<ObjectiveCriteria> getStat(final StatType<T> statType, final Identifier key) {
        final Optional<T> optional = statType.getRegistry().getOptional(key);
        Objects.requireNonNull(statType);
        return (Optional<ObjectiveCriteria>)optional.map((Function<? super T, ?>)statType::get);
    }
    
    public String getName() {
        return this.name;
    }
    
    public boolean isReadOnly() {
        return this.readOnly;
    }
    
    public RenderType getDefaultRenderType() {
        return this.renderType;
    }
    
    static {
        CUSTOM_CRITERIA = Maps.newHashMap();
        CRITERIA_CACHE = Maps.newHashMap();
        CODEC = Codec.STRING.comapFlatMap(string -> byName(string).map((Function<? super ObjectiveCriteria, ? extends DataResult<Object>>)DataResult::success).orElse(DataResult.error(() -> "No scoreboard criteria with name: " + string)), (Function<? super ObjectiveCriteria, ?>)ObjectiveCriteria::getName);
        DUMMY = registerCustom("dummy");
        TRIGGER = registerCustom("trigger");
        DEATH_COUNT = registerCustom("deathCount");
        KILL_COUNT_PLAYERS = registerCustom("playerKillCount");
        KILL_COUNT_ALL = registerCustom("totalKillCount");
        HEALTH = registerCustom("health", true, RenderType.HEARTS);
        FOOD = registerCustom("food", true, RenderType.INTEGER);
        AIR = registerCustom("air", true, RenderType.INTEGER);
        ARMOR = registerCustom("armor", true, RenderType.INTEGER);
        EXPERIENCE = registerCustom("xp", true, RenderType.INTEGER);
        LEVEL = registerCustom("level", true, RenderType.INTEGER);
        TEAM_KILL = new ObjectiveCriteria[] { registerCustom("teamkill." + ChatFormatting.BLACK.getName()), registerCustom("teamkill." + ChatFormatting.DARK_BLUE.getName()), registerCustom("teamkill." + ChatFormatting.DARK_GREEN.getName()), registerCustom("teamkill." + ChatFormatting.DARK_AQUA.getName()), registerCustom("teamkill." + ChatFormatting.DARK_RED.getName()), registerCustom("teamkill." + ChatFormatting.DARK_PURPLE.getName()), registerCustom("teamkill." + ChatFormatting.GOLD.getName()), registerCustom("teamkill." + ChatFormatting.GRAY.getName()), registerCustom("teamkill." + ChatFormatting.DARK_GRAY.getName()), registerCustom("teamkill." + ChatFormatting.BLUE.getName()), registerCustom("teamkill." + ChatFormatting.GREEN.getName()), registerCustom("teamkill." + ChatFormatting.AQUA.getName()), registerCustom("teamkill." + ChatFormatting.RED.getName()), registerCustom("teamkill." + ChatFormatting.LIGHT_PURPLE.getName()), registerCustom("teamkill." + ChatFormatting.YELLOW.getName()), registerCustom("teamkill." + ChatFormatting.WHITE.getName()) };
        KILLED_BY_TEAM = new ObjectiveCriteria[] { registerCustom("killedByTeam." + ChatFormatting.BLACK.getName()), registerCustom("killedByTeam." + ChatFormatting.DARK_BLUE.getName()), registerCustom("killedByTeam." + ChatFormatting.DARK_GREEN.getName()), registerCustom("killedByTeam." + ChatFormatting.DARK_AQUA.getName()), registerCustom("killedByTeam." + ChatFormatting.DARK_RED.getName()), registerCustom("killedByTeam." + ChatFormatting.DARK_PURPLE.getName()), registerCustom("killedByTeam." + ChatFormatting.GOLD.getName()), registerCustom("killedByTeam." + ChatFormatting.GRAY.getName()), registerCustom("killedByTeam." + ChatFormatting.DARK_GRAY.getName()), registerCustom("killedByTeam." + ChatFormatting.BLUE.getName()), registerCustom("killedByTeam." + ChatFormatting.GREEN.getName()), registerCustom("killedByTeam." + ChatFormatting.AQUA.getName()), registerCustom("killedByTeam." + ChatFormatting.RED.getName()), registerCustom("killedByTeam." + ChatFormatting.LIGHT_PURPLE.getName()), registerCustom("killedByTeam." + ChatFormatting.YELLOW.getName()), registerCustom("killedByTeam." + ChatFormatting.WHITE.getName()) };
    }
    
    public enum RenderType implements StringRepresentable
    {
        INTEGER("integer"), 
        HEARTS("hearts");
        
        private final String id;
        public static final EnumCodec<RenderType> CODEC;
        
        private RenderType(final String id) {
            this.id = id;
        }
        
        public String getId() {
            return this.id;
        }
        
        @Override
        public String getSerializedName() {
            return this.id;
        }
        
        public static RenderType byId(final String renderType) {
            return RenderType.CODEC.byName(renderType, RenderType.INTEGER);
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(RenderType::values);
        }
    }
}
