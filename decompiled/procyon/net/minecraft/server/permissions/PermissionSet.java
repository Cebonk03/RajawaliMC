// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.permissions;

public interface PermissionSet
{
    public static final PermissionSet NO_PERMISSIONS = permission -> false;
    public static final PermissionSet ALL_PERMISSIONS = permission -> true;
    
    boolean hasPermission(final Permission p0);
    
    default PermissionSet union(final PermissionSet permissions) {
        return (permissions instanceof PermissionSetUnion) ? permissions.union(this) : new PermissionSetUnion(this, permissions);
    }
}
