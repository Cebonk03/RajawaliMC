// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public interface JukeboxSongs
{
    public static final ResourceKey<JukeboxSong> THIRTEEN = create("13");
    public static final ResourceKey<JukeboxSong> CAT = create("cat");
    public static final ResourceKey<JukeboxSong> BLOCKS = create("blocks");
    public static final ResourceKey<JukeboxSong> CHIRP = create("chirp");
    public static final ResourceKey<JukeboxSong> FAR = create("far");
    public static final ResourceKey<JukeboxSong> MALL = create("mall");
    public static final ResourceKey<JukeboxSong> MELLOHI = create("mellohi");
    public static final ResourceKey<JukeboxSong> STAL = create("stal");
    public static final ResourceKey<JukeboxSong> STRAD = create("strad");
    public static final ResourceKey<JukeboxSong> WARD = create("ward");
    public static final ResourceKey<JukeboxSong> ELEVEN = create("11");
    public static final ResourceKey<JukeboxSong> WAIT = create("wait");
    public static final ResourceKey<JukeboxSong> PIGSTEP = create("pigstep");
    public static final ResourceKey<JukeboxSong> OTHERSIDE = create("otherside");
    public static final ResourceKey<JukeboxSong> FIVE = create("5");
    public static final ResourceKey<JukeboxSong> RELIC = create("relic");
    public static final ResourceKey<JukeboxSong> PRECIPICE = create("precipice");
    public static final ResourceKey<JukeboxSong> CREATOR = create("creator");
    public static final ResourceKey<JukeboxSong> CREATOR_MUSIC_BOX = create("creator_music_box");
    public static final ResourceKey<JukeboxSong> TEARS = create("tears");
    public static final ResourceKey<JukeboxSong> LAVA_CHICKEN = create("lava_chicken");
    
    default ResourceKey<JukeboxSong> create(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<JukeboxSong>>)Registries.JUKEBOX_SONG, Identifier.withDefaultNamespace(name));
    }
    
    default void register(final BootstrapContext<JukeboxSong> context, final ResourceKey<JukeboxSong> key, final Holder.Reference<SoundEvent> soundEvent, final int lengthInSeconds, final int comparatorOutput) {
        context.register(key, new JukeboxSong(soundEvent, Component.translatable(Util.makeDescriptionId("jukebox_song", key.identifier())), (float)lengthInSeconds, comparatorOutput));
    }
    
    default void bootstrap(final BootstrapContext<JukeboxSong> context) {
        register(context, JukeboxSongs.THIRTEEN, SoundEvents.MUSIC_DISC_13, 178, 1);
        register(context, JukeboxSongs.CAT, SoundEvents.MUSIC_DISC_CAT, 185, 2);
        register(context, JukeboxSongs.BLOCKS, SoundEvents.MUSIC_DISC_BLOCKS, 345, 3);
        register(context, JukeboxSongs.CHIRP, SoundEvents.MUSIC_DISC_CHIRP, 185, 4);
        register(context, JukeboxSongs.FAR, SoundEvents.MUSIC_DISC_FAR, 174, 5);
        register(context, JukeboxSongs.MALL, SoundEvents.MUSIC_DISC_MALL, 197, 6);
        register(context, JukeboxSongs.MELLOHI, SoundEvents.MUSIC_DISC_MELLOHI, 96, 7);
        register(context, JukeboxSongs.STAL, SoundEvents.MUSIC_DISC_STAL, 150, 8);
        register(context, JukeboxSongs.STRAD, SoundEvents.MUSIC_DISC_STRAD, 188, 9);
        register(context, JukeboxSongs.WARD, SoundEvents.MUSIC_DISC_WARD, 251, 10);
        register(context, JukeboxSongs.ELEVEN, SoundEvents.MUSIC_DISC_11, 71, 11);
        register(context, JukeboxSongs.WAIT, SoundEvents.MUSIC_DISC_WAIT, 238, 12);
        register(context, JukeboxSongs.PIGSTEP, SoundEvents.MUSIC_DISC_PIGSTEP, 149, 13);
        register(context, JukeboxSongs.OTHERSIDE, SoundEvents.MUSIC_DISC_OTHERSIDE, 195, 14);
        register(context, JukeboxSongs.FIVE, SoundEvents.MUSIC_DISC_5, 178, 15);
        register(context, JukeboxSongs.RELIC, SoundEvents.MUSIC_DISC_RELIC, 218, 14);
        register(context, JukeboxSongs.PRECIPICE, SoundEvents.MUSIC_DISC_PRECIPICE, 299, 13);
        register(context, JukeboxSongs.CREATOR, SoundEvents.MUSIC_DISC_CREATOR, 176, 12);
        register(context, JukeboxSongs.CREATOR_MUSIC_BOX, SoundEvents.MUSIC_DISC_CREATOR_MUSIC_BOX, 73, 11);
        register(context, JukeboxSongs.TEARS, SoundEvents.MUSIC_DISC_TEARS, 175, 10);
        register(context, JukeboxSongs.LAVA_CHICKEN, SoundEvents.MUSIC_DISC_LAVA_CHICKEN, 134, 9);
    }
}
