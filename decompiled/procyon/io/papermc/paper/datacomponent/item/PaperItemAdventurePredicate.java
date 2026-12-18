// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import java.util.Iterator;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import org.bukkit.Keyed;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.registries.Registries;
import java.util.Optional;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import io.papermc.paper.util.MCUtil;
import org.bukkit.block.BlockType;
import net.minecraft.core.HolderSet;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.block.BlockPredicate;
import java.util.List;
import net.minecraft.world.item.AdventureModePredicate;
import org.bukkit.craftbukkit.util.Handleable;

record PaperItemAdventurePredicate(AdventureModePredicate impl) implements ItemAdventurePredicate, Handleable<AdventureModePredicate> {
    private static List<BlockPredicate> convert(final AdventureModePredicate nmsModifiers) {
        return MCUtil.transformUnmodifiable((List<?>)nmsModifiers.predicates, nms -> BlockPredicate.predicate().blocks(nms.blocks().map(blocks -> PaperRegistrySets.convertToApi(RegistryKey.BLOCK, (HolderSet<Object>)blocks)).orElse(null)).build());
    }
    
    @Override
    public AdventureModePredicate getHandle() {
        return this.impl;
    }
    
    @Override
    public List<BlockPredicate> predicates() {
        return convert(this.impl);
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<net.minecraft.advancements.criterion.BlockPredicate> predicates;
        
        BuilderImpl() {
            this.predicates = new ObjectArrayList<net.minecraft.advancements.criterion.BlockPredicate>();
        }
        
        @Override
        public Builder addPredicate(final BlockPredicate predicate) {
            this.predicates.add(new net.minecraft.advancements.criterion.BlockPredicate(Optional.ofNullable(predicate.blocks()).map(blocks -> PaperRegistrySets.convertToNms((ResourceKey<? extends Registry<Object>>)Registries.BLOCK, Conversions.global().lookup(), (RegistryKeySet<Keyed>)blocks)), Optional.empty(), Optional.empty(), DataComponentMatchers.ANY));
            return this;
        }
        
        @Override
        public Builder addPredicates(final List<BlockPredicate> predicates) {
            for (final BlockPredicate predicate : predicates) {
                this.addPredicate(predicate);
            }
            return this;
        }
        
        @Override
        public ItemAdventurePredicate build() {
            return new PaperItemAdventurePredicate(new AdventureModePredicate(new ObjectArrayList<net.minecraft.advancements.criterion.BlockPredicate>(this.predicates)));
        }
    }
}
