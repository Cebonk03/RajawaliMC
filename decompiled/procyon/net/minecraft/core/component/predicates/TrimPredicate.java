// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.core.HolderSet;
import java.util.Optional;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.advancements.criterion.SingleComponentItemPredicate;

record TrimPredicate(Optional<HolderSet<TrimMaterial>> material, Optional<HolderSet<TrimPattern>> pattern) implements SingleComponentItemPredicate<ArmorTrim> {
    public static final Codec<TrimPredicate> CODEC;
    
    @Override
    public DataComponentType<ArmorTrim> componentType() {
        return DataComponents.TRIM;
    }
    
    @Override
    public boolean matches(final ArmorTrim value) {
        return (!this.material.isPresent() || this.material.get().contains(value.material())) && (!this.pattern.isPresent() || this.pattern.get().contains(value.pattern()));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.TRIM_MATERIAL).optionalFieldOf("material").forGetter(TrimPredicate::material), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.TRIM_PATTERN).optionalFieldOf("pattern").forGetter(TrimPredicate::pattern)).apply(instance, TrimPredicate::new));
    }
}
