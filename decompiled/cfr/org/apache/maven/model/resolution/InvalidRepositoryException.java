/*
 * Decompiled with CFR 0.152.
 */
package org.apache.maven.model.resolution;

import org.apache.maven.model.Repository;

public class InvalidRepositoryException
extends Exception {
    private Repository repository;
    private static transient /* synthetic */ String VUfDgWdsul = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public InvalidRepositoryException(String message, Repository repository, Throwable cause) {
        super(message, cause);
        this.repository = repository;
    }

    public InvalidRepositoryException(String message, Repository repository) {
        super(message);
        this.repository = repository;
    }

    public Repository getRepository() {
        return this.repository;
    }
}

