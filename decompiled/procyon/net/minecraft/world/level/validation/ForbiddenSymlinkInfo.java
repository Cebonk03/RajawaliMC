// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.validation;

import java.nio.file.Path;

record ForbiddenSymlinkInfo(Path link, Path target) {}
