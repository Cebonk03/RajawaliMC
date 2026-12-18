/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.util.datafix.fixes.NamedEntityFix;

public class EntityVariantFix
extends NamedEntityFix {
    private final String fieldName;
    private final IntFunction<String> idConversions;
    private static transient /* synthetic */ String FzMQUvVnrE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EntityVariantFix(Schema outputSchema, String name, DSL.TypeReference type, String entityName, String fieldName, IntFunction<String> idConversions) {
        super(outputSchema, false, name, type, entityName);
        this.fieldName = fieldName;
        this.idConversions = idConversions;
    }

    private static <T> Dynamic<T> updateAndRename(Dynamic<T> dynamic, String fieldName, String newFieldName, Function<Dynamic<T>, Dynamic<T>> fixer) {
        return dynamic.map(object -> {
            DynamicOps<Object> ops = dynamic.getOps();
            Function<Object, Object> function = object1 -> ((Dynamic)fixer.apply(new Dynamic<Object>(ops, object1))).getValue();
            return ops.get(object, fieldName).map(object1 -> ops.set(object, newFieldName, function.apply(object1))).result().orElse(object);
        });
    }

    @Override
    protected Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), dynamic -> EntityVariantFix.updateAndRename(dynamic, this.fieldName, "variant", dynamic1 -> DataFixUtils.orElse(dynamic1.asNumber().map(number -> dynamic1.createString(this.idConversions.apply(number.intValue()))).result(), dynamic1)));
    }
}

