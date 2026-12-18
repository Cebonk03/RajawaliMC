// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceKey;
import java.util.Iterator;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.core.HolderSet;
import java.util.Optional;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.advancements.criterion.SingleComponentItemPredicate;

record JukeboxPlayablePredicate(Optional<HolderSet<JukeboxSong>> song) implements SingleComponentItemPredicate<JukeboxPlayable> {
    public static final Codec<JukeboxPlayablePredicate> CODEC;
    
    @Override
    public DataComponentType<JukeboxPlayable> componentType() {
        return DataComponents.JUKEBOX_PLAYABLE;
    }
    
    @Override
    public boolean matches(final JukeboxPlayable value) {
        if (!this.song.isPresent()) {
            return true;
        }
        boolean flag = false;
        for (final Holder<JukeboxSong> holder : this.song.get()) {
            final Optional<ResourceKey<JukeboxSong>> optional = holder.unwrapKey();
            if (!optional.isEmpty() && optional.equals(value.song().key())) {
                flag = true;
                break;
            }
        }
        return flag;
    }
    
    public static JukeboxPlayablePredicate any() {
        return new JukeboxPlayablePredicate(Optional.empty());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.JUKEBOX_SONG).optionalFieldOf("song").forGetter(JukeboxPlayablePredicate::song)).apply(instance, JukeboxPlayablePredicate::new));
    }
}
