/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import net.minecraft.util.datafix.fixes.References;

public class ScoreboardDisplayNameFix
extends DataFix {
    private final String name;
    private final DSL.TypeReference type;
    private static transient /* synthetic */ String WfnGsPOxiQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ScoreboardDisplayNameFix(Schema outputSchema, String name, DSL.TypeReference type) {
        super(outputSchema, false);
        this.name = name;
        this.type = type;
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(this.type);
        OpticFinder<?> opticFinder = type.findField("DisplayName");
        OpticFinder<?> opticFinder1 = DSL.typeFinder(this.getInputSchema().getType(References.TEXT_COMPONENT));
        return this.fixTypeEverywhereTyped(this.name, type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.update(opticFinder1, pair -> pair.mapSecond(LegacyComponentDataFixUtils::createTextComponentJson))));
    }
}

