// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.types;

public enum ObjectType
{
    NONE((Class<?>)null), 
    BYTE((Class<?>)Byte.class), 
    SHORT((Class<?>)Short.class), 
    INT((Class<?>)Integer.class), 
    LONG((Class<?>)Long.class), 
    FLOAT((Class<?>)Float.class), 
    DOUBLE((Class<?>)Double.class), 
    NUMBER((Class<?>)Number.class), 
    BYTE_ARRAY((Class<?>)byte[].class), 
    SHORT_ARRAY((Class<?>)short[].class), 
    INT_ARRAY((Class<?>)int[].class), 
    LONG_ARRAY((Class<?>)long[].class), 
    LIST((Class<?>)ListType.class), 
    MAP((Class<?>)MapType.class), 
    STRING((Class<?>)String.class), 
    UNDEFINED((Class<?>)null), 
    MIXED((Class<?>)null);
    
    private final Class<?> clazz;
    private final boolean isNumber;
    
    private ObjectType(final Class<?> clazz) {
        this.clazz = clazz;
        this.isNumber = (clazz != null && Number.class.isAssignableFrom(clazz));
    }
    
    public boolean isNumber() {
        return this.isNumber;
    }
    
    public Class<?> getObjectClass() {
        return this.clazz;
    }
    
    public static ObjectType getType(final Object object) {
        if (object instanceof Number) {
            if (object instanceof Byte) {
                return ObjectType.BYTE;
            }
            if (object instanceof Short) {
                return ObjectType.SHORT;
            }
            if (object instanceof Integer) {
                return ObjectType.INT;
            }
            if (object instanceof Long) {
                return ObjectType.LONG;
            }
            if (object instanceof Float) {
                return ObjectType.FLOAT;
            }
            if (object instanceof Double) {
                return ObjectType.DOUBLE;
            }
        }
        else {
            if (object instanceof MapType) {
                return ObjectType.MAP;
            }
            if (object instanceof ListType) {
                return ObjectType.LIST;
            }
            if (object instanceof String) {
                return ObjectType.STRING;
            }
            if (object.getClass().isArray()) {
                if (object instanceof byte[]) {
                    return ObjectType.BYTE_ARRAY;
                }
                if (object instanceof short[]) {
                    return ObjectType.SHORT_ARRAY;
                }
                if (object instanceof int[]) {
                    return ObjectType.INT_ARRAY;
                }
                if (object instanceof long[]) {
                    return ObjectType.LONG_ARRAY;
                }
            }
        }
        return null;
    }
}
