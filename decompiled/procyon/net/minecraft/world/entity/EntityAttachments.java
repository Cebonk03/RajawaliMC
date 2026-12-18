// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.Collection;
import net.minecraft.util.Mth;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public class EntityAttachments
{
    private final List<Vec3>[] attachments;
    
    EntityAttachments(final Map<EntityAttachment, List<Vec3>> attachmentsMap) {
        final List<Vec3>[] array = new List[EntityAttachment.VALUES.length];
        for (final EntityAttachment attachment : EntityAttachment.VALUES) {
            array[attachment.ordinal()] = attachmentsMap.get(attachment);
        }
        this.attachments = array;
    }
    
    EntityAttachments(final List<Vec3>[] attachments) {
        this.attachments = attachments;
    }
    
    public static EntityAttachments createDefault(final float width, final float height) {
        return builder().build(width, height);
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public EntityAttachments scale(final float xScale, final float yScale, final float zScale) {
        final List<Vec3>[] scaled = new List[EntityAttachment.VALUES.length];
        for (int itr = 0, len = EntityAttachment.VALUES.length; itr < len; ++itr) {
            final List<Vec3> original = this.attachments[itr];
            final List<Vec3> list = new ArrayList<Vec3>(original.size());
            for (final Vec3 vec3 : original) {
                list.add(vec3.multiply(xScale, yScale, zScale));
            }
            scaled[itr] = list;
        }
        return new EntityAttachments(scaled);
    }
    
    public Vec3 getNullable(final EntityAttachment attachment, final int index, final float yRot) {
        final List<Vec3> list = this.attachments[attachment.ordinal()];
        return (index >= 0 && index < list.size()) ? transformPoint(list.get(index), yRot) : null;
    }
    
    public Vec3 get(final EntityAttachment attachment, final int index, final float yRot) {
        final Vec3 nullable = this.getNullable(attachment, index, yRot);
        if (nullable == null) {
            throw new IllegalStateException("Had no attachment point of type: " + String.valueOf(attachment) + " for index: " + index);
        }
        return nullable;
    }
    
    public Vec3 getAverage(final EntityAttachment attachment) {
        final List<Vec3> list = this.attachments[attachment.ordinal()];
        if (list != null && !list.isEmpty()) {
            Vec3 vec3 = Vec3.ZERO;
            for (final Vec3 vec4 : list) {
                vec3 = vec3.add(vec4);
            }
            return vec3.scale(1.0f / list.size());
        }
        throw new IllegalStateException("No attachment points of type: PASSENGER");
    }
    
    public Vec3 getClamped(final EntityAttachment attachment, final int index, final float yRot) {
        final List<Vec3> list = this.attachments[attachment.ordinal()];
        if (list.isEmpty()) {
            throw new IllegalStateException("Had no attachment points of type: " + String.valueOf(attachment));
        }
        final Vec3 vec3 = list.get(Mth.clamp(index, 0, list.size() - 1));
        return transformPoint(vec3, yRot);
    }
    
    private static Vec3 transformPoint(final Vec3 point, final float yRot) {
        return point.yRot(-yRot * 0.017453292f);
    }
    
    public static class Builder
    {
        private final List<Vec3>[] attachments;
        
        Builder() {
            this.attachments = new List[EntityAttachment.VALUES.length];
        }
        
        public Builder attach(final EntityAttachment attachment, final float x, final float y, final float z) {
            return this.attach(attachment, new Vec3(x, y, z));
        }
        
        public Builder attach(final EntityAttachment attachment, final Vec3 pos) {
            final int ordinal = attachment.ordinal();
            if (this.attachments[ordinal] == null) {
                this.attachments[ordinal] = new ArrayList<Vec3>(1);
            }
            this.attachments[ordinal].add(pos);
            return this;
        }
        
        public EntityAttachments build(final float width, final float height) {
            final List<Vec3>[] result = new List[EntityAttachment.values().length];
            for (final EntityAttachment attachment : EntityAttachment.VALUES) {
                final int ordinal = attachment.ordinal();
                final List<Vec3> list = this.attachments[ordinal];
                result[ordinal] = ((list == null) ? attachment.createFallbackPoints(width, height) : List.copyOf((Collection<? extends Vec3>)list));
            }
            return new EntityAttachments(result);
        }
    }
}
