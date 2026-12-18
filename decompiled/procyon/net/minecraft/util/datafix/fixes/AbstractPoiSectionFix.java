// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.DataFixUtils;
import java.util.stream.Stream;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public abstract class AbstractPoiSectionFix extends DataFix
{
    private final String name;
    
    public AbstractPoiSectionFix(final Schema outputSchema, final String name) {
        super(outputSchema, false);
        this.name = name;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<Pair<String, Dynamic<?>>> type = DSL.named(References.POI_CHUNK.typeName(), DSL.remainderType());
        if (!Objects.equals(type, this.getInputSchema().getType(References.POI_CHUNK))) {
            throw new IllegalStateException("Poi type is not what was expected.");
        }
        return this.fixTypeEverywhere(this.name, type, dynamicOps -> pair -> pair.mapSecond(this::cap));
    }
    
    private <T> Dynamic<T> cap(final Dynamic<T> dynamic) {
        return dynamic.update("Sections", dynamic1 -> dynamic1.updateMapValues(pair -> pair.mapSecond(this::processSection)));
    }
    
    private Dynamic<?> processSection(final Dynamic<?> dynamic) {
        return dynamic.update("Records", this::processSectionRecords);
    }
    
    private <T> Dynamic<T> processSectionRecords(final Dynamic<T> dynamic) {
        return DataFixUtils.orElse(dynamic.asStreamOpt().result().map(stream -> dynamic.createList(this.processRecords((Stream<Dynamic<Object>>)stream))), dynamic);
    }
    
    protected abstract <T> Stream<Dynamic<T>> processRecords(final Stream<Dynamic<T>> p0);
}
