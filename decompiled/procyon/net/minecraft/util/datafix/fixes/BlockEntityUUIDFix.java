// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

public class BlockEntityUUIDFix extends AbstractUUIDFix
{
    public BlockEntityUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.BLOCK_ENTITY);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("BlockEntityUUIDFix", this.getInputSchema().getType(super.typeReference), typed -> {
            typed = this.updateNamedChoice((Typed<?>)typed, "minecraft:conduit", this::updateConduit);
            return this.updateNamedChoice((Typed<?>)typed, "minecraft:skull", this::updateSkull);
        });
    }
    
    private Dynamic<?> updateSkull(final Dynamic<?> skullTag) {
        return skullTag.get("Owner").get().map(dynamic -> AbstractUUIDFix.replaceUUIDString(dynamic, "Id", "Id").orElse(dynamic)).map(dynamic -> skullTag.remove("Owner").set("SkullOwner", dynamic)).result().orElse(skullTag);
    }
    
    private Dynamic<?> updateConduit(final Dynamic<?> conduitTag) {
        return AbstractUUIDFix.replaceUUIDMLTag(conduitTag, "target_uuid", "Target").orElse(conduitTag);
    }
}
