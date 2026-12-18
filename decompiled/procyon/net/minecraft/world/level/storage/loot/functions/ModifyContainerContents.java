// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulators;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;
import com.mojang.serialization.MapCodec;

public class ModifyContainerContents extends LootItemConditionalFunction
{
    public static final MapCodec<ModifyContainerContents> CODEC;
    private final ContainerComponentManipulator<?> component;
    private final LootItemFunction modifier;
    
    private ModifyContainerContents(final List<LootItemCondition> predicates, final ContainerComponentManipulator<?> components, final LootItemFunction modifier) {
        super(predicates);
        this.component = components;
        this.modifier = modifier;
    }
    
    @Override
    public LootItemFunctionType<ModifyContainerContents> getType() {
        return LootItemFunctions.MODIFY_CONTENTS;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        if (stack.isEmpty()) {
            return stack;
        }
        this.component.modifyItems(stack, itemStack -> this.modifier.apply(itemStack, context));
        return stack;
    }
    
    @Override
    public void validate(final ValidationContext context) {
        super.validate(context);
        this.modifier.validate(context.forChild(new ProblemReporter.FieldPathElement("modifier")));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, ContainerComponentManipulator, LootItemFunction>)instance.group(ContainerComponentManipulators.CODEC.fieldOf("component").forGetter(modifyContainerContents -> modifyContainerContents.component), LootItemFunctions.ROOT_CODEC.fieldOf("modifier").forGetter(modifyContainerContents -> modifyContainerContents.modifier))).apply(instance, ModifyContainerContents::new));
    }
}
