// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

public class ItemStackUUIDFix extends AbstractUUIDFix
{
    public ItemStackUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.ITEM_STACK);
    }
    
    public TypeRewriteRule makeRule() {
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        return this.fixTypeEverywhereTyped("ItemStackUUIDFix", this.getInputSchema().getType(super.typeReference), typed -> {
            final OpticFinder<?> opticFinder2 = typed.getType().findField("tag");
            return typed.updateTyped((OpticFinder)opticFinder2, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
                dynamic = this.updateAttributeModifiers(dynamic);
                if (typed.getOptional(opticFinder).map(pair -> "minecraft:player_head".equals(pair.getSecond())).orElse(false)) {
                    dynamic = this.updateSkullOwner(dynamic);
                }
                return dynamic;
            }));
        });
    }
    
    private Dynamic<?> updateAttributeModifiers(final Dynamic<?> dynamic) {
        return dynamic.update("AttributeModifiers", dynamic1 -> dynamic.createList(dynamic1.asStream().map(dynamic2 -> AbstractUUIDFix.replaceUUIDLeastMost(dynamic2, "UUID", "UUID").orElse(dynamic2))));
    }
    
    private Dynamic<?> updateSkullOwner(final Dynamic<?> dynamic) {
        return dynamic.update("SkullOwner", dynamic1 -> AbstractUUIDFix.replaceUUIDString(dynamic1, "Id", "Id").orElse(dynamic1));
    }
}
