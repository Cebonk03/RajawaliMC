/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.srgutils;

import net.neoforged.srgutils.INamedMappingFile;
import net.neoforged.srgutils.NamedMappingFile;

public interface IMappingBuilder {
    public static IMappingBuilder create(String ... names) {
        String[] stringArray;
        if (names == null || names.length == 0) {
            String[] stringArray2 = new String[2];
            stringArray2[0] = "left";
            stringArray = stringArray2;
            stringArray2[1] = "right";
        } else {
            stringArray = names;
        }
        return new NamedMappingFile(stringArray);
    }

    public IPackage addPackage(String ... var1);

    public IClass addClass(String ... var1);

    public INamedMappingFile build();

    public static interface IParameter {
        public IParameter meta(String var1, String var2);

        public IMethod build();
    }

    public static interface IMethod {
        public IParameter parameter(int var1, String ... var2);

        public IMethod meta(String var1, String var2);

        public IClass build();
    }

    public static interface IField {
        public IField descriptor(String var1);

        public IField meta(String var1, String var2);

        public IClass build();
    }

    public static interface IClass {
        public IField field(String ... var1);

        public IMethod method(String var1, String ... var2);

        public IClass meta(String var1, String var2);

        public IMappingBuilder build();
    }

    public static interface IPackage {
        public IPackage meta(String var1, String var2);

        public IMappingBuilder build();
    }
}

