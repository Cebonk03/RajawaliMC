/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.datacomponent.item.SeededContainerLoot;
import net.kyori.adventure.key.Key;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperSeededContainerLoot(net.minecraft.world.item.component.SeededContainerLoot impl) implements SeededContainerLoot,
Handleable<net.minecraft.world.item.component.SeededContainerLoot>
{
    private static transient /* synthetic */ String XoYHIHAGyG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.SeededContainerLoot getHandle() {
        return this.impl;
    }

    @Override
    public Key lootTable() {
        return CraftNamespacedKey.fromMinecraft(this.impl.lootTable().identifier());
    }

    @Override
    public long seed() {
        return this.impl.seed();
    }

    static final class BuilderImpl
    implements SeededContainerLoot.Builder {
        private long seed = 0L;
        private Key key;
        private static transient /* synthetic */ String kbtRdoINzd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl(Key key) {
            this.key = key;
        }

        @Override
        public SeededContainerLoot.Builder lootTable(Key key) {
            this.key = key;
            return this;
        }

        @Override
        public SeededContainerLoot.Builder seed(long seed) {
            this.seed = seed;
            return this;
        }

        @Override
        public SeededContainerLoot build() {
            return new PaperSeededContainerLoot(new net.minecraft.world.item.component.SeededContainerLoot(ResourceKey.create(Registries.LOOT_TABLE, PaperAdventure.asVanilla(this.key)), this.seed));
        }
    }
}

