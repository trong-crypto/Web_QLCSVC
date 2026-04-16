package com.example.facilitymanager.model.DTO;

public class FloorDTO {
    private Integer id;
    private Integer floorNumber;
    private String name;
    public FloorDTO(Integer id, Integer floorNumber, String name) {
        this.id = id ;
        this.floorNumber = floorNumber ;
        this.name = name ;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getFloorNumber() {
        return floorNumber;
    }

    public void setFloorNumber(Integer floorNumber) {
        this.floorNumber = floorNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
