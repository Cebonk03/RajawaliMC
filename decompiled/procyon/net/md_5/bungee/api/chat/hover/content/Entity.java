// 
// Decompiled by Procyon v0.6.0
// 

package net.md_5.bungee.api.chat.hover.content;

import lombok.Generated;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.BaseComponent;
import lombok.NonNull;

@Deprecated
public class Entity extends Content
{
    @Deprecated
    private String type;
    @Deprecated
    @NonNull
    private String id;
    @Deprecated
    private BaseComponent name;
    
    @Deprecated
    @Override
    public HoverEvent.Action requiredAction() {
        return HoverEvent.Action.SHOW_ENTITY;
    }
    
    @Deprecated
    @Generated
    public String getType() {
        return this.type;
    }
    
    @Deprecated
    @NonNull
    @Generated
    public String getId() {
        return this.id;
    }
    
    @Deprecated
    @Generated
    public BaseComponent getName() {
        return this.name;
    }
    
    @Deprecated
    @Generated
    public void setType(final String type) {
        this.type = type;
    }
    
    @Deprecated
    @Generated
    public void setId(@NonNull final String id) {
        if (id == null) {
            throw new NullPointerException("id is marked non-null but is null");
        }
        this.id = id;
    }
    
    @Deprecated
    @Generated
    public void setName(final BaseComponent name) {
        this.name = name;
    }
    
    @Deprecated
    @Generated
    public Entity(final String type, @NonNull final String id, final BaseComponent name) {
        if (id == null) {
            throw new NullPointerException("id is marked non-null but is null");
        }
        this.type = type;
        this.id = id;
        this.name = name;
    }
    
    @Deprecated
    @Generated
    @Override
    public String toString() {
        return "Entity(type=" + this.getType() + ", id=" + this.getId() + ", name=" + this.getName() + ")";
    }
    
    @Deprecated
    @Generated
    @Override
    public boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Entity)) {
            return false;
        }
        final Entity other = (Entity)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        Label_0075: {
            if (this$type == null) {
                if (other$type == null) {
                    break Label_0075;
                }
            }
            else if (this$type.equals(other$type)) {
                break Label_0075;
            }
            return false;
        }
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        Label_0112: {
            if (this$id == null) {
                if (other$id == null) {
                    break Label_0112;
                }
            }
            else if (this$id.equals(other$id)) {
                break Label_0112;
            }
            return false;
        }
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null) {
            if (other$name == null) {
                return true;
            }
        }
        else if (this$name.equals(other$name)) {
            return true;
        }
        return false;
    }
    
    @Deprecated
    @Generated
    @Override
    protected boolean canEqual(final Object other) {
        return other instanceof Entity;
    }
    
    @Deprecated
    @Generated
    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $type = this.getType();
        result = result * 59 + (($type == null) ? 43 : $type.hashCode());
        final Object $id = this.getId();
        result = result * 59 + (($id == null) ? 43 : $id.hashCode());
        final Object $name = this.getName();
        result = result * 59 + (($name == null) ? 43 : $name.hashCode());
        return result;
    }
}
