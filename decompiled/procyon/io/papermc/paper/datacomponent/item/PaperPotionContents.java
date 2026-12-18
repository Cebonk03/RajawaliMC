// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import java.util.Optional;
import java.util.function.Consumer;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.stream.StreamSupport;
import org.bukkit.Color;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.potion.CraftPotionType;
import org.bukkit.potion.PotionType;
import java.util.function.Function;
import io.papermc.paper.util.MCUtil;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperPotionContents(net.minecraft.world.item.alchemy.PotionContents impl) implements PotionContents, Handleable<net.minecraft.world.item.alchemy.PotionContents> {
    @Override
    public net.minecraft.world.item.alchemy.PotionContents getHandle() {
        return this.impl;
    }
    
    @Override
    public List<PotionEffect> customEffects() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.customEffects(), (Function<? super Object, ? extends PotionEffect>)CraftPotionUtil::toBukkit);
    }
    
    @Override
    public PotionType potion() {
        return this.impl.potion().map((Function<? super Holder<Potion>, ? extends PotionType>)CraftPotionType::minecraftHolderToBukkit).orElse(null);
    }
    
    @Override
    public Color customColor() {
        return this.impl.customColor().map((Function<? super Integer, ? extends Color>)Color::fromARGB).orElse(null);
    }
    
    @Override
    public String customName() {
        return this.impl.customName().orElse(null);
    }
    
    @Override
    public List<PotionEffect> allEffects() {
        return StreamSupport.stream(this.impl.getAllEffects().spliterator(), false).map((Function<? super MobEffectInstance, ?>)CraftPotionUtil::toBukkit).collect((Collector<? super Object, ?, List<PotionEffect>>)Collectors.toUnmodifiableList());
    }
    
    @Override
    public Color computeEffectiveColor() {
        return Color.fromARGB(this.impl.getColor());
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<MobEffectInstance> customEffects;
        private PotionType type;
        private Color color;
        private String customName;
        
        BuilderImpl() {
            this.customEffects = new ObjectArrayList<MobEffectInstance>();
        }
        
        @Override
        public Builder potion(final PotionType type) {
            this.type = type;
            return this;
        }
        
        @Override
        public Builder customColor(final Color color) {
            this.color = color;
            return this;
        }
        
        @Override
        public Builder customName(final String name) {
            Preconditions.checkArgument(name == null || name.length() <= 32767, "Custom name is longer than %s characters", 32767);
            this.customName = name;
            return this;
        }
        
        @Override
        public Builder addCustomEffect(final PotionEffect effect) {
            this.customEffects.add(CraftPotionUtil.fromBukkit(effect));
            return this;
        }
        
        @Override
        public Builder addCustomEffects(final List<PotionEffect> effects) {
            effects.forEach(this::addCustomEffect);
            return this;
        }
        
        @Override
        public PotionContents build() {
            if (this.type == null && this.color == null && this.customEffects.isEmpty() && this.customName == null) {
                return new PaperPotionContents(net.minecraft.world.item.alchemy.PotionContents.EMPTY);
            }
            return new PaperPotionContents(new net.minecraft.world.item.alchemy.PotionContents(Optional.ofNullable(this.type).map((Function<? super PotionType, ? extends Holder<Potion>>)CraftPotionType::bukkitToMinecraftHolder), Optional.ofNullable(this.color).map((Function<? super Color, ? extends Integer>)Color::asARGB), new ObjectArrayList<MobEffectInstance>(this.customEffects), Optional.ofNullable(this.customName)));
        }
    }
}
