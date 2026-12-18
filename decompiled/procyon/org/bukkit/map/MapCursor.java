// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.map;

import com.google.common.collect.Lists;
import java.util.Locale;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Keyed;
import org.bukkit.util.OldEnum;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.Component;

public final class MapCursor
{
    private byte x;
    private byte y;
    private byte direction;
    private boolean visible;
    private Component caption;
    private Type type;
    
    @Deprecated(since = "1.6.2")
    public MapCursor(final byte x, final byte y, final byte direction, final byte type, final boolean visible) {
        this(x, y, direction, type, visible, (String)null);
    }
    
    public MapCursor(final byte x, final byte y, final byte direction, @NotNull final Type type, final boolean visible) {
        this(x, y, direction, type, visible, (String)null);
    }
    
    @Deprecated(since = "1.13")
    public MapCursor(final byte x, final byte y, final byte direction, final byte type, final boolean visible, @Nullable final String caption) {
        this.x = x;
        this.y = y;
        this.setDirection(direction);
        this.setRawType(type);
        this.visible = visible;
        this.caption = ((caption == null) ? null : LegacyComponentSerializer.legacySection().deserialize(caption));
    }
    
    @Deprecated
    public MapCursor(final byte x, final byte y, final byte direction, final byte type, final boolean visible, final Component caption) {
        this.x = x;
        this.y = y;
        this.visible = visible;
        this.caption = caption;
        this.setDirection(direction);
        this.setRawType(type);
    }
    
    public MapCursor(final byte x, final byte y, final byte direction, @NotNull final Type type, final boolean visible, final Component caption) {
        this.x = x;
        this.y = y;
        this.visible = visible;
        this.caption = caption;
        this.setDirection(direction);
        this.setType(type);
    }
    
    public MapCursor(final byte x, final byte y, final byte direction, @NotNull final Type type, final boolean visible, @Nullable final String caption) {
        this.x = x;
        this.y = y;
        this.setDirection(direction);
        this.type = type;
        this.visible = visible;
        this.caption = ((caption == null) ? null : LegacyComponentSerializer.legacySection().deserialize(caption));
    }
    
    public byte getX() {
        return this.x;
    }
    
    public byte getY() {
        return this.y;
    }
    
    public byte getDirection() {
        return this.direction;
    }
    
    @NotNull
    public Type getType() {
        return this.type;
    }
    
    @ApiStatus.Internal
    public byte getRawType() {
        return this.type.getValue();
    }
    
    public boolean isVisible() {
        return this.visible;
    }
    
    public void setX(final byte x) {
        this.x = x;
    }
    
    public void setY(final byte y) {
        this.y = y;
    }
    
    public void setDirection(final byte direction) {
        Preconditions.checkArgument(direction >= 0 && direction <= 15, "direction must be between 0 and 15 but is %s", direction);
        this.direction = direction;
    }
    
    public void setType(@NotNull final Type type) {
        this.type = type;
    }
    
    @Deprecated(since = "1.6.2", forRemoval = true)
    public void setRawType(final byte type) {
        final Type enumType = Type.byValue(type);
        Preconditions.checkArgument(enumType != null, "Unknown type by id %s", type);
        this.type = enumType;
    }
    
    public void setVisible(final boolean visible) {
        this.visible = visible;
    }
    
    public Component caption() {
        return this.caption;
    }
    
    public void caption(final Component caption) {
        this.caption = caption;
    }
    
    @Deprecated
    @Nullable
    public String getCaption() {
        return (this.caption == null) ? null : LegacyComponentSerializer.legacySection().serialize(this.caption);
    }
    
    @Deprecated
    public void setCaption(@Nullable final String caption) {
        this.caption = ((caption == null) ? null : LegacyComponentSerializer.legacySection().deserialize(caption));
    }
    
    public interface Type extends OldEnum<Type>, Keyed
    {
        public static final Type BANNER_BLACK = getType("banner_black");
        public static final Type BANNER_BLUE = getType("banner_blue");
        public static final Type BANNER_BROWN = getType("banner_brown");
        public static final Type BANNER_CYAN = getType("banner_cyan");
        public static final Type BANNER_GRAY = getType("banner_gray");
        public static final Type BANNER_GREEN = getType("banner_green");
        public static final Type BANNER_LIGHT_BLUE = getType("banner_light_blue");
        public static final Type BANNER_LIGHT_GRAY = getType("banner_light_gray");
        public static final Type BANNER_LIME = getType("banner_lime");
        public static final Type BANNER_MAGENTA = getType("banner_magenta");
        public static final Type BANNER_ORANGE = getType("banner_orange");
        public static final Type BANNER_PINK = getType("banner_pink");
        public static final Type BANNER_PURPLE = getType("banner_purple");
        public static final Type BANNER_RED = getType("banner_red");
        public static final Type BANNER_WHITE = getType("banner_white");
        public static final Type BANNER_YELLOW = getType("banner_yellow");
        public static final Type BLUE_MARKER = getType("blue_marker");
        public static final Type FRAME = getType("frame");
        public static final Type JUNGLE_TEMPLE = getType("jungle_temple");
        public static final Type MANSION = getType("mansion");
        public static final Type MONUMENT = getType("monument");
        public static final Type PLAYER = getType("player");
        public static final Type PLAYER_OFF_LIMITS = getType("player_off_limits");
        public static final Type PLAYER_OFF_MAP = getType("player_off_map");
        public static final Type RED_MARKER = getType("red_marker");
        public static final Type RED_X = getType("red_x");
        public static final Type SWAMP_HUT = getType("swamp_hut");
        public static final Type TARGET_POINT = getType("target_point");
        public static final Type TARGET_X = getType("target_x");
        public static final Type TRIAL_CHAMBERS = getType("trial_chambers");
        public static final Type VILLAGE_DESERT = getType("village_desert");
        public static final Type VILLAGE_PLAINS = getType("village_plains");
        public static final Type VILLAGE_SAVANNA = getType("village_savanna");
        public static final Type VILLAGE_SNOWY = getType("village_snowy");
        public static final Type VILLAGE_TAIGA = getType("village_taiga");
        
        @NotNull
        default Type getType(@NotNull final String key) {
            return Registry.MAP_DECORATION_TYPE.getOrThrow(NamespacedKey.minecraft(key));
        }
        
        @ApiStatus.Internal
        byte getValue();
        
        @ApiStatus.Internal
        @Nullable
        default Type byValue(final byte value) {
            for (final Type t : values()) {
                if (t.getValue() == value) {
                    return t;
                }
            }
            return null;
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
        default Type valueOf(@NotNull final String name) {
            final Type type = Registry.MAP_DECORATION_TYPE.get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
            Preconditions.checkArgument(type != null, "No Type found with the name %s", name);
            return type;
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
        default Type[] values() {
            return Lists.newArrayList((Iterable<?>)Registry.MAP_DECORATION_TYPE).toArray(new Type[0]);
        }
    }
}
