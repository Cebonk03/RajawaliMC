/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;

public class AllOfCondition
extends CompositeLootItemCondition {
    public static final MapCodec<AllOfCondition> CODEC = AllOfCondition.createCodec(AllOfCondition::new);
    public static final Codec<AllOfCondition> INLINE_CODEC = AllOfCondition.createInlineCodec(AllOfCondition::new);
    private static transient /* synthetic */ String PoZSwPbval = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    AllOfCondition(List<LootItemCondition> conditions) {
        super(conditions, Util.allOf(conditions));
    }

    public static AllOfCondition allOf(List<LootItemCondition> conditions) {
        return new AllOfCondition(List.copyOf(conditions));
    }

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.ALL_OF;
    }

    public static Builder allOf(LootItemCondition.Builder ... conditions) {
        return new Builder(conditions);
    }

    public static class Builder
    extends CompositeLootItemCondition.Builder {
        private static transient /* synthetic */ String oMODypZzCH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Builder(LootItemCondition.Builder ... conditions) {
            super(conditions);
        }

        @Override
        public Builder and(LootItemCondition.Builder condition) {
            this.addTerm(condition);
            return this;
        }

        @Override
        protected LootItemCondition create(List<LootItemCondition> conditions) {
            return new AllOfCondition(conditions);
        }
    }
}

