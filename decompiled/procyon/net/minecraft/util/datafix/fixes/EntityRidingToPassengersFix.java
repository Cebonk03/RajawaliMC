// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.DataFixUtils;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Typed;
import java.util.Optional;
import java.util.Objects;
import com.mojang.datafixers.util.Unit;
import java.util.List;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class EntityRidingToPassengersFix extends DataFix
{
    public EntityRidingToPassengersFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        final Schema inputSchema = this.getInputSchema();
        final Schema outputSchema = this.getOutputSchema();
        final Type<?> typeRaw = inputSchema.getTypeRaw(References.ENTITY_TREE);
        final Type<?> typeRaw2 = outputSchema.getTypeRaw(References.ENTITY_TREE);
        final Type<?> typeRaw3 = inputSchema.getTypeRaw(References.ENTITY);
        return this.cap(inputSchema, outputSchema, typeRaw, typeRaw2, typeRaw3);
    }
    
    private <OldEntityTree, NewEntityTree, Entity> TypeRewriteRule cap(final Schema inputSchema, final Schema outputSchema, final Type<OldEntityTree> oldEntityTreeType, final Type<NewEntityTree> newEntityTreeType, final Type<Entity> entityType) {
        final Type<Pair<String, Pair<Either<OldEntityTree, Unit>, Entity>>> type = DSL.named(References.ENTITY_TREE.typeName(), DSL.and(DSL.optional(DSL.field("Riding", oldEntityTreeType)), entityType));
        final Type<Pair<String, Pair<Either<List<NewEntityTree>, Unit>, Entity>>> type2 = DSL.named(References.ENTITY_TREE.typeName(), DSL.and((Type<Either<List<NewEntityTree>, Unit>>)DSL.optional(DSL.field("Passengers", DSL.list(newEntityTreeType))), entityType));
        final Type<?> type3 = inputSchema.getType(References.ENTITY_TREE);
        final Type<?> type4 = outputSchema.getType(References.ENTITY_TREE);
        if (!Objects.equals(type3, type)) {
            throw new IllegalStateException("Old entity type is not what was expected.");
        }
        if (!type4.equals(type2, true, true)) {
            throw new IllegalStateException("New entity type is not what was expected.");
        }
        final OpticFinder<Pair<String, Pair<Either<OldEntityTree, Unit>, Entity>>> opticFinder = DSL.typeFinder(type);
        final OpticFinder<Pair<String, Pair<Either<List<NewEntityTree>, Unit>, Entity>>> opticFinder2 = DSL.typeFinder(type2);
        final OpticFinder<NewEntityTree> opticFinder3 = DSL.typeFinder(newEntityTreeType);
        final Type<?> type5 = inputSchema.getType(References.PLAYER);
        final Type<?> type6 = outputSchema.getType(References.PLAYER);
        return TypeRewriteRule.seq(this.fixTypeEverywhere("EntityRidingToPassengerFix", type, type2, dynamicOps -> pair -> {
            Optional<Pair<String, Pair<Either<List<Object>, Unit>, Object>>> optional = Optional.empty();
            Pair<String, Pair<Either<Object, Unit>, Object>> pair2 = pair;
            while (true) {
                final Either<List<Object>, Unit> either = DataFixUtils.orElse(optional.map(pair2 -> {
                    final Typed<Object> typed = (Typed<Object>)newEntityTreeType.pointTyped(dynamicOps).orElseThrow(() -> new IllegalStateException("Could not create new entity tree"));
                    final Object object = typed.set(opticFinder1, (Object)pair2).getOptional(opticFinder2).orElseThrow(() -> new IllegalStateException("Should always have an entity tree here"));
                    return Either.left(ImmutableList.of(object));
                }), Either.right(DSL.unit()));
                optional = Optional.of(Pair.of(References.ENTITY_TREE.typeName(), Pair.of(either, pair2.getSecond().getSecond())));
                final Optional<Object> optional2 = ((Either)pair2.getSecond().getFirst()).left();
                if (optional2.isEmpty()) {
                    break;
                }
                else {
                    pair2 = new Typed(oldEntityTreeType, dynamicOps, optional2.get()).getOptional(opticFinder).orElseThrow(() -> new IllegalStateException("Should always have an entity here"));
                }
            }
            return (Pair<String, Pair<Either<List<Object>, Unit>, Object>>)optional.orElseThrow(() -> new IllegalStateException("Should always have an entity tree here"));
        }), this.writeAndRead("player RootVehicle injecter", type5, type6));
    }
}
