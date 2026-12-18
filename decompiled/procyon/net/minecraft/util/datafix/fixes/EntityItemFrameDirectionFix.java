// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class EntityItemFrameDirectionFix extends NamedEntityFix
{
    public EntityItemFrameDirectionFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "EntityItemFrameDirectionFix", References.ENTITY, "minecraft:item_frame");
    }
    
    public Dynamic<?> fixTag(final Dynamic<?> tag) {
        return tag.set("Facing", tag.createByte(direction2dTo3d(tag.get("Facing").asByte((byte)0))));
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
    
    private static byte direction2dTo3d(final byte direction2d) {
        switch (direction2d) {
            case 0: {
                return 3;
            }
            case 1: {
                return 4;
            }
            default: {
                return 2;
            }
            case 3: {
                return 5;
            }
        }
    }
}
