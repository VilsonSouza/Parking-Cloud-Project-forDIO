package com.eumemu.parkingcloudproject.controller.dto;

import javax.validation.constraints.NotBlank;

public class ParkingCreateDTO {
    @NotBlank
    private String license;
    @NotBlank
    private String state;
    @NotBlank
    private String model;
    @NotBlank
    private String color;

    public String getLicense() {
        return license;
    }

    public void setLicense(String license) {
        this.license = license;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
