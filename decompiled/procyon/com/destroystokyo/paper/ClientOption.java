// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import java.util.Locale;
import net.kyori.adventure.util.Index;
import net.kyori.adventure.translation.Translatable;
import org.bukkit.inventory.MainHand;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ClientOption<T>
{
    public static final ClientOption<SkinParts> SKIN_PARTS;
    public static final ClientOption<Boolean> CHAT_COLORS_ENABLED;
    public static final ClientOption<ChatVisibility> CHAT_VISIBILITY;
    public static final ClientOption<String> LOCALE;
    public static final ClientOption<MainHand> MAIN_HAND;
    public static final ClientOption<Integer> VIEW_DISTANCE;
    public static final ClientOption<Boolean> TEXT_FILTERING_ENABLED;
    public static final ClientOption<Boolean> ALLOW_SERVER_LISTINGS;
    public static final ClientOption<ParticleVisibility> PARTICLE_VISIBILITY;
    private final Class<T> type;
    
    private ClientOption(final Class<T> type) {
        this.type = type;
    }
    
    public Class<T> getType() {
        return this.type;
    }
    
    static {
        SKIN_PARTS = new ClientOption<SkinParts>(SkinParts.class);
        CHAT_COLORS_ENABLED = new ClientOption<Boolean>(Boolean.class);
        CHAT_VISIBILITY = new ClientOption<ChatVisibility>(ChatVisibility.class);
        LOCALE = new ClientOption<String>(String.class);
        MAIN_HAND = new ClientOption<MainHand>(MainHand.class);
        VIEW_DISTANCE = new ClientOption<Integer>(Integer.class);
        TEXT_FILTERING_ENABLED = new ClientOption<Boolean>(Boolean.class);
        ALLOW_SERVER_LISTINGS = new ClientOption<Boolean>(Boolean.class);
        PARTICLE_VISIBILITY = new ClientOption<ParticleVisibility>(ParticleVisibility.class);
    }
    
    public enum ChatVisibility implements Translatable
    {
        FULL("options.chat.visibility.full"), 
        SYSTEM("options.chat.visibility.system"), 
        HIDDEN("options.chat.visibility.hidden"), 
        @Deprecated(since = "1.15.2", forRemoval = true)
        UNKNOWN("unknown");
        
        public static final Index<String, ChatVisibility> NAMES;
        private final String translationKey;
        
        private ChatVisibility(final String translationKey) {
            this.translationKey = translationKey;
        }
        
        @Override
        public String translationKey() {
            if (this == ChatVisibility.UNKNOWN) {
                throw new UnsupportedOperationException(this.name() + " doesn't have a translation key");
            }
            return this.translationKey;
        }
        
        static {
            NAMES = Index.create(ChatVisibility.class, chatVisibility -> chatVisibility.name().toLowerCase(Locale.ENGLISH));
        }
    }
    
    public enum ParticleVisibility implements Translatable
    {
        ALL("options.particles.all"), 
        DECREASED("options.particles.decreased"), 
        MINIMAL("options.particles.minimal");
        
        public static final Index<String, ParticleVisibility> NAMES;
        private final String translationKey;
        
        private ParticleVisibility(final String translationKey) {
            this.translationKey = translationKey;
        }
        
        @Override
        public String translationKey() {
            return this.translationKey;
        }
        
        static {
            NAMES = Index.create(ParticleVisibility.class, particleVisibility -> particleVisibility.name().toLowerCase(Locale.ENGLISH));
        }
    }
}
