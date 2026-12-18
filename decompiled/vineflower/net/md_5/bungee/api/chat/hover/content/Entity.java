package net.md_5.bungee.api.chat.hover.content;

import lombok.Generated;
import lombok.NonNull;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent.Action;

@Deprecated
public class Entity extends Content {
   @Deprecated
   private String type;
   @Deprecated
   @NonNull
   private String id;
   @Deprecated
   private BaseComponent name;

   @Deprecated
   @Override
   public Action requiredAction() {
      return Action.SHOW_ENTITY;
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

   @Deprecated
   @Generated
   @Override
   public String toString() {
      return "Entity(type=" + this.getType() + ", id=" + this.getId() + ", name=" + this.getName() + ")";
   }

   @Deprecated
   @Generated
   @Override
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

      Object this$type = this.getType();
      Object other$type = other.getType();
      if (this$type == null ? other$type == null : this$type.equals(other$type)) {
         Object this$id = this.getId();
         Object other$id = other.getId();
         if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$name = this.getName();
            Object other$name = other.getName();
            return this$name == null ? other$name == null : this$name.equals(other$name);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Deprecated
   @Generated
   @Override
   protected boolean canEqual(Object other) {
      return other instanceof Entity;
   }

   @Deprecated
   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = super.hashCode();
      Object $type = this.getType();
      result = result * 59 + ($type == null ? 43 : $type.hashCode());
      Object $id = this.getId();
      result = result * 59 + ($id == null ? 43 : $id.hashCode());
      Object $name = this.getName();
      return result * 59 + ($name == null ? 43 : $name.hashCode());
   }
}
