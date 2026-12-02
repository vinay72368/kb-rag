package com.kbrag.domain;

public class DuplicateCollectionException extends RuntimeException {

    public DuplicateCollectionException(String name) {
        super("A collection named '" + name + "' already exists");
    }
}
