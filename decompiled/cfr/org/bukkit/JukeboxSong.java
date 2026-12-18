/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.text.Component;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.Translatable;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface JukeboxSong
extends Keyed,
Translatable {
    public static final JukeboxSong ELEVEN = JukeboxSong.get("11");
    public static final JukeboxSong THIRTEEN = JukeboxSong.get("13");
    public static final JukeboxSong FIVE = JukeboxSong.get("5");
    public static final JukeboxSong BLOCKS = JukeboxSong.get("blocks");
    public static final JukeboxSong CAT = JukeboxSong.get("cat");
    public static final JukeboxSong CHIRP = JukeboxSong.get("chirp");
    public static final JukeboxSong CREATOR = JukeboxSong.get("creator");
    public static final JukeboxSong CREATOR_MUSIC_BOX = JukeboxSong.get("creator_music_box");
    public static final JukeboxSong FAR = JukeboxSong.get("far");
    public static final JukeboxSong LAVA_CHICKEN = JukeboxSong.get("lava_chicken");
    public static final JukeboxSong MALL = JukeboxSong.get("mall");
    public static final JukeboxSong MELLOHI = JukeboxSong.get("mellohi");
    public static final JukeboxSong OTHERSIDE = JukeboxSong.get("otherside");
    public static final JukeboxSong PIGSTEP = JukeboxSong.get("pigstep");
    public static final JukeboxSong PRECIPICE = JukeboxSong.get("precipice");
    public static final JukeboxSong RELIC = JukeboxSong.get("relic");
    public static final JukeboxSong STAL = JukeboxSong.get("stal");
    public static final JukeboxSong STRAD = JukeboxSong.get("strad");
    public static final JukeboxSong TEARS = JukeboxSong.get("tears");
    public static final JukeboxSong WAIT = JukeboxSong.get("wait");
    public static final JukeboxSong WARD = JukeboxSong.get("ward");

    private static JukeboxSong get(String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.JUKEBOX_SONG).getOrThrow(NamespacedKey.minecraft(key));
    }

    @Override
    @Deprecated(forRemoval=true)
    public String getTranslationKey();

    public Sound getSound();

    public Component getDescription();

    public float getLengthInSeconds();

    public int getComparatorOutput();
}

