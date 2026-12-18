// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.stream.Stream;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.OpticFinder;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.function.Function;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.DataFix;

public class AttributesRenameFix extends DataFix
{
    private final String name;
    private final UnaryOperator<String> renames;
    
    public AttributesRenameFix(final Schema outputSchema, final String name, final UnaryOperator<String> renames) {
        super(outputSchema, false);
        this.name = name;
        this.renames = renames;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return TypeRewriteRule.seq(this.fixTypeEverywhereTyped(this.name + " (Components)", this.getInputSchema().getType(References.DATA_COMPONENTS), this::fixDataComponents), new TypeRewriteRule[] { this.fixTypeEverywhereTyped(this.name + " (Entity)", this.getInputSchema().getType(References.ENTITY), this::fixEntity), this.fixTypeEverywhereTyped(this.name + " (Player)", this.getInputSchema().getType(References.PLAYER), this::fixEntity) });
    }
    
    private Typed<?> fixDataComponents(final Typed<?> dataComponents) {
        return (Typed<?>)dataComponents.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("minecraft:attribute_modifiers", dynamic1 -> dynamic1.update("modifiers", dynamic2 -> {
            dynamic2.asStreamOpt().result().map(stream -> stream.map(this::fixTypeField));
            Objects.requireNonNull(dynamic2);
            final Optional optional;
            return (Dynamic)DataFixUtils.orElse(optional.map(dynamic2::createList), dynamic2);
        })));
    }
    
    private Typed<?> fixEntity(final Typed<?> data) {
        return (Typed<?>)data.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("attributes", dynamic1 -> {
            dynamic1.asStreamOpt().result().map(stream -> stream.map(this::fixIdField));
            Objects.requireNonNull(dynamic1);
            final Optional optional;
            return (Dynamic)DataFixUtils.orElse(optional.map(dynamic1::createList), dynamic1);
        }));
    }
    
    private Dynamic<?> fixIdField(final Dynamic<?> data) {
        return ExtraDataFixUtils.fixStringField(data, "id", this.renames);
    }
    
    private Dynamic<?> fixTypeField(final Dynamic<?> data) {
        return ExtraDataFixUtils.fixStringField(data, "type", this.renames);
    }
}
