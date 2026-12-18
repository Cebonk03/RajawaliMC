// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.JukeboxSong;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class JukeboxSongKeys
{
    public static final TypedKey<JukeboxSong> ELEVEN;
    public static final TypedKey<JukeboxSong> THIRTEEN;
    public static final TypedKey<JukeboxSong> FIVE;
    public static final TypedKey<JukeboxSong> BLOCKS;
    public static final TypedKey<JukeboxSong> CAT;
    public static final TypedKey<JukeboxSong> CHIRP;
    public static final TypedKey<JukeboxSong> CREATOR;
    public static final TypedKey<JukeboxSong> CREATOR_MUSIC_BOX;
    public static final TypedKey<JukeboxSong> FAR;
    public static final TypedKey<JukeboxSong> LAVA_CHICKEN;
    public static final TypedKey<JukeboxSong> MALL;
    public static final TypedKey<JukeboxSong> MELLOHI;
    public static final TypedKey<JukeboxSong> OTHERSIDE;
    public static final TypedKey<JukeboxSong> PIGSTEP;
    public static final TypedKey<JukeboxSong> PRECIPICE;
    public static final TypedKey<JukeboxSong> RELIC;
    public static final TypedKey<JukeboxSong> STAL;
    public static final TypedKey<JukeboxSong> STRAD;
    public static final TypedKey<JukeboxSong> TEARS;
    public static final TypedKey<JukeboxSong> WAIT;
    public static final TypedKey<JukeboxSong> WARD;
    
    private JukeboxSongKeys() {
    }
    
    public static TypedKey<JukeboxSong> create(final Key key) {
        return TypedKey.create(RegistryKey.JUKEBOX_SONG, key);
    }
    
    static {
        ELEVEN = create(Key.key("11"));
        THIRTEEN = create(Key.key("13"));
        FIVE = create(Key.key("5"));
        BLOCKS = create(Key.key("blocks"));
        CAT = create(Key.key("cat"));
        CHIRP = create(Key.key("chirp"));
        CREATOR = create(Key.key("creator"));
        CREATOR_MUSIC_BOX = create(Key.key("creator_music_box"));
        FAR = create(Key.key("far"));
        LAVA_CHICKEN = create(Key.key("lava_chicken"));
        MALL = create(Key.key("mall"));
        MELLOHI = create(Key.key("mellohi"));
        OTHERSIDE = create(Key.key("otherside"));
        PIGSTEP = create(Key.key("pigstep"));
        PRECIPICE = create(Key.key("precipice"));
        RELIC = create(Key.key("relic"));
        STAL = create(Key.key("stal"));
        STRAD = create(Key.key("strad"));
        TEARS = create(Key.key("tears"));
        WAIT = create(Key.key("wait"));
        WARD = create(Key.key("ward"));
    }
}
