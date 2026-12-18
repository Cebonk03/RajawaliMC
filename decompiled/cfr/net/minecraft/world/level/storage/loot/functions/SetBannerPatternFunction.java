/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetBannerPatternFunction
extends LootItemConditionalFunction {
    public static final MapCodec<SetBannerPatternFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> SetBannerPatternFunction.commonFields(instance).and(instance.group(((MapCodec)BannerPatternLayers.CODEC.fieldOf("patterns")).forGetter(setBannerPatternFunction -> setBannerPatternFunction.patterns), ((MapCodec)Codec.BOOL.fieldOf("append")).forGetter(setBannerPatternFunction -> setBannerPatternFunction.append))).apply((Applicative<SetBannerPatternFunction, ?>)instance, SetBannerPatternFunction::new));
    private final BannerPatternLayers patterns;
    private final boolean append;
    private static transient /* synthetic */ String BaINWzqDzZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    SetBannerPatternFunction(List<LootItemCondition> predicates, BannerPatternLayers patterns, boolean append) {
        super(predicates);
        this.patterns = patterns;
        this.append = append;
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        if (this.append) {
            stack.update(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY, this.patterns, (bannerPatternLayers, bannerPatternLayers1) -> new BannerPatternLayers.Builder().addAll((BannerPatternLayers)bannerPatternLayers).addAll((BannerPatternLayers)bannerPatternLayers1).build());
        } else {
            stack.set(DataComponents.BANNER_PATTERNS, this.patterns);
        }
        return stack;
    }

    public LootItemFunctionType<SetBannerPatternFunction> getType() {
        return LootItemFunctions.SET_BANNER_PATTERN;
    }

    public static Builder setBannerPattern(boolean append) {
        return new Builder(append);
    }

    public static class Builder
    extends LootItemConditionalFunction.Builder<Builder> {
        private final BannerPatternLayers.Builder patterns = new BannerPatternLayers.Builder();
        private final boolean append;
        private static transient /* synthetic */ String rYAiDoUCTY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        Builder(boolean append) {
            this.append = append;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new SetBannerPatternFunction(this.getConditions(), this.patterns.build(), this.append);
        }

        public Builder addPattern(Holder<BannerPattern> pattern, DyeColor color) {
            this.patterns.add(pattern, color);
            return this;
        }
    }
}

