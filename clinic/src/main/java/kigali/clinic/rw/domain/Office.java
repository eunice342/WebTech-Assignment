package kigali.clinic.rw.domain;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity 
@Table (name="office")
public class Office {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID id;


    @Column (name="name")
    private String name;

    @Column (name="office_number", unique = true)
    private int officeNumber;

    // Not needed for basic CRUD, and would loop back through doctor.office -> this office
    // -> this doctor -> ... Fetch the doctor directly from /api/doctor if you need it.
    @OneToOne (mappedBy = "office")
    @JsonIgnore
    private Doctor doctor;

    // 1. No-argument constructor -- REQUIRED by JPA/Hibernate and by Jackson for @RequestBody
    public Office() {
    }

    // 2. Constructor with the main fields (id is generated automatically, so it's not included)
    public Office(String name, int officeNumber) {
        this.name = name;
        this.officeNumber = officeNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getOfficeNumber() {
        return officeNumber;
    }

    public void setOfficeNumber(int officeNumber) {
        this.officeNumber = officeNumber;
    }

    public UUID getId() {
        return id;
    }

    // Needed so Jackson can populate a stub like {"id": "<uuid>"} sent inside a
    // Doctor's "office" field. The id itself is still database-generated on create --
    // this setter only exists so an existing office's id can be passed in and looked up.
    public void setId(UUID id) {
        this.id = id;
    }

    public Doctor getDoctor() {
        return doctor;
    }


}
