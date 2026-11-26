package kigali.clinic.rw.domain;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity 
@Table (name = "doctor")
public class Doctor {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID id;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

  

    @Column (name="first_name")
    private String firstName;

    @Column (name="last_name")
    private String lastName;

    @Column (name="date_of_birth")
    private Date dateOfBirth;

    @OneToOne 
    @JoinColumn (name="office_id")
    private Office office;

    // Many-to-many owned by Specialization. Ignore the nested "doctors" list on each
    // specialization we return here, otherwise Jackson loops: doctor -> specializations ->
    // doctors -> specializations -> ... forever.
    @ManyToMany (mappedBy = "doctors")
    @JsonIgnoreProperties({"doctors"})
    private List<Specialization> specializations = new ArrayList<>();

    // Not needed for the basic CRUD responses, and would loop back through
    // Appointment.doctor -> doctor.appointments -> ... Fetch appointments through the
    // dedicated appointment queries/endpoints instead.
    @OneToMany (mappedBy = "doctor")
    @JsonIgnore
    private List<Appointment> appointments = new ArrayList<>();

    // 1. No-argument constructor (required by JPA/Hibernate and by Jackson for @RequestBody)
    public Doctor() {
    }

    // 2. Constructor with the main fields (id is generated automatically, so it's not included)
    public Doctor(String firstName, String lastName, Date dateOfBirth, Office office) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.office = office;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public List<Specialization> getSpecializations() {
        return specializations;
    }

    public void setSpecializations(List<Specialization> specializations) {
        this.specializations = specializations;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public void setAppointments(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    public Office getOffice() {
        return office;
    }

    public void setOffice(Office office) {
        this.office = office;
    }

}
