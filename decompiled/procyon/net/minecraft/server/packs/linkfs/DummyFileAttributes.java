// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.linkfs;

import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.BasicFileAttributes;

abstract class DummyFileAttributes implements BasicFileAttributes
{
    private static final FileTime EPOCH;
    
    @Override
    public FileTime lastModifiedTime() {
        return DummyFileAttributes.EPOCH;
    }
    
    @Override
    public FileTime lastAccessTime() {
        return DummyFileAttributes.EPOCH;
    }
    
    @Override
    public FileTime creationTime() {
        return DummyFileAttributes.EPOCH;
    }
    
    @Override
    public boolean isSymbolicLink() {
        return false;
    }
    
    @Override
    public boolean isOther() {
        return false;
    }
    
    @Override
    public long size() {
        return 0L;
    }
    
    @Override
    public Object fileKey() {
        return null;
    }
    
    static {
        EPOCH = FileTime.fromMillis(0L);
    }
}
