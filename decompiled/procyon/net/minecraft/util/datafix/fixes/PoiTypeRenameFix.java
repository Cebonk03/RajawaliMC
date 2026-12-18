// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.DataResult;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import java.util.stream.Stream;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.Function;

public class PoiTypeRenameFix extends AbstractPoiSectionFix
{
    private final Function<String, String> renamer;
    
    public PoiTypeRenameFix(final Schema schema, final String name, final Function<String, String> renamer) {
        super(schema, name);
        this.renamer = renamer;
    }
    
    @Override
    protected <T> Stream<Dynamic<T>> processRecords(final Stream<Dynamic<T>> records) {
        return records.map(dynamic -> dynamic.update("type", dynamic1 -> {
            dynamic1.asString().map(this.renamer);
            Objects.requireNonNull(dynamic1);
            final DataResult dataResult;
            return (Dynamic)DataFixUtils.orElse(dataResult.map(dynamic1::createString).result(), dynamic1);
        }));
    }
}
