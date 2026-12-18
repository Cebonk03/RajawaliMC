// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import java.util.Iterator;
import com.google.common.base.Preconditions;
import net.kyori.adventure.util.Index;
import net.kyori.adventure.translation.Translatable;
import java.io.Serializable;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import com.google.common.collect.ImmutableList;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@SerializableAs("Firework")
public final class FireworkEffect implements ConfigurationSerializable
{
    private static final String FLICKER = "flicker";
    private static final String TRAIL = "trail";
    private static final String COLORS = "colors";
    private static final String FADE_COLORS = "fade-colors";
    private static final String TYPE = "type";
    private final boolean flicker;
    private final boolean trail;
    private final ImmutableList<Color> colors;
    private final ImmutableList<Color> fadeColors;
    private final Type type;
    private String string;
    
    @NotNull
    public static Builder builder() {
        return new Builder();
    }
    
    FireworkEffect(final boolean flicker, final boolean trail, @NotNull final ImmutableList<Color> colors, @NotNull final ImmutableList<Color> fadeColors, @NotNull final Type type) {
        this.string = null;
        this.flicker = flicker;
        this.trail = trail;
        this.colors = colors;
        this.fadeColors = fadeColors;
        this.type = type;
    }
    
    public boolean hasFlicker() {
        return this.flicker;
    }
    
    public boolean hasTrail() {
        return this.trail;
    }
    
    @NotNull
    public List<Color> getColors() {
        return this.colors;
    }
    
    @NotNull
    public List<Color> getFadeColors() {
        return this.fadeColors;
    }
    
    @NotNull
    public Type getType() {
        return this.type;
    }
    
    @NotNull
    public static ConfigurationSerializable deserialize(@NotNull final Map<String, Object> map) {
        final Type type = Type.valueOf(map.get("type"));
        return builder().flicker(map.get("flicker")).trail(map.get("trail")).withColor(map.get("colors")).withFade(map.get("fade-colors")).with(type).build();
    }
    
    @NotNull
    @Override
    public Map<String, Object> serialize() {
        return (Map<String, Object>)ImmutableMap.of("flicker", (Serializable)this.flicker, "trail", (Serializable)this.trail, "colors", (Serializable)this.colors, "fade-colors", (Serializable)this.fadeColors, "type", (Serializable)this.type.name());
    }
    
    @Override
    public String toString() {
        final String string = this.string;
        if (string == null) {
            return this.string = "FireworkEffect:" + String.valueOf(this.serialize());
        }
        return string;
    }
    
    @Override
    public int hashCode() {
        final int PRIME = 31;
        final int TRUE = 1231;
        final int FALSE = 1237;
        int hash = 1;
        hash = hash * 31 + (this.flicker ? 1231 : 1237);
        hash = hash * 31 + (this.trail ? 1231 : 1237);
        hash = hash * 31 + this.type.hashCode();
        hash = hash * 31 + this.colors.hashCode();
        hash = hash * 31 + this.fadeColors.hashCode();
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FireworkEffect)) {
            return false;
        }
        final FireworkEffect that = (FireworkEffect)obj;
        return this.flicker == that.flicker && this.trail == that.trail && this.type == that.type && this.colors.equals(that.colors) && this.fadeColors.equals(that.fadeColors);
    }
    
    public enum Type implements Translatable
    {
        BALL("small_ball"), 
        BALL_LARGE("large_ball"), 
        STAR("star"), 
        BURST("burst"), 
        CREEPER("creeper");
        
        public static final Index<String, Type> NAMES;
        private final String name;
        
        private Type(final String name) {
            this.name = name;
        }
        
        @NotNull
        @Override
        public String translationKey() {
            return "item.minecraft.firework_star.shape." + this.name;
        }
        
        static {
            NAMES = Index.create(Type.class, type -> type.name);
        }
    }
    
    public static final class Builder
    {
        boolean flicker;
        boolean trail;
        final ImmutableList.Builder<Color> colors;
        ImmutableList.Builder<Color> fadeColors;
        Type type;
        
        Builder() {
            this.flicker = false;
            this.trail = false;
            this.colors = ImmutableList.builder();
            this.fadeColors = null;
            this.type = Type.BALL;
        }
        
        @NotNull
        public Builder with(@NotNull final Type type) throws IllegalArgumentException {
            Preconditions.checkArgument(type != null, (Object)"Cannot have null type");
            this.type = type;
            return this;
        }
        
        @NotNull
        public Builder withFlicker() {
            this.flicker = true;
            return this;
        }
        
        @NotNull
        public Builder flicker(final boolean flicker) {
            this.flicker = flicker;
            return this;
        }
        
        @NotNull
        public Builder withTrail() {
            this.trail = true;
            return this;
        }
        
        @NotNull
        public Builder trail(final boolean trail) {
            this.trail = trail;
            return this;
        }
        
        @NotNull
        public Builder withColor(@NotNull final Color color) throws IllegalArgumentException {
            Preconditions.checkArgument(color != null, (Object)"Cannot have null color");
            this.colors.add(color);
            return this;
        }
        
        @NotNull
        public Builder withColor(@NotNull final Color... colors) throws IllegalArgumentException {
            Preconditions.checkArgument(colors != null, (Object)"Cannot have null colors");
            if (colors.length == 0) {
                return this;
            }
            final ImmutableList.Builder<Color> list = this.colors;
            for (final Color color : colors) {
                Preconditions.checkArgument(color != null, (Object)"Color cannot be null");
                list.add(color);
            }
            return this;
        }
        
        @NotNull
        public Builder withColor(@NotNull final Iterable<?> colors) throws IllegalArgumentException {
            Preconditions.checkArgument(colors != null, (Object)"Cannot have null colors");
            final ImmutableList.Builder<Color> list = this.colors;
            for (final Object color : colors) {
                if (!(color instanceof Color)) {
                    throw new IllegalArgumentException(String.valueOf(color) + " is not a Color in " + String.valueOf(colors));
                }
                list.add((Color)color);
            }
            return this;
        }
        
        @NotNull
        public Builder withFade(@NotNull final Color color) throws IllegalArgumentException {
            Preconditions.checkArgument(color != null, (Object)"Cannot have null color");
            if (this.fadeColors == null) {
                this.fadeColors = ImmutableList.builder();
            }
            this.fadeColors.add(color);
            return this;
        }
        
        @NotNull
        public Builder withFade(@NotNull final Color... colors) throws IllegalArgumentException {
            Preconditions.checkArgument(colors != null, (Object)"Cannot have null colors");
            if (colors.length == 0) {
                return this;
            }
            ImmutableList.Builder<Color> list = this.fadeColors;
            if (list == null) {
                final ImmutableList.Builder<Object> builder = ImmutableList.builder();
                this.fadeColors = (ImmutableList.Builder<Color>)builder;
                list = (ImmutableList.Builder<Color>)builder;
            }
            for (final Color color : colors) {
                Preconditions.checkArgument(color != null, (Object)"Color cannot be null");
                list.add(color);
            }
            return this;
        }
        
        @NotNull
        public Builder withFade(@NotNull final Iterable<?> colors) throws IllegalArgumentException {
            Preconditions.checkArgument(colors != null, (Object)"Cannot have null colors");
            ImmutableList.Builder<Color> list = this.fadeColors;
            if (list == null) {
                final ImmutableList.Builder<Object> builder = ImmutableList.builder();
                this.fadeColors = (ImmutableList.Builder<Color>)builder;
                list = (ImmutableList.Builder<Color>)builder;
            }
            for (final Object color : colors) {
                if (!(color instanceof Color)) {
                    throw new IllegalArgumentException(String.valueOf(color) + " is not a Color in " + String.valueOf(colors));
                }
                list.add((Color)color);
            }
            return this;
        }
        
        @NotNull
        public FireworkEffect build() {
            return new FireworkEffect(this.flicker, this.trail, this.colors.build(), (this.fadeColors == null) ? ImmutableList.of() : this.fadeColors.build(), this.type);
        }
    }
}
