// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.permissions;

public interface LevelBasedPermissionSet extends PermissionSet
{
    @Deprecated
    public static final LevelBasedPermissionSet ALL = create(PermissionLevel.ALL);
    public static final LevelBasedPermissionSet MODERATOR = create(PermissionLevel.MODERATORS);
    public static final LevelBasedPermissionSet GAMEMASTER = create(PermissionLevel.GAMEMASTERS);
    public static final LevelBasedPermissionSet ADMIN = create(PermissionLevel.ADMINS);
    public static final LevelBasedPermissionSet OWNER = create(PermissionLevel.OWNERS);
    
    PermissionLevel level();
    
    default boolean hasPermission(final Permission permission) {
        boolean equalOrHigherThan;
        if (permission instanceof final Permission.HasCommandLevel hasCommandLevel) {
            equalOrHigherThan = this.level().isEqualOrHigherThan(hasCommandLevel.level());
        }
        else {
            equalOrHigherThan = (permission.equals(Permissions.COMMANDS_ENTITY_SELECTORS) && this.level().isEqualOrHigherThan(PermissionLevel.GAMEMASTERS));
        }
        return equalOrHigherThan;
    }
    
    default PermissionSet union(final PermissionSet permissions) {
        if (permissions instanceof final LevelBasedPermissionSet levelBasedPermissionSet) {
            return this.level().isEqualOrHigherThan(levelBasedPermissionSet.level()) ? levelBasedPermissionSet : this;
        }
        return super.union(permissions);
    }
    
    default LevelBasedPermissionSet forLevel(final PermissionLevel level) {
        return switch (level) {
            default -> throw new MatchException(null, null);
            case ALL -> LevelBasedPermissionSet.ALL;
            case MODERATORS -> LevelBasedPermissionSet.MODERATOR;
            case GAMEMASTERS -> LevelBasedPermissionSet.GAMEMASTER;
            case ADMINS -> LevelBasedPermissionSet.ADMIN;
            case OWNERS -> LevelBasedPermissionSet.OWNER;
        };
    }
    
    default LevelBasedPermissionSet create(final PermissionLevel level) {
        return new LevelBasedPermissionSet() {
            @Override
            public PermissionLevel level() {
                return level;
            }
            
            @Override
            public String toString() {
                return "permission level: " + level.name();
            }
        };
    }
}
