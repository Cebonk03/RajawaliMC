// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.function.Predicate;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class RedstoneWireConnectionsFix extends DataFix
{
    public RedstoneWireConnectionsFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Schema inputSchema = this.getInputSchema();
        return this.fixTypeEverywhereTyped("RedstoneConnectionsFix", inputSchema.getType(References.BLOCK_STATE), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::updateRedstoneConnections));
    }
    
    private <T> Dynamic<T> updateRedstoneConnections(final Dynamic<T> dynamic) {
        final boolean isPresent = dynamic.get("Name").asString().result().filter("minecraft:redstone_wire"::equals).isPresent();
        return isPresent ? dynamic.update("Properties", dynamic1 -> {
            final String string = dynamic1.get("east").asString("none");
            final String string2 = dynamic1.get("west").asString("none");
            final String string3 = dynamic1.get("north").asString("none");
            final String string4 = dynamic1.get("south").asString("none");
            final boolean flag = isConnected(string) || isConnected(string2);
            final boolean flag2 = isConnected(string3) || isConnected(string4);
            final String string5 = (!isConnected(string) && !flag2) ? "side" : string;
            final String string6 = (!isConnected(string2) && !flag2) ? "side" : string2;
            final String string7 = (!isConnected(string3) && !flag) ? "side" : string3;
            final String string8 = (!isConnected(string4) && !flag) ? "side" : string4;
            return dynamic1.update("east", dynamic2 -> dynamic2.createString(string4)).update("west", dynamic2 -> dynamic2.createString(string5)).update("north", dynamic2 -> dynamic2.createString(string6)).update("south", dynamic2 -> dynamic2.createString(string7));
        }) : dynamic;
    }
    
    private static boolean isConnected(final String state) {
        return !"none".equals(state);
    }
}
