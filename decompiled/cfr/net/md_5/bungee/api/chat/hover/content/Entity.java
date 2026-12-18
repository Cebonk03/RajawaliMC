/*
 * Decompiled with CFR 0.152.
 */
package net.md_5.bungee.api.chat.hover.content;

import lombok.Generated;
import lombok.NonNull;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.hover.content.Content;

@Deprecated
public class Entity
extends Content {
    @Deprecated
    private String type;
    @Deprecated
    @NonNull
    private String id;
    @Deprecated
    private BaseComponent name;
    private static transient /* synthetic */ String XHmQBIlSBv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @Deprecated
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
    public void setType(String type) {
        this.type = type;
    }

    @Deprecated
    @Generated
    public void setId(@NonNull String id) {
        if (id == null) {
            throw new NullPointerException("id is marked non-null but is null");
        }
        this.id = id;
    }

    @Deprecated
    @Generated
    public void setName(BaseComponent name) {
        this.name = name;
    }

    @Deprecated
    @Generated
    public Entity(String type, @NonNull String id, BaseComponent name) {
        if (id == null) {
            throw new NullPointerException("id is marked non-null but is null");
        }
        this.type = type;
        this.id = id;
        this.name = name;
    }

    @Override
    @Deprecated
    @Generated
    public String toString() {
        return "Entity(type=" + this.getType() + ", id=" + this.getId() + ", name=" + this.getName() + ")";
    }

    @Override
    @Deprecated
    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Entity)) {
            return false;
        }
        Entity other = (Entity)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }
        String this$type = this.getType();
        String other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) {
            return false;
        }
        String this$id = this.getId();
        String other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) {
            return false;
        }
        BaseComponent this$name = this.getName();
        BaseComponent other$name = other.getName();
        return !(this$name == null ? other$name != null : !((Object)this$name).equals(other$name));
    }

    @Override
    @Deprecated
    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof Entity;
    }

    @Override
    @Deprecated
    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = super.hashCode();
        String $type = this.getType();
        result = result * 59 + ($type == null ? 43 : $type.hashCode());
        String $id = this.getId();
        result = result * 59 + ($id == null ? 43 : $id.hashCode());
        BaseComponent $name = this.getName();
        result = result * 59 + ($name == null ? 43 : ((Object)$name).hashCode());
        return result;
    }
}

