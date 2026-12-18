// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class EntityCustomNameToComponentFix extends DataFix
{
    public EntityCustomNameToComponentFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ENTITY);
        final Type<?> type2 = this.getOutputSchema().getType(References.ENTITY);
        final OpticFinder<String> opticFinder = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        final OpticFinder<String> opticFinder2 = (OpticFinder<String>)type.findField("CustomName");
        final Type<?> type3 = type2.findFieldType("CustomName");
        return this.fixTypeEverywhereTyped("EntityCustomNameToComponentFix", type, type2, typed -> fixEntity((Typed<?>)typed, type1, opticFinder, opticFinder1, (Type<Object>)type2));
    }
    
    private static <T> Typed<?> fixEntity(final Typed<?> data, final Type<?> entityType, final OpticFinder<String> customNameOptic, final OpticFinder<String> idOptic, final Type<T> newType) {
        final Optional<String> optional = data.getOptional((OpticFinder)idOptic);
        if (optional.isEmpty()) {
            return ExtraDataFixUtils.cast(entityType, data);
        }
        if (optional.get().isEmpty()) {
            return Util.writeAndReadTypedOrThrow(data, entityType, dynamic1 -> dynamic1.remove("CustomName"));
        }
        final String string = data.getOptional((OpticFinder)customNameOptic).orElse("");
        final Dynamic<?> dynamic = fixCustomName((DynamicOps<?>)data.getOps(), optional.get(), string);
        return (Typed<?>)data.set((OpticFinder)idOptic, (Typed)Util.readTypedOrThrow(newType, dynamic));
    }
    
    private static <T> Dynamic<T> fixCustomName(final DynamicOps<T> ops, final String customName, final String id) {
        return "minecraft:commandblock_minecart".equals(id) ? new Dynamic<T>(ops, ops.createString(customName)) : LegacyComponentDataFixUtils.createPlainTextComponent(ops, customName);
    }
}
