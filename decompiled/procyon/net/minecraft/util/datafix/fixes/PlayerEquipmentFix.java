// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.HashMap;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import com.mojang.datafixers.DataFix;

public class PlayerEquipmentFix extends DataFix
{
    private static final Map<Integer, String> SLOT_TRANSLATIONS;
    
    public PlayerEquipmentFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> typeRaw = this.getInputSchema().getTypeRaw(References.PLAYER);
        final Type<?> typeRaw2 = this.getOutputSchema().getTypeRaw(References.PLAYER);
        return this.writeFixAndRead("Player Equipment Fix", typeRaw, typeRaw2, dynamic -> {
            final Map<Dynamic<?>, Dynamic<?>> map = new HashMap<Dynamic<?>, Dynamic<?>>();
            dynamic = dynamic.update("Inventory", dynamic1 -> dynamic1.createList(dynamic1.asStream().filter(dynamic2 -> {
                final int _int = dynamic2.get("Slot").asInt(-1);
                final String string = PlayerEquipmentFix.SLOT_TRANSLATIONS.get(_int);
                if (string != null) {
                    map.put(dynamic1.createString(string), dynamic2.remove("Slot"));
                }
                return string == null;
            })));
            return dynamic.set("equipment", dynamic.createMap(map));
        });
    }
    
    static {
        SLOT_TRANSLATIONS = Map.of(100, "feet", 101, "legs", 102, "chest", 103, "head", -106, "offhand");
    }
}
