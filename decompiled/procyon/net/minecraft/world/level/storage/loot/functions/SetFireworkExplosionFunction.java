// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import java.util.Objects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Optional;
import net.minecraft.world.item.component.FireworkExplosion;
import com.mojang.serialization.MapCodec;

public class SetFireworkExplosionFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetFireworkExplosionFunction> CODEC;
    public static final FireworkExplosion DEFAULT_VALUE;
    final Optional<FireworkExplosion.Shape> shape;
    final Optional<IntList> colors;
    final Optional<IntList> fadeColors;
    final Optional<Boolean> trail;
    final Optional<Boolean> twinkle;
    
    public SetFireworkExplosionFunction(final List<LootItemCondition> predicates, final Optional<FireworkExplosion.Shape> shape, final Optional<IntList> colors, final Optional<IntList> fadeColors, final Optional<Boolean> trail, final Optional<Boolean> twinkle) {
        super(predicates);
        this.shape = shape;
        this.colors = colors;
        this.fadeColors = fadeColors;
        this.trail = trail;
        this.twinkle = twinkle;
    }
    
    @Override
    protected ItemStack run(final ItemStack stack, final LootContext context) {
        stack.update(DataComponents.FIREWORK_EXPLOSION, SetFireworkExplosionFunction.DEFAULT_VALUE, this::apply);
        return stack;
    }
    
    private FireworkExplosion apply(final FireworkExplosion fireworkExplosion) {
        final Optional<FireworkExplosion.Shape> shape = this.shape;
        Objects.requireNonNull(fireworkExplosion);
        final FireworkExplosion.Shape shape2 = shape.orElseGet(fireworkExplosion::shape);
        final Optional<IntList> colors = this.colors;
        Objects.requireNonNull(fireworkExplosion);
        final IntList colors2 = colors.orElseGet(fireworkExplosion::colors);
        final Optional<IntList> fadeColors = this.fadeColors;
        Objects.requireNonNull(fireworkExplosion);
        final IntList fadeColors2 = fadeColors.orElseGet(fireworkExplosion::fadeColors);
        final Optional<Boolean> trail = this.trail;
        Objects.requireNonNull(fireworkExplosion);
        final boolean booleanValue = trail.orElseGet(fireworkExplosion::hasTrail);
        final Optional<Boolean> twinkle = this.twinkle;
        Objects.requireNonNull(fireworkExplosion);
        return new FireworkExplosion(shape2, colors2, fadeColors2, booleanValue, twinkle.orElseGet(fireworkExplosion::hasTwinkle));
    }
    
    @Override
    public LootItemFunctionType<SetFireworkExplosionFunction> getType() {
        return LootItemFunctions.SET_FIREWORK_EXPLOSION;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P5<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Optional, Optional, Optional, Optional, Optional>)instance.group(FireworkExplosion.Shape.CODEC.optionalFieldOf("shape").forGetter(setFireworkExplosionFunction -> setFireworkExplosionFunction.shape), FireworkExplosion.COLOR_LIST_CODEC.optionalFieldOf("colors").forGetter(setFireworkExplosionFunction -> setFireworkExplosionFunction.colors), FireworkExplosion.COLOR_LIST_CODEC.optionalFieldOf("fade_colors").forGetter(setFireworkExplosionFunction -> setFireworkExplosionFunction.fadeColors), Codec.BOOL.optionalFieldOf("trail").forGetter(setFireworkExplosionFunction -> setFireworkExplosionFunction.trail), Codec.BOOL.optionalFieldOf("twinkle").forGetter(setFireworkExplosionFunction -> setFireworkExplosionFunction.twinkle))).apply(instance, SetFireworkExplosionFunction::new));
        DEFAULT_VALUE = new FireworkExplosion(FireworkExplosion.Shape.SMALL_BALL, IntList.of(), IntList.of(), false, false);
    }
}
