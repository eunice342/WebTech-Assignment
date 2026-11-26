package kigali.clinic.rw.domain;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table (name="appointment")
public class Appointment {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID id;

    @Column (name="appointment_date")
    private LocalDate appointmentDate;

    @Column (name="reason")
    private String reason;

    @Enumerated (EnumType.STRING)
    @Column (name="status")
    private AppointmentStatus status;

    @ManyToOne 
    @JoinColumn (name="patient_id")
    private Patient patient;

    @ManyToOne 
    @JoinColumn (name="doctor_id")
    private Doctor doctor;

    public UUID getId() {
        return id;
    }

    // 1. No-argument constructor -- REQUIRED by JPA/Hibernate and by Jackson for @RequestBody
    public Appointment() {
    }

    // 2. Constructor with the main fields (id is generated automatically, so it's not included)
    public Appointment(LocalDate appointmentDate, String reason, AppointmentStatus status, Patient patient, Doctor doctor) {
        this.appointmentDate = appointmentDate;
        this.reason = reason;
        this.status = status;
        this.patient = patient;
        this.doctor = doctor;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    


}
