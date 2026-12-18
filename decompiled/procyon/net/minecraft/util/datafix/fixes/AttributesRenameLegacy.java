// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.stream.Stream;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.DataFix;

public class AttributesRenameLegacy extends DataFix
{
    private final String name;
    private final UnaryOperator<String> renames;
    
    public AttributesRenameLegacy(final Schema outputSchema, final String name, final UnaryOperator<String> renames) {
        super(outputSchema, false);
        this.name = name;
        this.renames = renames;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<?> opticFinder = type.findField("tag");
        return TypeRewriteRule.seq(this.fixTypeEverywhereTyped(this.name + " (ItemStack)", type, typed -> typed.updateTyped(opticFinder, (Function)this::fixItemStackTag)), new TypeRewriteRule[] { this.fixTypeEverywhereTyped(this.name + " (Entity)", this.getInputSchema().getType(References.ENTITY), this::fixEntity), this.fixTypeEverywhereTyped(this.name + " (Player)", this.getInputSchema().getType(References.PLAYER), this::fixEntity) });
    }
    
    private Dynamic<?> fixName(final Dynamic<?> name) {
        final Optional<Object> map = name.asString().result().map((Function<? super String, ?>)this.renames);
        Objects.requireNonNull(name);
        return DataFixUtils.orElse((Optional<? extends Dynamic<?>>)map.map((Function<? super Object, ?>)name::createString), name);
    }
    
    private Typed<?> fixItemStackTag(final Typed<?> itemStackTag) {
        return (Typed<?>)itemStackTag.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("AttributeModifiers", dynamic1 -> {
            dynamic1.asStreamOpt().result().map(stream -> stream.map(dynamic2 -> dynamic2.update("AttributeName", this::fixName)));
            Objects.requireNonNull(dynamic1);
            final Optional optional;
            return (Dynamic)DataFixUtils.orElse(optional.map(dynamic1::createList), dynamic1);
        }));
    }
    
    private Typed<?> fixEntity(final Typed<?> entityTag) {
        return (Typed<?>)entityTag.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("Attributes", dynamic1 -> {
            dynamic1.asStreamOpt().result().map(stream -> stream.map(dynamic2 -> dynamic2.update("Name", this::fixName)));
            Objects.requireNonNull(dynamic1);
            final Optional optional;
            return (Dynamic)DataFixUtils.orElse(optional.map(dynamic1::createList), dynamic1);
        }));
    }
}
