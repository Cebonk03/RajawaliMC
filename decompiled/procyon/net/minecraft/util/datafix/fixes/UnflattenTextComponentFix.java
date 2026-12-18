// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.logging.LogUtils;
import java.util.function.Function;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.util.LenientJsonParser;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.Util;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import org.slf4j.Logger;
import com.mojang.datafixers.DataFix;

public class UnflattenTextComponentFix extends DataFix
{
    private static final Logger LOGGER;
    
    public UnflattenTextComponentFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<Pair<String, String>> type = (Type<Pair<String, String>>)this.getInputSchema().getType(References.TEXT_COMPONENT);
        final Type<?> type2 = this.getOutputSchema().getType(References.TEXT_COMPONENT);
        return this.createFixer(type, type2);
    }
    
    private <T> TypeRewriteRule createFixer(final Type<Pair<String, String>> inputType, final Type<T> outputType) {
        return this.fixTypeEverywhere("UnflattenTextComponentFix", inputType, outputType, dynamicOps -> pair -> Util.readTypedOrThrow((Type<Object>)outputType, unflattenJson((DynamicOps<?>)dynamicOps, pair.getSecond()), true).getValue());
    }
    
    private static <T> Dynamic<T> unflattenJson(final DynamicOps<T> ops, final String json) {
        try {
            final JsonElement jsonElement = LenientJsonParser.parse(json);
            if (!jsonElement.isJsonNull()) {
                return new Dynamic<T>(ops, JsonOps.INSTANCE.convertTo(ops, jsonElement));
            }
        }
        catch (final Exception var3) {
            UnflattenTextComponentFix.LOGGER.error("Failed to unflatten text component json: {}", json, var3);
        }
        return new Dynamic<T>(ops, ops.createString(json));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
