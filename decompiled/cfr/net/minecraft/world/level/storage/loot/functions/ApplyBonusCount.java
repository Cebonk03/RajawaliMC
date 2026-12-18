/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ApplyBonusCount
extends LootItemConditionalFunction {
    private static final Map<Identifier, FormulaType> FORMULAS = Stream.of(BinomialWithBonusCount.TYPE, OreDrops.TYPE, UniformBonusCount.TYPE).collect(Collectors.toMap(FormulaType::id, Function.identity()));
    private static final Codec<FormulaType> FORMULA_TYPE_CODEC = Identifier.CODEC.comapFlatMap(identifier -> {
        FormulaType formulaType = FORMULAS.get(identifier);
        return formulaType != null ? DataResult.success(formulaType) : DataResult.error(() -> "No formula type with id: '" + String.valueOf(identifier) + "'");
    }, FormulaType::id);
    private static final MapCodec<Formula> FORMULA_CODEC = ExtraCodecs.dispatchOptionalValue("formula", "parameters", FORMULA_TYPE_CODEC, Formula::getType, FormulaType::codec);
    public static final MapCodec<ApplyBonusCount> CODEC = RecordCodecBuilder.mapCodec(instance -> ApplyBonusCount.commonFields(instance).and(instance.group(((MapCodec)Enchantment.CODEC.fieldOf("enchantment")).forGetter(applyBonusCount -> applyBonusCount.enchantment), FORMULA_CODEC.forGetter(applyBonusCount -> applyBonusCount.formula))).apply((Applicative<ApplyBonusCount, ?>)instance, ApplyBonusCount::new));
    private final Holder<Enchantment> enchantment;
    private final Formula formula;
    private static transient /* synthetic */ String fWFGuXCFOi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ApplyBonusCount(List<LootItemCondition> predicates, Holder<Enchantment> enchantment, Formula formula) {
        super(predicates);
        this.enchantment = enchantment;
        this.formula = formula;
    }

    public LootItemFunctionType<ApplyBonusCount> getType() {
        return LootItemFunctions.APPLY_BONUS;
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.TOOL);
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        ItemStack itemStack = context.getOptionalParameter(LootContextParams.TOOL);
        if (itemStack != null) {
            int itemEnchantmentLevel = EnchantmentHelper.getItemEnchantmentLevel(this.enchantment, itemStack);
            int i = this.formula.calculateNewCount(context.getRandom(), stack.getCount(), itemEnchantmentLevel);
            stack.setCount(i);
        }
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> addBonusBinomialDistributionCount(Holder<Enchantment> enchantment, float probability, int extraRounds) {
        return ApplyBonusCount.simpleBuilder(list -> new ApplyBonusCount((List<LootItemCondition>)list, enchantment, new BinomialWithBonusCount(extraRounds, probability)));
    }

    public static LootItemConditionalFunction.Builder<?> addOreBonusCount(Holder<Enchantment> enchantment) {
        return ApplyBonusCount.simpleBuilder(list -> new ApplyBonusCount((List<LootItemCondition>)list, enchantment, OreDrops.INSTANCE));
    }

    public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Holder<Enchantment> enchantment) {
        return ApplyBonusCount.simpleBuilder(list -> new ApplyBonusCount((List<LootItemCondition>)list, enchantment, new UniformBonusCount(1)));
    }

    public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Holder<Enchantment> enchantment, int bonusMultiplier) {
        return ApplyBonusCount.simpleBuilder(list -> new ApplyBonusCount((List<LootItemCondition>)list, enchantment, new UniformBonusCount(bonusMultiplier)));
    }

    static interface Formula {
        public int calculateNewCount(RandomSource var1, int var2, int var3);

        public FormulaType getType();
    }

    record UniformBonusCount(int bonusMultiplier) implements Formula
    {
        public static final Codec<UniformBonusCount> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)Codec.INT.fieldOf("bonusMultiplier")).forGetter(UniformBonusCount::bonusMultiplier)).apply((Applicative<UniformBonusCount, ?>)instance, UniformBonusCount::new));
        public static final FormulaType TYPE = new FormulaType(Identifier.withDefaultNamespace("uniform_bonus_count"), CODEC);
        private static transient /* synthetic */ String ZqwOciOdmu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel) {
            return originalCount + random.nextInt(this.bonusMultiplier * enchantmentLevel + 1);
        }

        @Override
        public FormulaType getType() {
            return TYPE;
        }
    }

    record OreDrops() implements Formula
    {
        public static final OreDrops INSTANCE = new OreDrops();
        public static final Codec<OreDrops> CODEC = MapCodec.unitCodec(INSTANCE);
        public static final FormulaType TYPE = new FormulaType(Identifier.withDefaultNamespace("ore_drops"), CODEC);
        private static transient /* synthetic */ String UewzifZvAx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel) {
            if (enchantmentLevel > 0) {
                int i = random.nextInt(enchantmentLevel + 2) - 1;
                if (i < 0) {
                    i = 0;
                }
                return originalCount * (i + 1);
            }
            return originalCount;
        }

        @Override
        public FormulaType getType() {
            return TYPE;
        }
    }

    record BinomialWithBonusCount(int extraRounds, float probability) implements Formula
    {
        private static final Codec<BinomialWithBonusCount> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)Codec.INT.fieldOf("extra")).forGetter(BinomialWithBonusCount::extraRounds), ((MapCodec)Codec.FLOAT.fieldOf("probability")).forGetter(BinomialWithBonusCount::probability)).apply((Applicative<BinomialWithBonusCount, ?>)instance, BinomialWithBonusCount::new));
        public static final FormulaType TYPE = new FormulaType(Identifier.withDefaultNamespace("binomial_with_bonus_count"), CODEC);
        private static transient /* synthetic */ String xdgAsuCHOm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel) {
            for (int i = 0; i < enchantmentLevel + this.extraRounds; ++i) {
                if (!(random.nextFloat() < this.probability)) continue;
                ++originalCount;
            }
            return originalCount;
        }

        @Override
        public FormulaType getType() {
            return TYPE;
        }
    }

    record FormulaType(Identifier id, Codec<? extends Formula> codec) {
        private static transient /* synthetic */ String WvZljUlvBa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

