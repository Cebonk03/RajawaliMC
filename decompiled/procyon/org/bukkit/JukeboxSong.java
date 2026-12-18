// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import net.kyori.adventure.text.Component;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface JukeboxSong extends Keyed, Translatable
{
    public static final JukeboxSong ELEVEN = get("11");
    public static final JukeboxSong THIRTEEN = get("13");
    public static final JukeboxSong FIVE = get("5");
    public static final JukeboxSong BLOCKS = get("blocks");
    public static final JukeboxSong CAT = get("cat");
    public static final JukeboxSong CHIRP = get("chirp");
    public static final JukeboxSong CREATOR = get("creator");
    public static final JukeboxSong CREATOR_MUSIC_BOX = get("creator_music_box");
    public static final JukeboxSong FAR = get("far");
    public static final JukeboxSong LAVA_CHICKEN = get("lava_chicken");
    public static final JukeboxSong MALL = get("mall");
    public static final JukeboxSong MELLOHI = get("mellohi");
    public static final JukeboxSong OTHERSIDE = get("otherside");
    public static final JukeboxSong PIGSTEP = get("pigstep");
    public static final JukeboxSong PRECIPICE = get("precipice");
    public static final JukeboxSong RELIC = get("relic");
    public static final JukeboxSong STAL = get("stal");
    public static final JukeboxSong STRAD = get("strad");
    public static final JukeboxSong TEARS = get("tears");
    public static final JukeboxSong WAIT = get("wait");
    public static final JukeboxSong WARD = get("ward");
    
    default JukeboxSong get(final String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.JUKEBOX_SONG).getOrThrow(NamespacedKey.minecraft(key));
    }
    
    @Deprecated(forRemoval = true)
    String getTranslationKey();
    
    Sound getSound();
    
    Component getDescription();
    
    float getLengthInSeconds();
    
    int getComparatorOutput();
}
