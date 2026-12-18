// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.function.Consumer;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.registries.Registries;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockType;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.util.MCUtil;
import net.kyori.adventure.util.TriState;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.RegistryKey;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperItemTool(net.minecraft.world.item.component.Tool impl) implements Tool, Handleable<net.minecraft.world.item.component.Tool> {
    private static List<Rule> convert(final List<net.minecraft.world.item.component.Tool.Rule> tool) {
        return MCUtil.transformUnmodifiable((List<?>)tool, nms -> new PaperRule(PaperRegistrySets.convertToApi(RegistryKey.BLOCK, nms.blocks()), nms.speed().orElse(null), TriState.byBoolean(nms.correctForDrops().orElse(null))));
    }
    
    @Override
    public net.minecraft.world.item.component.Tool getHandle() {
        return this.impl;
    }
    
    @Override
    public List<Rule> rules() {
        return convert(this.impl.rules());
    }
    
    @Override
    public float defaultMiningSpeed() {
        return this.impl.defaultMiningSpeed();
    }
    
    @Override
    public int damagePerBlock() {
        return this.impl.damagePerBlock();
    }
    
    @Override
    public boolean canDestroyBlocksInCreative() {
        return this.impl.canDestroyBlocksInCreative();
    }
    
    record PaperRule(RegistryKeySet<BlockType> blocks, Float speed, TriState correctForDrops) implements Rule {
        public static PaperRule fromUnsafe(final RegistryKeySet<BlockType> blocks, final Float speed, final TriState correctForDrops) {
            Preconditions.checkArgument(speed == null || speed > 0.0f, (Object)"speed must be positive");
            return new PaperRule(blocks, speed, correctForDrops);
        }
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<net.minecraft.world.item.component.Tool.Rule> rules;
        private int damage;
        private float miningSpeed;
        private boolean canDestroyBlocksInCreative;
        
        BuilderImpl() {
            this.rules = new ObjectArrayList<net.minecraft.world.item.component.Tool.Rule>();
            this.damage = 1;
            this.miningSpeed = 1.0f;
            this.canDestroyBlocksInCreative = true;
        }
        
        @Override
        public Builder damagePerBlock(final int damage) {
            Preconditions.checkArgument(damage >= 0, "damage must be non-negative, was %s", damage);
            this.damage = damage;
            return this;
        }
        
        @Override
        public Builder defaultMiningSpeed(final float miningSpeed) {
            this.miningSpeed = miningSpeed;
            return this;
        }
        
        @Override
        public Builder addRule(final Rule rule) {
            this.rules.add(new net.minecraft.world.item.component.Tool.Rule(PaperRegistrySets.convertToNms((ResourceKey<? extends Registry<Block>>)Registries.BLOCK, Conversions.global().lookup(), rule.blocks()), Optional.ofNullable(rule.speed()), Optional.ofNullable(rule.correctForDrops().toBoolean())));
            return this;
        }
        
        @Override
        public Builder canDestroyBlocksInCreative(final boolean canDestroyBlocksInCreative) {
            this.canDestroyBlocksInCreative = canDestroyBlocksInCreative;
            return this;
        }
        
        @Override
        public Builder addRules(final Collection<Rule> rules) {
            rules.forEach(this::addRule);
            return this;
        }
        
        @Override
        public Tool build() {
            return new PaperItemTool(new net.minecraft.world.item.component.Tool(new ObjectArrayList<net.minecraft.world.item.component.Tool.Rule>(this.rules), this.miningSpeed, this.damage, this.canDestroyBlocksInCreative));
        }
    }
}
