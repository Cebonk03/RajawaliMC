// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;

public class SetItemDamageFunction extends LootItemConditionalFunction
{
    private static final Logger LOGGER;
    public static final MapCodec<SetItemDamageFunction> CODEC;
    private final NumberProvider damage;
    private final boolean add;
    
    private SetItemDamageFunction(final List<LootItemCondition> predicates, final NumberProvider damage, final boolean add) {
        super(predicates);
        this.damage = damage;
        this.add = add;
    }
    
    @Override
    public LootItemFunctionType<SetItemDamageFunction> getType() {
        return LootItemFunctions.SET_DAMAGE;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.damage.getReferencedContextParams();
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        if (stack.isDamageableItem()) {
            final int maxDamage = stack.getMaxDamage();
            final float f = this.add ? (1.0f - stack.getDamageValue() / (float)maxDamage) : 0.0f;
            final float f2 = 1.0f - Mth.clamp(this.damage.getFloat(context) + f, 0.0f, 1.0f);
            stack.setDamageValue(Mth.floor(f2 * maxDamage));
        }
        else {
            SetItemDamageFunction.LOGGER.warn("Couldn't set damage of loot item {}", stack);
        }
        return stack;
    }
    
    public static Builder<?> setDamage(final NumberProvider damageValue) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetItemDamageFunction(list, damageValue, false));
    }
    
    public static Builder<?> setDamage(final NumberProvider damageValue, final boolean add) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetItemDamageFunction(list, damageValue, add));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, NumberProvider, Boolean>)instance.group(NumberProviders.CODEC.fieldOf("damage").forGetter(setItemDamageFunction -> setItemDamageFunction.damage), Codec.BOOL.fieldOf("add").orElse(false).forGetter(setItemDamageFunction -> setItemDamageFunction.add))).apply(instance, SetItemDamageFunction::new));
    }
}
