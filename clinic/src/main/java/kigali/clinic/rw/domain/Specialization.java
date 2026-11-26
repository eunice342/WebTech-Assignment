package kigali.clinic.rw.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity 
@Table (name = "specialization")
public class Specialization {

    @Id 
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID id;

    public UUID getId() {
        return id;
    }

    @Column (name="name")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Owning side of the many-to-many: this is the entity whose @JoinTable creates the
    // doctor_specialization join table.
    @ManyToMany 
    @JoinTable (
        name = "doctor_specialization",
        joinColumns = @JoinColumn (name="doctor_id"),
        inverseJoinColumns = @JoinColumn (name="specialization_id")
    )
    // Ignore the nested "specializations" list on each doctor we return here, otherwise
    // Jackson loops: specialization -> doctors -> specializations -> doctors -> ... forever.
    @JsonIgnoreProperties({"specializations"})
    private List<Doctor> doctors = new ArrayList<>();

    // 1. No-arg constructor -- REQUIRED by JPA/Hibernate
    public Specialization() {
    }

    // 2. Convenience constructor for creating a new Specialization in your own code
    public Specialization(String name) {
        this.name = name;
    }

    public List<Doctor> getDoctors() {
        return doctors;
    }

    public void setDoctors(List<Doctor> doctors) {
        this.doctors = doctors;
    }

}
