// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import net.minecraft.util.Util;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.Typed;
import com.google.common.base.Suppliers;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.util.function.Supplier;

public class EntityZombieSplitFix extends EntityRenameFix
{
    private final Supplier<Type<?>> zombieVillagerType;
    
    public EntityZombieSplitFix(final Schema outputSchema) {
        super("EntityZombieSplitFix", outputSchema, true);
        this.zombieVillagerType = Suppliers.memoize(() -> this.getOutputSchema().getChoiceType(References.ENTITY, "ZombieVillager"));
    }
    
    @Override
    protected Pair<String, Typed<?>> fix(final String entityName, final Typed<?> typed) {
        if (!entityName.equals("Zombie")) {
            return Pair.of(entityName, typed);
        }
        final Dynamic<?> dynamic = typed.getOptional((OpticFinder)DSL.remainderFinder()).orElseThrow();
        final int _int = dynamic.get("ZombieType").asInt(0);
        String string = null;
        Typed<?> typed2 = null;
        switch (_int) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 5: {
                string = "ZombieVillager";
                typed2 = this.changeSchemaToZombieVillager(typed, _int - 1);
                break;
            }
            case 6: {
                string = "Husk";
                typed2 = typed;
                break;
            }
            default: {
                string = "Zombie";
                typed2 = typed;
                break;
            }
        }
        return Pair.of(string, typed2.update((OpticFinder)DSL.remainderFinder(), dynamic1 -> dynamic1.remove("ZombieType")));
    }
    
    private Typed<?> changeSchemaToZombieVillager(final Typed<?> typed, final int profession) {
        return Util.writeAndReadTypedOrThrow(typed, (Type<?>)this.zombieVillagerType.get(), dynamic -> dynamic.set("Profession", dynamic.createInt(profession)));
    }
}
