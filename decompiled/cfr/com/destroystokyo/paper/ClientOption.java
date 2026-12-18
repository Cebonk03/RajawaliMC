/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper;

import com.destroystokyo.paper.SkinParts;
import java.util.Locale;
import net.kyori.adventure.translation.Translatable;
import net.kyori.adventure.util.Index;
import org.bukkit.inventory.MainHand;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ClientOption<T> {
    public static final ClientOption<SkinParts> SKIN_PARTS = new ClientOption<SkinParts>(SkinParts.class);
    public static final ClientOption<Boolean> CHAT_COLORS_ENABLED = new ClientOption<Boolean>(Boolean.class);
    public static final ClientOption<ChatVisibility> CHAT_VISIBILITY = new ClientOption<ChatVisibility>(ChatVisibility.class);
    public static final ClientOption<String> LOCALE = new ClientOption<String>(String.class);
    public static final ClientOption<MainHand> MAIN_HAND = new ClientOption<MainHand>(MainHand.class);
    public static final ClientOption<Integer> VIEW_DISTANCE = new ClientOption<Integer>(Integer.class);
    public static final ClientOption<Boolean> TEXT_FILTERING_ENABLED = new ClientOption<Boolean>(Boolean.class);
    public static final ClientOption<Boolean> ALLOW_SERVER_LISTINGS = new ClientOption<Boolean>(Boolean.class);
    public static final ClientOption<ParticleVisibility> PARTICLE_VISIBILITY = new ClientOption<ParticleVisibility>(ParticleVisibility.class);
    private final Class<T> type;
    private static transient /* synthetic */ String nqdVrHmGcU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClientOption(Class<T> type) {
        this.type = type;
    }

    public Class<T> getType() {
        return this.type;
    }

    public static enum ChatVisibility implements Translatable
    {
        FULL("options.chat.visibility.full"),
        SYSTEM("options.chat.visibility.system"),
        HIDDEN("options.chat.visibility.hidden"),
        UNKNOWN("unknown");

        public static final Index<String, ChatVisibility> NAMES;
        private final String translationKey;

        private ChatVisibility(String translationKey) {
            this.translationKey = translationKey;
        }

        @Override
        public String translationKey() {
            if (this == UNKNOWN) {
                throw new UnsupportedOperationException(this.name() + " doesn't have a translation key");
            }
            return this.translationKey;
        }

        static {
            NAMES = Index.create(ChatVisibility.class, chatVisibility -> chatVisibility.name().toLowerCase(Locale.ENGLISH));
        }
    }

    public static enum ParticleVisibility implements Translatable
    {
        ALL("options.particles.all"),
        DECREASED("options.particles.decreased"),
        MINIMAL("options.particles.minimal");

        public static final Index<String, ParticleVisibility> NAMES;
        private final String translationKey;

        private ParticleVisibility(String translationKey) {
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

