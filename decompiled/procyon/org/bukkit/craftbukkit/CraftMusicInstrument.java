// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import io.papermc.paper.registry.RegistryKey;
import com.mojang.serialization.Codec;
import com.google.common.base.Preconditions;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Instrument;
import io.papermc.paper.util.Holderable;
import org.bukkit.MusicInstrument;

public class CraftMusicInstrument extends MusicInstrument implements Holderable<Instrument>
{
    private final Holder<Instrument> holder;
    
    public static MusicInstrument minecraftHolderToBukkit(final Holder<Instrument> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.INSTRUMENT);
    }
    
    public static Holder<Instrument> bukkitToMinecraftHolder(final MusicInstrument bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public static Object bukkitToString(final MusicInstrument bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return ((CraftMusicInstrument)bukkit).toBukkitSerializationObject(Instrument.DIRECT_CODEC);
    }
    
    public static MusicInstrument stringToBukkit(final Object string) {
        Preconditions.checkArgument(string != null);
        return Holderable.fromBukkitSerializationObject(string, Instrument.CODEC, RegistryKey.INSTRUMENT);
    }
    
    @Override
    public boolean equals(final Object o) {
        return this.implEquals(o);
    }
    
    @Override
    public int hashCode() {
        return this.implHashCode();
    }
    
    @Override
    public String toString() {
        return this.implToString();
    }
    
    public CraftMusicInstrument(final Holder<Instrument> holder) {
        this.holder = holder;
    }
    
    @Override
    public Holder<Instrument> getHolder() {
        return this.holder;
    }
    
    @Override
    public float getDuration() {
        return this.getHandle().useDuration();
    }
    
    @Override
    public float getRange() {
        return this.getHandle().range();
    }
    
    @Override
    public Component description() {
        return PaperAdventure.asAdventure(this.getHandle().description());
    }
    
    @Override
    public Sound getSound() {
        return CraftSound.minecraftHolderToBukkit(this.getHandle().soundEvent());
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        return super.getKey();
    }
    
    @NotNull
    @Override
    public String translationKey() {
        final ComponentContents contents = this.getHandle().description().getContents();
        if (contents instanceof final TranslatableContents translatableContents) {
            return translatableContents.getKey();
        }
        throw new UnsupportedOperationException("Description isn't translatable!");
    }
}
