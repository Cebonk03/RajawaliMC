/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.util.datafix.fixes.AbstractPoiSectionFix;

public class PoiTypeRenameFix
extends AbstractPoiSectionFix {
    private final Function<String, String> renamer;
    private static transient /* synthetic */ String ewpQKmlvkS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PoiTypeRenameFix(Schema schema, String name, Function<String, String> renamer) {
        super(schema, name);
        this.renamer = renamer;
    }

    @Override
    protected <T> Stream<Dynamic<T>> processRecords(Stream<Dynamic<T>> records) {
        return records.map(dynamic -> dynamic.update("type", dynamic1 -> DataFixUtils.orElse(dynamic1.asString().map(this.renamer).map(dynamic1::createString).result(), dynamic1)));
    }
}

