// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class EntitySkeletonSplitFix extends SimpleEntityRenameFix
{
    public EntitySkeletonSplitFix(final Schema outputSchema, final boolean changesType) {
        super("EntitySkeletonSplitFix", outputSchema, changesType);
    }
    
    @Override
    protected Pair<String, Dynamic<?>> getNewNameAndTag(String name, final Dynamic<?> tag) {
        if (Objects.equals(name, "Skeleton")) {
            final int _int = tag.get("SkeletonType").asInt(0);
            if (_int == 1) {
                name = "WitherSkeleton";
            }
            else if (_int == 2) {
                name = "Stray";
            }
        }
        return Pair.of(name, tag);
    }
}
