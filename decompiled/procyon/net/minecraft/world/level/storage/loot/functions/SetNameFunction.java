// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import com.mojang.logging.LogUtils;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.entity.Entity;
import java.util.function.UnaryOperator;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;

public class SetNameFunction extends LootItemConditionalFunction
{
    private static final Logger LOGGER;
    public static final MapCodec<SetNameFunction> CODEC;
    private final Optional<Component> name;
    private final Optional<LootContext.EntityTarget> resolutionContext;
    private final Target target;
    
    private SetNameFunction(final List<LootItemCondition> predicates, final Optional<Component> name, final Optional<LootContext.EntityTarget> resolutionContext, final Target target) {
        super(predicates);
        this.name = name;
        this.resolutionContext = resolutionContext;
        this.target = target;
    }
    
    @Override
    public LootItemFunctionType<SetNameFunction> getType() {
        return LootItemFunctions.SET_NAME;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.resolutionContext.map(entityTarget -> Set.of(entityTarget.contextParam())).orElse(Set.of());
    }
    
    public static UnaryOperator<Component> createResolver(final LootContext lootContext, final LootContext.EntityTarget resolutionContext) {
        if (resolutionContext != null) {
            final Entity entity = lootContext.getOptionalParameter(resolutionContext.contextParam());
            if (entity != null) {
                final CommandSourceStack commandSourceStack = entity.createCommandSourceStackForNameResolution(lootContext.getLevel()).withPermission(LevelBasedPermissionSet.GAMEMASTER);
                return (UnaryOperator<Component>)(component -> {
                    try {
                        return ComponentUtils.updateForEntity(commandSourceStack, component, entity, 0);
                    }
                    catch (final CommandSyntaxException var4) {
                        SetNameFunction.LOGGER.warn("Failed to resolve text component", var4);
                        return component;
                    }
                });
            }
        }
        return (UnaryOperator<Component>)(component -> component);
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        this.name.ifPresent(component -> stack.set(this.target.component(), createResolver(context, this.resolutionContext.orElse(null)).apply(component)));
        return stack;
    }
    
    public static Builder<?> setName(final Component name, final Target target) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetNameFunction(list, Optional.of(name), Optional.empty(), target));
    }
    
    public static Builder<?> setName(final Component name, final Target target, final LootContext.EntityTarget resolutionContext) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetNameFunction(list, Optional.of(name), Optional.of(resolutionContext), target));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P3<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Optional, Optional, Target>)instance.group(ComponentSerialization.CODEC.optionalFieldOf("name").forGetter(setNameFunction -> setNameFunction.name), LootContext.EntityTarget.CODEC.optionalFieldOf("entity").forGetter(setNameFunction -> setNameFunction.resolutionContext), Target.CODEC.optionalFieldOf("target", Target.CUSTOM_NAME).forGetter(setNameFunction -> setNameFunction.target))).apply(instance, SetNameFunction::new));
    }
    
    public enum Target implements StringRepresentable
    {
        CUSTOM_NAME("custom_name"), 
        ITEM_NAME("item_name");
        
        public static final Codec<Target> CODEC;
        private final String name;
        
        private Target(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        public DataComponentType<Component> component() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> DataComponents.CUSTOM_NAME;
                case 1 -> DataComponents.ITEM_NAME;
            };
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Target::values);
        }
    }
}
