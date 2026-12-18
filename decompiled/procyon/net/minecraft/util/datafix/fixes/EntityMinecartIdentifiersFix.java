// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import net.minecraft.util.Util;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class EntityMinecartIdentifiersFix extends EntityRenameFix
{
    public EntityMinecartIdentifiersFix(final Schema outputSchema) {
        super("EntityMinecartIdentifiersFix", outputSchema, true);
    }
    
    @Override
    protected Pair<String, Typed<?>> fix(final String entityName, final Typed<?> typed) {
        if (!entityName.equals("Minecart")) {
            return Pair.of(entityName, typed);
        }
        final int _int = ((Dynamic)typed.getOrCreate((OpticFinder)DSL.remainderFinder())).get("Type").asInt(0);
        final String string = switch (_int) {
            case 1 -> "MinecartChest";
            case 2 -> "MinecartFurnace";
            default -> "MinecartRideable";
        };
        final Type<?> type = this.getOutputSchema().findChoiceType(References.ENTITY).types().get(string);
        return Pair.of(string, Util.writeAndReadTypedOrThrow(typed, type, dynamic -> dynamic.remove("Type")));
    }
}
