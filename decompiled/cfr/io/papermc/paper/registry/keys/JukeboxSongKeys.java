/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.JukeboxSong;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class JukeboxSongKeys {
    public static final TypedKey<JukeboxSong> ELEVEN = JukeboxSongKeys.create(Key.key("11"));
    public static final TypedKey<JukeboxSong> THIRTEEN = JukeboxSongKeys.create(Key.key("13"));
    public static final TypedKey<JukeboxSong> FIVE = JukeboxSongKeys.create(Key.key("5"));
    public static final TypedKey<JukeboxSong> BLOCKS = JukeboxSongKeys.create(Key.key("blocks"));
    public static final TypedKey<JukeboxSong> CAT = JukeboxSongKeys.create(Key.key("cat"));
    public static final TypedKey<JukeboxSong> CHIRP = JukeboxSongKeys.create(Key.key("chirp"));
    public static final TypedKey<JukeboxSong> CREATOR = JukeboxSongKeys.create(Key.key("creator"));
    public static final TypedKey<JukeboxSong> CREATOR_MUSIC_BOX = JukeboxSongKeys.create(Key.key("creator_music_box"));
    public static final TypedKey<JukeboxSong> FAR = JukeboxSongKeys.create(Key.key("far"));
    public static final TypedKey<JukeboxSong> LAVA_CHICKEN = JukeboxSongKeys.create(Key.key("lava_chicken"));
    public static final TypedKey<JukeboxSong> MALL = JukeboxSongKeys.create(Key.key("mall"));
    public static final TypedKey<JukeboxSong> MELLOHI = JukeboxSongKeys.create(Key.key("mellohi"));
    public static final TypedKey<JukeboxSong> OTHERSIDE = JukeboxSongKeys.create(Key.key("otherside"));
    public static final TypedKey<JukeboxSong> PIGSTEP = JukeboxSongKeys.create(Key.key("pigstep"));
    public static final TypedKey<JukeboxSong> PRECIPICE = JukeboxSongKeys.create(Key.key("precipice"));
    public static final TypedKey<JukeboxSong> RELIC = JukeboxSongKeys.create(Key.key("relic"));
    public static final TypedKey<JukeboxSong> STAL = JukeboxSongKeys.create(Key.key("stal"));
    public static final TypedKey<JukeboxSong> STRAD = JukeboxSongKeys.create(Key.key("strad"));
    public static final TypedKey<JukeboxSong> TEARS = JukeboxSongKeys.create(Key.key("tears"));
    public static final TypedKey<JukeboxSong> WAIT = JukeboxSongKeys.create(Key.key("wait"));
    public static final TypedKey<JukeboxSong> WARD = JukeboxSongKeys.create(Key.key("ward"));
    private static transient /* synthetic */ String bAnPqXpcUN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private JukeboxSongKeys() {
    }

    public static TypedKey<JukeboxSong> create(Key key) {
        return TypedKey.create(RegistryKey.JUKEBOX_SONG, key);
    }
}

