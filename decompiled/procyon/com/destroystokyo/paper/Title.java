// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import org.bukkit.Bukkit;
import java.util.Iterator;
import java.util.Collection;
import org.bukkit.entity.Player;
import net.md_5.bungee.api.chat.TextComponent;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import net.md_5.bungee.api.chat.BaseComponent;

@Deprecated(since = "1.16.5")
public final class Title
{
    public static final int DEFAULT_FADE_IN = 20;
    public static final int DEFAULT_STAY = 200;
    public static final int DEFAULT_FADE_OUT = 20;
    private final BaseComponent[] title;
    private final BaseComponent[] subtitle;
    private final int fadeIn;
    private final int stay;
    private final int fadeOut;
    
    public Title(@NotNull final BaseComponent title) {
        this(title, null);
    }
    
    public Title(@NotNull final BaseComponent[] title) {
        this(title, null);
    }
    
    public Title(@NotNull final String title) {
        this(title, null);
    }
    
    public Title(@NotNull final BaseComponent title, @Nullable final BaseComponent subtitle) {
        this(title, subtitle, 20, 200, 20);
    }
    
    public Title(@NotNull final BaseComponent[] title, @Nullable final BaseComponent[] subtitle) {
        this(title, subtitle, 20, 200, 20);
    }
    
    public Title(@NotNull final String title, @Nullable final String subtitle) {
        this(title, subtitle, 20, 200, 20);
    }
    
    public Title(@NotNull final BaseComponent title, @Nullable final BaseComponent subtitle, final int fadeIn, final int stay, final int fadeOut) {
        this(new BaseComponent[] { Preconditions.checkNotNull(title, (Object)"title") }, (BaseComponent[])((subtitle == null) ? null : new BaseComponent[] { subtitle }), fadeIn, stay, fadeOut);
    }
    
    public Title(@Nullable final BaseComponent[] title, @NotNull final BaseComponent[] subtitle, final int fadeIn, final int stay, final int fadeOut) {
        Preconditions.checkArgument(fadeIn >= 0, "Negative fadeIn: %s", fadeIn);
        Preconditions.checkArgument(stay >= 0, "Negative stay: %s", stay);
        Preconditions.checkArgument(fadeOut >= 0, "Negative fadeOut: %s", fadeOut);
        this.title = Preconditions.checkNotNull(title, (Object)"title");
        this.subtitle = subtitle;
        this.fadeIn = fadeIn;
        this.stay = stay;
        this.fadeOut = fadeOut;
    }
    
    public Title(@NotNull final String title, @Nullable final String subtitle, final int fadeIn, final int stay, final int fadeOut) {
        this(TextComponent.fromLegacyText(Preconditions.checkNotNull(title, (Object)"title")), (BaseComponent[])((subtitle == null) ? null : TextComponent.fromLegacyText(subtitle)), fadeIn, stay, fadeOut);
    }
    
    @NotNull
    public BaseComponent[] getTitle() {
        return this.title;
    }
    
    @Nullable
    public BaseComponent[] getSubtitle() {
        return this.subtitle;
    }
    
    public int getFadeIn() {
        return this.fadeIn;
    }
    
    public int getStay() {
        return this.stay;
    }
    
    public int getFadeOut() {
        return this.fadeOut;
    }
    
    public void send(@NotNull final Player player) {
        player.sendTitle(this);
    }
    
    public void send(@NotNull final Collection<? extends Player> players) {
        for (final Player player : players) {
            player.sendTitle(this);
        }
    }
    
    public void send(@NotNull final Player[] players) {
        for (final Player player : players) {
            player.sendTitle(this);
        }
    }
    
    public void broadcast() {
        this.send(Bukkit.getOnlinePlayers());
    }
    
    @NotNull
    public static Builder builder() {
        return new Builder();
    }
    
    public static final class Builder
    {
        private BaseComponent[] title;
        private BaseComponent[] subtitle;
        private int fadeIn;
        private int stay;
        private int fadeOut;
        
        public Builder() {
            this.fadeIn = 20;
            this.stay = 200;
            this.fadeOut = 20;
        }
        
        @NotNull
        public Builder title(@NotNull final BaseComponent title) {
            return this.title(new BaseComponent[] { Preconditions.checkNotNull(title, (Object)"title") });
        }
        
        @NotNull
        public Builder title(@NotNull final BaseComponent[] title) {
            this.title = Preconditions.checkNotNull(title, (Object)"title");
            return this;
        }
        
        @NotNull
        public Builder title(@NotNull final String title) {
            return this.title(TextComponent.fromLegacyText(Preconditions.checkNotNull(title, (Object)"title")));
        }
        
        @NotNull
        public Builder subtitle(@Nullable final BaseComponent subtitle) {
            return this.subtitle((BaseComponent[])((subtitle == null) ? null : new BaseComponent[] { subtitle }));
        }
        
        @NotNull
        public Builder subtitle(@Nullable final BaseComponent[] subtitle) {
            this.subtitle = subtitle;
            return this;
        }
        
        @NotNull
        public Builder subtitle(@Nullable final String subtitle) {
            return this.subtitle((BaseComponent[])((subtitle == null) ? null : TextComponent.fromLegacyText(subtitle)));
        }
        
        @NotNull
        public Builder fadeIn(final int fadeIn) {
            Preconditions.checkArgument(fadeIn >= 0, "Negative fadeIn: %s", fadeIn);
            this.fadeIn = fadeIn;
            return this;
        }
        
        @NotNull
        public Builder stay(final int stay) {
            Preconditions.checkArgument(stay >= 0, "Negative stay: %s", stay);
            this.stay = stay;
            return this;
        }
        
        @NotNull
        public Builder fadeOut(final int fadeOut) {
            Preconditions.checkArgument(fadeOut >= 0, "Negative fadeOut: %s", fadeOut);
            this.fadeOut = fadeOut;
            return this;
        }
        
        @NotNull
        public Title build() {
            Preconditions.checkState(this.title != null, (Object)"Title not specified");
            return new Title(this.title, this.subtitle, this.fadeIn, this.stay, this.fadeOut);
        }
    }
}
