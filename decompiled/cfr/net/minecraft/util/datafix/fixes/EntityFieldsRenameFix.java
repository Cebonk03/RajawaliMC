/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;

public class EntityFieldsRenameFix
extends NamedEntityFix {
    private final Map<String, String> renames;
    private static transient /* synthetic */ String WpWCjQviir = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EntityFieldsRenameFix(Schema outputSchema, String name, String entityName, Map<String, String> renames) {
        super(outputSchema, false, name, References.ENTITY, entityName);
        this.renames = renames;
    }

    public Dynamic<?> fixTag(Dynamic<?> tag) {
        for (Map.Entry<String, String> entry : this.renames.entrySet()) {
            tag = tag.renameField(entry.getKey(), entry.getValue());
        }
        return tag;
    }

    @Override
    protected Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::fixTag);
    }
}

