// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Arrays;
import java.util.UUID;
import java.util.Optional;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;

public abstract class AbstractUUIDFix extends DataFix
{
    protected DSL.TypeReference typeReference;
    
    public AbstractUUIDFix(final Schema outputSchema, final DSL.TypeReference typeReference) {
        super(outputSchema, false);
        this.typeReference = typeReference;
    }
    
    protected Typed<?> updateNamedChoice(final Typed<?> typed, final String choiceName, final Function<Dynamic<?>, Dynamic<?>> updater) {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(this.typeReference, choiceName);
        final Type<?> choiceType2 = this.getOutputSchema().getChoiceType(this.typeReference, choiceName);
        return (Typed<?>)typed.updateTyped((OpticFinder)DSL.namedChoice(choiceName, choiceType), (Type)choiceType2, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), updater));
    }
    
    protected static Optional<Dynamic<?>> replaceUUIDString(final Dynamic<?> dynamic, final String oldKey, final String newKey) {
        return createUUIDFromString(dynamic, oldKey).map(dynamic1 -> dynamic.remove(oldKey).set(newKey, dynamic1));
    }
    
    protected static Optional<Dynamic<?>> replaceUUIDMLTag(final Dynamic<?> dynamic, final String oldKey, final String newKey) {
        return dynamic.get(oldKey).result().flatMap((Function<? super Dynamic<?>, ? extends Optional<?>>)AbstractUUIDFix::createUUIDFromML).map(dynamic1 -> dynamic.remove(oldKey).set(newKey, dynamic1));
    }
    
    protected static Optional<Dynamic<?>> replaceUUIDLeastMost(final Dynamic<?> dynamic, final String oldKey, final String newKey) {
        final String string = oldKey + "Most";
        final String string2 = oldKey + "Least";
        return createUUIDFromLongs(dynamic, string, string2).map(dynamic1 -> dynamic.remove(string).remove(string1).set(newKey, dynamic1));
    }
    
    protected static Optional<Dynamic<?>> createUUIDFromString(final Dynamic<?> dynamic, final String uuidKey) {
        return dynamic.get(uuidKey).result().flatMap(dynamic1 -> {
            final String string = dynamic1.asString(null);
            if (string != null) {
                try {
                    final UUID uuid = UUID.fromString(string);
                    return createUUIDTag(dynamic, uuid.getMostSignificantBits(), uuid.getLeastSignificantBits());
                }
                catch (final IllegalArgumentException ex) {}
            }
            return Optional.empty();
        });
    }
    
    protected static Optional<Dynamic<?>> createUUIDFromML(final Dynamic<?> dynamic) {
        return createUUIDFromLongs(dynamic, "M", "L");
    }
    
    protected static Optional<Dynamic<?>> createUUIDFromLongs(final Dynamic<?> dynamic, final String mostKey, final String leastKey) {
        final long _long = dynamic.get(mostKey).asLong(0L);
        final long _long2 = dynamic.get(leastKey).asLong(0L);
        return (_long != 0L && _long2 != 0L) ? createUUIDTag(dynamic, _long, _long2) : Optional.empty();
    }
    
    protected static Optional<Dynamic<?>> createUUIDTag(final Dynamic<?> dynamic, final long most, final long least) {
        return Optional.of(dynamic.createIntList(Arrays.stream(new int[] { (int)(most >> 32), (int)most, (int)(least >> 32), (int)least })));
    }
}
