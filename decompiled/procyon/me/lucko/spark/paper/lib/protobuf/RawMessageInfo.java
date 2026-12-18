// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.protobuf;

@CheckReturnValue
final class RawMessageInfo implements MessageInfo
{
    private static final int IS_PROTO2_BIT = 1;
    private static final int IS_EDITION_BIT = 4;
    private final MessageLite defaultInstance;
    private final String info;
    private final Object[] objects;
    private final int flags;
    
    RawMessageInfo(final MessageLite defaultInstance, final String info, final Object[] objects) {
        this.defaultInstance = defaultInstance;
        this.info = info;
        this.objects = objects;
        int position = 0;
        int value = info.charAt(position++);
        if (value < 55296) {
            this.flags = value;
        }
        else {
            int result = value & 0x1FFF;
            int shift = 13;
            while ((value = info.charAt(position++)) >= 55296) {
                result |= (value & 0x1FFF) << shift;
                shift += 13;
            }
            this.flags = (result | value << shift);
        }
    }
    
    String getStringInfo() {
        return this.info;
    }
    
    Object[] getObjects() {
        return this.objects;
    }
    
    @Override
    public MessageLite getDefaultInstance() {
        return this.defaultInstance;
    }
    
    @Override
    public ProtoSyntax getSyntax() {
        if ((this.flags & 0x1) != 0x0) {
            return ProtoSyntax.PROTO2;
        }
        if ((this.flags & 0x4) == 0x4) {
            return ProtoSyntax.EDITIONS;
        }
        return ProtoSyntax.PROTO3;
    }
    
    @Override
    public boolean isMessageSetWireFormat() {
        return (this.flags & 0x2) == 0x2;
    }
}
