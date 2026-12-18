// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import java.util.function.Function;
import java.util.Collection;
import io.papermc.paper.registry.set.NamedRegistryKeySetImpl;
import net.minecraft.core.HolderSet;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import java.util.function.Predicate;
import org.bukkit.potion.PotionType;
import org.bukkit.Particle;
import net.minecraft.core.registries.BuiltInRegistries;
import org.bukkit.entity.EntityType;
import org.jspecify.annotations.NullMarked;
import org.bukkit.Registry;
import org.bukkit.Keyed;

@NullMarked
public class PaperSimpleRegistry<T extends Enum<T> & Keyed, M> extends Registry.SimpleRegistry<T>
{
    private final net.minecraft.core.Registry<M> nmsRegistry;
    
    static Registry<EntityType> entityType() {
        return (Registry<EntityType>)new PaperSimpleRegistry((Class<Enum>)EntityType.class, entity -> entity != EntityType.UNKNOWN, (net.minecraft.core.Registry<Object>)BuiltInRegistries.ENTITY_TYPE);
    }
    
    static Registry<Particle> particleType() {
        return (Registry<Particle>)new PaperSimpleRegistry((Class<Enum>)Particle.class, (net.minecraft.core.Registry<Object>)BuiltInRegistries.PARTICLE_TYPE);
    }
    
    static Registry<PotionType> potion() {
        return (Registry<PotionType>)new PaperSimpleRegistry((Class<Enum>)PotionType.class, (net.minecraft.core.Registry<Object>)BuiltInRegistries.POTION);
    }
    
    protected PaperSimpleRegistry(final Class<T> type, final net.minecraft.core.Registry<M> nmsRegistry) {
        super(type);
        this.nmsRegistry = nmsRegistry;
    }
    
    public PaperSimpleRegistry(final Class<T> type, final Predicate<T> predicate, final net.minecraft.core.Registry<M> nmsRegistry) {
        super(type, predicate);
        this.nmsRegistry = nmsRegistry;
    }
    
    @Override
    public boolean hasTag(final TagKey<T> key) {
        final net.minecraft.tags.TagKey<M> nmsKey = PaperRegistries.toNms(key);
        return this.nmsRegistry.get(nmsKey).isPresent();
    }
    
    @Override
    public Tag<T> getTag(final TagKey<T> key) {
        final HolderSet.Named<M> namedHolderSet = this.nmsRegistry.get(PaperRegistries.toNms(key)).orElseThrow();
        return new NamedRegistryKeySetImpl<T, Object>(key, namedHolderSet);
    }
    
    @Override
    public Collection<Tag<T>> getTags() {
        return (Collection<Tag<T>>)this.nmsRegistry.getTags().map((Function<? super HolderSet.Named<M>, ?>)NamedRegistryKeySetImpl::new).toList();
    }
}
