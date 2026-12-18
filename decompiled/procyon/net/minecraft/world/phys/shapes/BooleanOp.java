// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

public interface BooleanOp
{
    public static final BooleanOp FALSE = (left, right) -> false;
    public static final BooleanOp NOT_OR = (left, right) -> !left && !right;
    public static final BooleanOp ONLY_SECOND = (left, right) -> right && !left;
    public static final BooleanOp NOT_FIRST = (left, right) -> !left;
    public static final BooleanOp ONLY_FIRST = (left, right) -> left && !right;
    public static final BooleanOp NOT_SECOND = (left, right) -> !right;
    public static final BooleanOp NOT_SAME = (left, right) -> left != right;
    public static final BooleanOp NOT_AND = (left, right) -> !left || !right;
    public static final BooleanOp AND = (left, right) -> left && right;
    public static final BooleanOp SAME = (left, right) -> left == right;
    public static final BooleanOp SECOND = (left, right) -> right;
    public static final BooleanOp CAUSES = (left, right) -> !left || right;
    public static final BooleanOp FIRST = (left, right) -> left;
    public static final BooleanOp CAUSED_BY = (left, right) -> left || !right;
    public static final BooleanOp OR = (left, right) -> left || right;
    public static final BooleanOp TRUE = (left, right) -> true;
    
    boolean apply(final boolean p0, final boolean p1);
}
