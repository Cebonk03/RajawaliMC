// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.permissions;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import it.unimi.dsi.fastutil.objects.ReferenceSet;

public class PermissionSetUnion implements PermissionSet
{
    private final ReferenceSet<PermissionSet> permissions;
    
    PermissionSetUnion(final PermissionSet first, final PermissionSet second) {
        (this.permissions = (ReferenceSet<PermissionSet>)new ReferenceArraySet()).add(first);
        this.permissions.add(second);
        this.ensureNoUnionsWithinUnions();
    }
    
    private PermissionSetUnion(final ReferenceSet<PermissionSet> oldPermissions, final PermissionSet other) {
        (this.permissions = (ReferenceSet<PermissionSet>)new ReferenceArraySet()).addAll((Collection<?>)oldPermissions);
        this.permissions.add(other);
        this.ensureNoUnionsWithinUnions();
    }
    
    private PermissionSetUnion(final ReferenceSet<PermissionSet> oldPermissions, final ReferenceSet<PermissionSet> other) {
        (this.permissions = (ReferenceSet<PermissionSet>)new ReferenceArraySet()).addAll((Collection<?>)oldPermissions);
        this.permissions.addAll((Collection<?>)other);
        this.ensureNoUnionsWithinUnions();
    }
    
    @Override
    public boolean hasPermission(final Permission permission) {
        for (final PermissionSet permissionSet : this.permissions) {
            if (permissionSet.hasPermission(permission)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public PermissionSet union(final PermissionSet permissions) {
        PermissionSetUnion permissionSetUnion2;
        if (permissions instanceof final PermissionSetUnion permissionSetUnion) {
            permissionSetUnion2 = new PermissionSetUnion(this.permissions, permissionSetUnion.permissions);
        }
        else {
            permissionSetUnion2 = new PermissionSetUnion(this.permissions, permissions);
        }
        return permissionSetUnion2;
    }
    
    @VisibleForTesting
    public ReferenceSet<PermissionSet> getPermissions() {
        return (ReferenceSet<PermissionSet>)new ReferenceArraySet((ReferenceSet)this.permissions);
    }
    
    private void ensureNoUnionsWithinUnions() {
        for (final PermissionSet permissionSet : this.permissions) {
            if (permissionSet instanceof PermissionSetUnion) {
                throw new IllegalArgumentException("Cannot have PermissionSetUnion within another PermissionSetUnion");
            }
        }
    }
}
