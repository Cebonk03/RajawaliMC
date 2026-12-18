/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ResolvableProfile;

public interface FontDescription {
    public static final Codec<FontDescription> CODEC = Identifier.CODEC.flatComapMap(Resource::new, fontDescription -> {
        DataResult<Object> dataResult;
        if (fontDescription instanceof Resource) {
            Resource resource = (Resource)fontDescription;
            dataResult = DataResult.success(resource.id());
        } else {
            dataResult = DataResult.error(() -> "Unsupported font description type: " + String.valueOf(fontDescription));
        }
        return dataResult;
    });
    public static final Resource DEFAULT = new Resource(Identifier.withDefaultNamespace("default"));

    public record Resource(Identifier id) implements FontDescription
    {
        private static transient /* synthetic */ String ULQHJzleyB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record PlayerSprite(ResolvableProfile profile, boolean hat) implements FontDescription
    {
        private static transient /* synthetic */ String tTXlPzfvqP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record AtlasSprite(Identifier atlasId, Identifier spriteId) implements FontDescription
    {
        private static transient /* synthetic */ String qmBZEaacmp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

