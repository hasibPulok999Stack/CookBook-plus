package com.example.cookbook.business;

import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.StubPersistance;

public class Handler {

    private StubPersistance persistence;

    public Handler() {
        this.persistence = new StubPersistance();
    }

}
