/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.types.templates.Product;
import java.util.function.Supplier;

final class Product$ProductType$$Lambda
implements Supplier {
    private final Product.ProductType arg$1;
    private final String arg$2;
    private final int arg$3;
    private static transient /* synthetic */ String HzMGSUMoIi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Product$ProductType$$Lambda(Product.ProductType productType, String string, int n) {
        this.arg$1 = productType;
        this.arg$2 = string;
        this.arg$3 = n;
    }

    public Object get() {
        return this.arg$1.lambda$findChoiceType$3(this.arg$2, this.arg$3);
    }
}

