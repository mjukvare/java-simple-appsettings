package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.Parameters;

/**
 * Test parameter class for integration tests.
 */
public class TestParameters implements Parameters {

    private String name;
    private int value;

    public TestParameters() {
    }

    public TestParameters(String name, int value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }
}
