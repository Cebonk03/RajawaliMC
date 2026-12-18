// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Map;
import java.util.function.Predicate;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import java.util.Optional;

public class InvalidLockComponentFix extends DataComponentRemainderFix
{
    private static final Optional<String> INVALID_LOCK_CUSTOM_NAME;
    
    public InvalidLockComponentFix(final Schema outputSchema) {
        super(outputSchema, "InvalidLockComponentPredicateFix", "minecraft:lock");
    }
    
    @Override
    protected <T> Dynamic<T> fixComponent(final Dynamic<T> component) {
        return (Dynamic<T>)fixLock((Dynamic<Object>)component);
    }
    
    public static <T> Dynamic<T> fixLock(final Dynamic<T> tag) {
        return isBrokenLock(tag) ? null : tag;
    }
    
    private static <T> boolean isBrokenLock(final Dynamic<T> tag) {
        return isMapWithOneField(tag, "components", dynamic -> isMapWithOneField(dynamic, "minecraft:custom_name", dynamic1 -> dynamic1.asString().result().equals(InvalidLockComponentFix.INVALID_LOCK_CUSTOM_NAME)));
    }
    
    private static <T> boolean isMapWithOneField(final Dynamic<T> tag, final String key, final Predicate<Dynamic<T>> predicate) {
        final Optional<Map<Dynamic<T>, Dynamic<T>>> optional = tag.getMapValues().result();
        return !optional.isEmpty() && optional.get().size() == 1 && tag.get(key).result().filter(predicate).isPresent();
    }
    
    static {
        INVALID_LOCK_CUSTOM_NAME = Optional.of("\"\"");
    }
}
