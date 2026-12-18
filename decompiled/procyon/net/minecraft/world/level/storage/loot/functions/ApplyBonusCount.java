// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import java.util.function.BiFunction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.ExtraCodecs;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.stream.Stream;
import com.mojang.serialization.DataResult;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import java.util.Map;

public class ApplyBonusCount extends LootItemConditionalFunction
{
    private static final Map<Identifier, FormulaType> FORMULAS;
    private static final Codec<FormulaType> FORMULA_TYPE_CODEC;
    private static final MapCodec<Formula> FORMULA_CODEC;
    public static final MapCodec<ApplyBonusCount> CODEC;
    private final Holder<Enchantment> enchantment;
    private final Formula formula;
    
    private ApplyBonusCount(final List<LootItemCondition> predicates, final Holder<Enchantment> enchantment, final Formula formula) {
        super(predicates);
        this.enchantment = enchantment;
        this.formula = formula;
    }
    
    @Override
    public LootItemFunctionType<ApplyBonusCount> getType() {
        return LootItemFunctions.APPLY_BONUS;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.TOOL);
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final ItemStack itemStack = context.getOptionalParameter(LootContextParams.TOOL);
        if (itemStack != null) {
            final int itemEnchantmentLevel = EnchantmentHelper.getItemEnchantmentLevel(this.enchantment, itemStack);
            final int i = this.formula.calculateNewCount(context.getRandom(), stack.getCount(), itemEnchantmentLevel);
            stack.setCount(i);
        }
        return stack;
    }
    
    public static Builder<?> addBonusBinomialDistributionCount(final Holder<Enchantment> enchantment, final float probability, final int extraRounds) {
        return LootItemConditionalFunction.simpleBuilder(list -> {
            new ApplyBonusCount(list, enchantment, new BinomialWithBonusCount(extraRounds, probability));
            return;
        });
    }
    
    public static Builder<?> addOreBonusCount(final Holder<Enchantment> enchantment) {
        return LootItemConditionalFunction.simpleBuilder(list -> new ApplyBonusCount(list, enchantment, OreDrops.INSTANCE));
    }
    
    public static Builder<?> addUniformBonusCount(final Holder<Enchantment> enchantment) {
        return LootItemConditionalFunction.simpleBuilder(list -> {
            new ApplyBonusCount(list, enchantment, new UniformBonusCount(1));
            return;
        });
    }
    
    public static Builder<?> addUniformBonusCount(final Holder<Enchantment> enchantment, final int bonusMultiplier) {
        return LootItemConditionalFunction.simpleBuilder(list -> {
            new ApplyBonusCount(list, enchantment, new UniformBonusCount(bonusMultiplier));
            return;
        });
    }
    
    static {
        FORMULAS = Stream.of(new FormulaType[] { BinomialWithBonusCount.TYPE, OreDrops.TYPE, UniformBonusCount.TYPE }).collect(Collectors.toMap((Function<? super FormulaType, ? extends Identifier>)FormulaType::id, (Function<? super FormulaType, ? extends FormulaType>)Function.identity()));
        FORMULA_TYPE_CODEC = Identifier.CODEC.comapFlatMap(identifier -> {
            final FormulaType formulaType = ApplyBonusCount.FORMULAS.get(identifier);
            return (formulaType != null) ? DataResult.success(formulaType) : DataResult.error(() -> "No formula type with id: '" + String.valueOf(identifier));
        }, (Function<? super FormulaType, ? extends Identifier>)FormulaType::id);
        FORMULA_CODEC = ExtraCodecs.dispatchOptionalValue("formula", "parameters", ApplyBonusCount.FORMULA_TYPE_CODEC, (Function<? super Formula, ? extends FormulaType>)Formula::getType, (Function<? super FormulaType, ? extends Codec<? extends Formula>>)FormulaType::codec);
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Holder, Formula>)instance.group(Enchantment.CODEC.fieldOf("enchantment").forGetter(applyBonusCount -> applyBonusCount.enchantment), ApplyBonusCount.FORMULA_CODEC.forGetter(applyBonusCount -> applyBonusCount.formula))).apply(instance, ApplyBonusCount::new));
    }
    
    record BinomialWithBonusCount(int extraRounds, float probability) implements Formula {
        private static final Codec<BinomialWithBonusCount> CODEC;
        public static final FormulaType TYPE;
        
        @Override
        public int calculateNewCount(final RandomSource random, int originalCount, final int enchantmentLevel) {
            for (int i = 0; i < enchantmentLevel + this.extraRounds; ++i) {
                if (random.nextFloat() < this.probability) {
                    ++originalCount;
                }
            }
            return originalCount;
        }
        
        @Override
        public FormulaType getType() {
            return BinomialWithBonusCount.TYPE;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("extra").forGetter(BinomialWithBonusCount::extraRounds), Codec.FLOAT.fieldOf("probability").forGetter(BinomialWithBonusCount::probability)).apply(instance, BinomialWithBonusCount::new));
            TYPE = new FormulaType(Identifier.withDefaultNamespace("binomial_with_bonus_count"), BinomialWithBonusCount.CODEC);
        }
    }
    
    record FormulaType(Identifier id, Codec<? extends Formula> codec) {}
    
    record OreDrops() implements Formula {
        public static final OreDrops INSTANCE;
        public static final Codec<OreDrops> CODEC;
        public static final FormulaType TYPE;
        
        @Override
        public int calculateNewCount(final RandomSource random, final int originalCount, final int enchantmentLevel) {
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
            return OreDrops.TYPE;
        }
        
        static {
            INSTANCE = new OreDrops();
            CODEC = MapCodec.unitCodec(OreDrops.INSTANCE);
            TYPE = new FormulaType(Identifier.withDefaultNamespace("ore_drops"), OreDrops.CODEC);
        }
    }
    
    record UniformBonusCount(int bonusMultiplier) implements Formula {
        public static final Codec<UniformBonusCount> CODEC;
        public static final FormulaType TYPE;
        
        @Override
        public int calculateNewCount(final RandomSource random, final int originalCount, final int enchantmentLevel) {
            return originalCount + random.nextInt(this.bonusMultiplier * enchantmentLevel + 1);
        }
        
        @Override
        public FormulaType getType() {
            return UniformBonusCount.TYPE;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("bonusMultiplier").forGetter(UniformBonusCount::bonusMultiplier)).apply(instance, UniformBonusCount::new));
            TYPE = new FormulaType(Identifier.withDefaultNamespace("uniform_bonus_count"), UniformBonusCount.CODEC);
        }
    }
    
    interface Formula
    {
        int calculateNewCount(final RandomSource p0, final int p1, final int p2);
        
        FormulaType getType();
    }
}
