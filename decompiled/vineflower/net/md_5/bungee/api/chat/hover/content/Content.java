package net.md_5.bungee.api.chat.hover.content;

import lombok.Generated;
import net.md_5.bungee.api.chat.HoverEvent.Action;

@Deprecated
public abstract class Content {
   @Deprecated
   public abstract Action requiredAction();

   @Deprecated
   public void assertAction(Action input) throws UnsupportedOperationException {
      if (input != this.requiredAction()) {
         throw new UnsupportedOperationException("Action " + input + " not compatible! Expected " + this.requiredAction());
      }
   }

   @Deprecated
   @Generated
   @Override
   public String toString() {
      return "Content()";
   }

   @Deprecated
   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof Content)) {
         return false;
      }

      Content other = (Content)o;
      return other.canEqual(this);
   }

   @Deprecated
   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof Content;
   }

   @Deprecated
   @Generated
   @Override
   public int hashCode() {
      int result = 1;
      return 1;
   }
}
