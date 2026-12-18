/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import com.mojang.serialization.Codec;
import io.papermc.paper.adventure.PaperAdventure;
import java.util.UUID;
import net.kyori.adventure.bossbar.BossBar;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public abstract class BossEvent {
    private final UUID id;
    public Component name;
    protected float progress;
    public BossBarColor color;
    public BossBarOverlay overlay;
    protected boolean darkenScreen;
    protected boolean playBossMusic;
    protected boolean createWorldFog;
    public BossBar adventure;

    public BossEvent(UUID id, Component name, BossBarColor color, BossBarOverlay overlay) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.overlay = overlay;
        this.progress = 1.0f;
    }

    public UUID getId() {
        return this.id;
    }

    public Component getName() {
        if (this.adventure != null) {
            return PaperAdventure.asVanilla(this.adventure.name());
        }
        return this.name;
    }

    public void setName(Component name) {
        if (this.adventure != null) {
            this.adventure.name(PaperAdventure.asAdventure(name));
        }
        this.name = name;
    }

    public float getProgress() {
        if (this.adventure != null) {
            return this.adventure.progress();
        }
        return this.progress;
    }

    public void setProgress(float progress) {
        if (this.adventure != null) {
            this.adventure.progress(progress);
        }
        this.progress = progress;
    }

    public BossBarColor getColor() {
        if (this.adventure != null) {
            return PaperAdventure.asVanilla(this.adventure.color());
        }
        return this.color;
    }

    public void setColor(BossBarColor color) {
        if (this.adventure != null) {
            this.adventure.color(PaperAdventure.asAdventure(color));
        }
        this.color = color;
    }

    public BossBarOverlay getOverlay() {
        if (this.adventure != null) {
            return PaperAdventure.asVanilla(this.adventure.overlay());
        }
        return this.overlay;
    }

    public void setOverlay(BossBarOverlay overlay) {
        if (this.adventure != null) {
            this.adventure.overlay(PaperAdventure.asAdventure(overlay));
        }
        this.overlay = overlay;
    }

    public boolean shouldDarkenScreen() {
        if (this.adventure != null) {
            return this.adventure.hasFlag(BossBar.Flag.DARKEN_SCREEN);
        }
        return this.darkenScreen;
    }

    public BossEvent setDarkenScreen(boolean darkenSky) {
        if (this.adventure != null) {
            PaperAdventure.setFlag(this.adventure, BossBar.Flag.DARKEN_SCREEN, darkenSky);
        }
        this.darkenScreen = darkenSky;
        return this;
    }

    public boolean shouldPlayBossMusic() {
        if (this.adventure != null) {
            return this.adventure.hasFlag(BossBar.Flag.PLAY_BOSS_MUSIC);
        }
        return this.playBossMusic;
    }

    public BossEvent setPlayBossMusic(boolean playEndBossMusic) {
        if (this.adventure != null) {
            PaperAdventure.setFlag(this.adventure, BossBar.Flag.PLAY_BOSS_MUSIC, playEndBossMusic);
        }
        this.playBossMusic = playEndBossMusic;
        return this;
    }

    public BossEvent setCreateWorldFog(boolean createFog) {
        if (this.adventure != null) {
            PaperAdventure.setFlag(this.adventure, BossBar.Flag.CREATE_WORLD_FOG, createFog);
        }
        this.createWorldFog = createFog;
        return this;
    }

    public boolean shouldCreateWorldFog() {
        if (this.adventure != null) {
            return this.adventure.hasFlag(BossBar.Flag.CREATE_WORLD_FOG);
        }
        return this.createWorldFog;
    }

    public static enum BossBarColor implements StringRepresentable
    {
        PINK("pink", ChatFormatting.RED),
        BLUE("blue", ChatFormatting.BLUE),
        RED("red", ChatFormatting.DARK_RED),
        GREEN("green", ChatFormatting.GREEN),
        YELLOW("yellow", ChatFormatting.YELLOW),
        PURPLE("purple", ChatFormatting.DARK_BLUE),
        WHITE("white", ChatFormatting.WHITE);

        public static final Codec<BossBarColor> CODEC;
        private final String name;
        private final ChatFormatting formatting;

        private BossBarColor(String name, ChatFormatting formatting) {
            this.name = name;
            this.formatting = formatting;
        }

        public ChatFormatting getFormatting() {
            return this.formatting;
        }

        public String getName() {
            return this.name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        static {
            CODEC = StringRepresentable.fromEnum(BossBarColor::values);
        }
    }

    public static enum BossBarOverlay implements StringRepresentable
    {
        PROGRESS("progress"),
        NOTCHED_6("notched_6"),
        NOTCHED_10("notched_10"),
        NOTCHED_12("notched_12"),
        NOTCHED_20("notched_20");

        public static final Codec<BossBarOverlay> CODEC;
        private final String name;

        private BossBarOverlay(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        static {
            CODEC = StringRepresentable.fromEnum(BossBarOverlay::values);
        }
    }
}

