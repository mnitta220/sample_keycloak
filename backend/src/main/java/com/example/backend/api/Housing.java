package com.example.backend.api;

public class Housing {
    private final Long id;
    private final String name;
    private final String address;
    private final boolean isStaff;

    public Housing(Long id, String name, String address, boolean isStaff) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.isStaff = isStaff;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public boolean isStaff() {
        return isStaff;
    }
}
