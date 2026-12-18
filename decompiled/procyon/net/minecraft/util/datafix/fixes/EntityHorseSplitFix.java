// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import net.minecraft.util.Util;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class EntityHorseSplitFix extends EntityRenameFix
{
    public EntityHorseSplitFix(final Schema outputSchema, final boolean changesType) {
        super("EntityHorseSplitFix", outputSchema, changesType);
    }
    
    @Override
    protected Pair<String, Typed<?>> fix(final String entityName, final Typed<?> typed) {
        if (Objects.equals("EntityHorse", entityName)) {
            final Dynamic<?> dynamic = (Dynamic<?>)typed.get((OpticFinder)DSL.remainderFinder());
            final int _int = dynamic.get("Type").asInt(0);
            final String string = switch (_int) {
                case 1 -> "Donkey";
                case 2 -> "Mule";
                case 3 -> "ZombieHorse";
                case 4 -> "SkeletonHorse";
                default -> "Horse";
            };
            final Type<?> type = this.getOutputSchema().findChoiceType(References.ENTITY).types().get(string);
            return Pair.of(string, Util.writeAndReadTypedOrThrow(typed, type, dynamic1 -> dynamic1.remove("Type")));
        }
        return Pair.of(entityName, typed);
    }
}
