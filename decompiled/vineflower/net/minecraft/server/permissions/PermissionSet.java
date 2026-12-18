package net.minecraft.server.permissions;

public interface PermissionSet {
   PermissionSet NO_PERMISSIONS = permission -> false;
   PermissionSet ALL_PERMISSIONS = permission -> true;

   boolean hasPermission(Permission var1);

   default PermissionSet union(PermissionSet permissions) {
      return permissions instanceof PermissionSetUnion ? permissions.union(this) : new PermissionSetUnion(this, permissions);
   }
}
