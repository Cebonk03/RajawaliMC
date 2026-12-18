// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.components;

import java.util.Objects;
import org.bukkit.craftbukkit.configuration.ConfigSerializationUtil;
import net.minecraft.core.registries.Registries;
import java.util.Optional;
import org.bukkit.craftbukkit.tag.CraftBlockTag;
import org.bukkit.Tag;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.Material;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.function.Function;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import org.bukkit.craftbukkit.inventory.SerializableMeta;
import java.util.Map;
import net.minecraft.world.item.component.Tool;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.inventory.meta.components.ToolComponent;

@SerializableAs("Tool")
public final class CraftToolComponent implements ToolComponent
{
    private Tool handle;
    
    public CraftToolComponent(final Tool tool) {
        this.handle = tool;
    }
    
    public CraftToolComponent(final CraftToolComponent tool) {
        this.handle = tool.handle;
    }
    
    public CraftToolComponent(final Map<String, Object> map) {
        final Float speed = SerializableMeta.getObject(Float.class, map, "default-mining-speed", false);
        final Integer damage = SerializableMeta.getObject(Integer.class, map, "damage-per-block", false);
        final ImmutableList.Builder<ToolRule> rules = ImmutableList.builder();
        final Iterable<?> rawRuleList = SerializableMeta.getObject(Iterable.class, map, "rules", true);
        if (rawRuleList != null) {
            for (final Object obj : rawRuleList) {
                Preconditions.checkArgument(obj instanceof ToolRule, "Object (%s) in rule list is not valid", obj.getClass());
                final CraftToolRule rule = new CraftToolRule((ToolRule)obj);
                if (rule.handle.blocks().size() > 0) {
                    rules.add(rule);
                }
            }
        }
        this.handle = new Tool(rules.build().stream().map((Function<? super Object, ?>)CraftToolRule::new).map((Function<? super Object, ? extends Tool.Rule>)CraftToolRule::getHandle).toList(), speed, damage, true);
    }
    
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("default-mining-speed", this.getDefaultMiningSpeed());
        result.put("damage-per-block", this.getDamagePerBlock());
        result.put("rules", this.getRules());
        return result;
    }
    
    public Tool getHandle() {
        return this.handle;
    }
    
    @Override
    public float getDefaultMiningSpeed() {
        return this.handle.defaultMiningSpeed();
    }
    
    @Override
    public void setDefaultMiningSpeed(final float speed) {
        this.handle = new Tool(this.handle.rules(), speed, this.handle.damagePerBlock(), this.handle.canDestroyBlocksInCreative());
    }
    
    @Override
    public int getDamagePerBlock() {
        return this.handle.damagePerBlock();
    }
    
    @Override
    public void setDamagePerBlock(final int damage) {
        Preconditions.checkArgument(damage >= 0, "damage must be >= 0, was %d", damage);
        this.handle = new Tool(this.handle.rules(), this.handle.defaultMiningSpeed(), damage, this.handle.canDestroyBlocksInCreative());
    }
    
    @Override
    public List<ToolRule> getRules() {
        return this.handle.rules().stream().map((Function<? super Object, ?>)CraftToolRule::new).collect((Collector<? super Object, ?, List<ToolRule>>)Collectors.toList());
    }
    
    @Override
    public void setRules(final List<ToolRule> rules) {
        Preconditions.checkArgument(rules != null, (Object)"rules must not be null");
        this.handle = new Tool(rules.stream().map((Function<? super Object, ?>)CraftToolRule::new).map((Function<? super Object, ? extends Tool.Rule>)CraftToolRule::getHandle).toList(), this.handle.defaultMiningSpeed(), this.handle.damagePerBlock(), this.handle.canDestroyBlocksInCreative());
    }
    
    @Override
    public ToolRule addRule(final Material block, final Float speed, final Boolean correctForDrops) {
        Preconditions.checkArgument(block != null, (Object)"block must not be null");
        Preconditions.checkArgument(block.isBlock(), "block must be a block type, given %s", block.getKey());
        Preconditions.checkArgument(speed == null || speed > 0.0f, (Object)"speed must be positive");
        final Holder.Reference<Block> nmsBlock = CraftBlockType.bukkitToMinecraft(block).builtInRegistryHolder();
        return this.addRule((HolderSet<Block>)HolderSet.direct(nmsBlock), speed, correctForDrops);
    }
    
    @Override
    public ToolRule addRule(final Collection<Material> blocks, final Float speed, final Boolean correctForDrops) {
        Preconditions.checkArgument(speed == null || speed > 0.0f, (Object)"speed must be positive");
        final List<Holder.Reference<Block>> nmsBlocks = new ArrayList<Holder.Reference<Block>>(blocks.size());
        for (final Material material : blocks) {
            Preconditions.checkArgument(material.isBlock(), "blocks contains non-block type: %s", material.getKey());
            nmsBlocks.add(CraftBlockType.bukkitToMinecraft(material).builtInRegistryHolder());
        }
        return this.addRule((HolderSet<Block>)HolderSet.direct((List<? extends Holder<Object>>)nmsBlocks), speed, correctForDrops);
    }
    
    @Override
    public ToolRule addRule(final Tag<Material> tag, final Float speed, final Boolean correctForDrops) {
        Preconditions.checkArgument(tag instanceof CraftBlockTag, (Object)"tag must be a block tag");
        Preconditions.checkArgument(speed == null || speed > 0.0f, (Object)"speed must be positive");
        return this.addRule(((CraftBlockTag)tag).getHandle(), speed, correctForDrops);
    }
    
    private ToolRule addRule(final HolderSet<Block> blocks, final Float speed, final Boolean correctForDrops) {
        final Tool.Rule rule = new Tool.Rule(blocks, Optional.ofNullable(speed), Optional.ofNullable(correctForDrops));
        final List<Tool.Rule> rules = new ArrayList<Tool.Rule>(this.handle.rules().size() + 1);
        rules.addAll(this.handle.rules());
        rules.add(rule);
        this.handle = new Tool(rules, this.handle.defaultMiningSpeed(), this.handle.damagePerBlock(), this.handle.canDestroyBlocksInCreative());
        return new CraftToolRule(rule);
    }
    
    @Override
    public boolean removeRule(final ToolRule rule) {
        Preconditions.checkArgument(rule != null, (Object)"rule must not be null");
        final List<Tool.Rule> rules = new ArrayList<Tool.Rule>(this.handle.rules());
        final boolean removed = rules.remove(((CraftToolRule)rule).handle);
        this.handle = new Tool(rules, this.handle.defaultMiningSpeed(), this.handle.damagePerBlock(), this.handle.canDestroyBlocksInCreative());
        return removed;
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 73 * hash + this.handle.hashCode();
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        final CraftToolComponent other = (CraftToolComponent)obj;
        return this.handle.equals(other.handle);
    }
    
    @Override
    public String toString() {
        return "CraftToolComponent{handle=" + String.valueOf(this.handle);
    }
    
    @SerializableAs("ToolRule")
    public static class CraftToolRule implements ToolRule
    {
        private Tool.Rule handle;
        
        public CraftToolRule(final Tool.Rule handle) {
            this.handle = handle;
        }
        
        public CraftToolRule(final ToolRule bukkit) {
            final Tool.Rule toCopy = ((CraftToolRule)bukkit).handle;
            this.handle = new Tool.Rule(toCopy.blocks(), toCopy.speed(), toCopy.correctForDrops());
        }
        
        public CraftToolRule(final Map<String, Object> map) {
            final Float speed = SerializableMeta.getObject(Float.class, map, "speed", true);
            final Boolean correct = SerializableMeta.getObject(Boolean.class, map, "correct-for-drops", true);
            final HolderSet<Block> blocks = ConfigSerializationUtil.getHolderSet(SerializableMeta.getObject(Object.class, map, "blocks", false), Registries.BLOCK);
            this.handle = new Tool.Rule(blocks, Optional.ofNullable(speed), Optional.ofNullable(correct));
        }
        
        @Override
        public Map<String, Object> serialize() {
            final Map<String, Object> result = new LinkedHashMap<String, Object>();
            ConfigSerializationUtil.setHolderSet(result, "blocks", this.handle.blocks());
            final Float speed = this.getSpeed();
            if (speed != null) {
                result.put("speed", speed);
            }
            final Boolean correct = this.isCorrectForDrops();
            if (correct != null) {
                result.put("correct-for-drops", correct);
            }
            return result;
        }
        
        public Tool.Rule getHandle() {
            return this.handle;
        }
        
        @Override
        public Collection<Material> getBlocks() {
            return this.handle.blocks().stream().map((Function<? super Holder<Block>, ?>)Holder::value).map((Function<? super Object, ?>)CraftBlockType::minecraftToBukkit).collect((Collector<? super Object, ?, Collection<Material>>)Collectors.toList());
        }
        
        @Override
        public void setBlocks(final Material block) {
            Preconditions.checkArgument(block != null, (Object)"block must not be null");
            Preconditions.checkArgument(block.isBlock(), "block must be a block type, given %s", block.getKey());
            this.handle = new Tool.Rule((HolderSet<Block>)HolderSet.direct(CraftBlockType.bukkitToMinecraft(block).builtInRegistryHolder()), this.handle.speed(), this.handle.correctForDrops());
        }
        
        @Override
        public void setBlocks(final Collection<Material> blocks) {
            Preconditions.checkArgument(blocks != null, (Object)"blocks must not be null");
            for (final Material material : blocks) {
                Preconditions.checkArgument(material.isBlock(), "blocks contains non-block type: %s", material.getKey());
            }
            this.handle = new Tool.Rule((HolderSet<Block>)HolderSet.direct((List<? extends Holder<Object>>)blocks.stream().map((Function<? super Material, ?>)CraftBlockType::bukkitToMinecraft).map((Function<? super Object, ?>)Block::builtInRegistryHolder).collect((Collector<? super Object, ?, List<? extends Holder<T>>>)Collectors.toList())), this.handle.speed(), this.handle.correctForDrops());
        }
        
        @Override
        public void setBlocks(final Tag<Material> tag) {
            Preconditions.checkArgument(tag instanceof CraftBlockTag, (Object)"tag must be a block tag");
            this.handle = new Tool.Rule(((CraftBlockTag)tag).getHandle(), this.handle.speed(), this.handle.correctForDrops());
        }
        
        @Override
        public Float getSpeed() {
            return this.handle.speed().orElse(null);
        }
        
        @Override
        public void setSpeed(final Float speed) {
            Preconditions.checkArgument(speed == null || speed > 0.0f, (Object)"speed must be positive");
            this.handle = new Tool.Rule(this.handle.blocks(), Optional.ofNullable(speed), this.handle.correctForDrops());
        }
        
        @Override
        public Boolean isCorrectForDrops() {
            return this.handle.correctForDrops().orElse(null);
        }
        
        @Override
        public void setCorrectForDrops(final Boolean correct) {
            this.handle = new Tool.Rule(this.handle.blocks(), this.handle.speed(), Optional.ofNullable(correct));
        }
        
        @Override
        public int hashCode() {
            int hash = 5;
            hash = 97 * hash + this.handle.hashCode();
            return hash;
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (this.getClass() != obj.getClass()) {
                return false;
            }
            final CraftToolRule other = (CraftToolRule)obj;
            return Objects.equals(this.handle, other.handle);
        }
        
        @Override
        public String toString() {
            return "CraftToolRule{rule=" + String.valueOf(this.handle);
        }
    }
}
