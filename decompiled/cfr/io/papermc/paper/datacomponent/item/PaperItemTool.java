/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.item.Tool;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.util.MCUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.kyori.adventure.util.TriState;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.component.Tool;
import org.bukkit.block.BlockType;
import org.bukkit.craftbukkit.util.Handleable;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

public record PaperItemTool(net.minecraft.world.item.component.Tool impl) implements Tool,
Handleable<net.minecraft.world.item.component.Tool>
{
    private static transient /* synthetic */ String DPBSSjQcbb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static List<Tool.Rule> convert(List<Tool.Rule> tool) {
        return MCUtil.transformUnmodifiable(tool, nms -> new PaperRule(PaperRegistrySets.convertToApi(RegistryKey.BLOCK, nms.blocks()), nms.speed().orElse(null), TriState.byBoolean(nms.correctForDrops().orElse(null))));
    }

    @Override
    public net.minecraft.world.item.component.Tool getHandle() {
        return this.impl;
    }

    @Override
    public @Unmodifiable List<Tool.Rule> rules() {
        return PaperItemTool.convert(this.impl.rules());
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

    record PaperRule(RegistryKeySet<BlockType> blocks, @Nullable Float speed, TriState correctForDrops) implements Tool.Rule
    {
        private static transient /* synthetic */ String FOMBqkNJsY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static PaperRule fromUnsafe(RegistryKeySet<BlockType> blocks, @Nullable Float speed, TriState correctForDrops) {
            Preconditions.checkArgument(speed == null || speed.floatValue() > 0.0f, "speed must be positive");
            return new PaperRule(blocks, speed, correctForDrops);
        }
    }

    static final class BuilderImpl
    implements Tool.Builder {
        private final List<Tool.Rule> rules = new ObjectArrayList<Tool.Rule>();
        private int damage = 1;
        private float miningSpeed = 1.0f;
        private boolean canDestroyBlocksInCreative = true;
        private static transient /* synthetic */ String TImJsbklNH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public Tool.Builder damagePerBlock(int damage) {
            Preconditions.checkArgument(damage >= 0, "damage must be non-negative, was %s", damage);
            this.damage = damage;
            return this;
        }

        @Override
        public Tool.Builder defaultMiningSpeed(float miningSpeed) {
            this.miningSpeed = miningSpeed;
            return this;
        }

        @Override
        public Tool.Builder addRule(Tool.Rule rule) {
            this.rules.add(new Tool.Rule(PaperRegistrySets.convertToNms(Registries.BLOCK, Conversions.global().lookup(), rule.blocks()), Optional.ofNullable(rule.speed()), Optional.ofNullable(rule.correctForDrops().toBoolean())));
            return this;
        }

        @Override
        public Tool.Builder canDestroyBlocksInCreative(boolean canDestroyBlocksInCreative) {
            this.canDestroyBlocksInCreative = canDestroyBlocksInCreative;
            return this;
        }

        @Override
        public Tool.Builder addRules(Collection<Tool.Rule> rules) {
            rules.forEach(this::addRule);
            return this;
        }

        @Override
        public Tool build() {
            return new PaperItemTool(new net.minecraft.world.item.component.Tool(new ObjectArrayList<Tool.Rule>(this.rules), this.miningSpeed, this.damage, this.canDestroyBlocksInCreative));
        }
    }
}

