package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.OfficeService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping(value = "/api/offices")
public class OfficeController {

    @Autowired
    private OfficeService officeServ;

    // C3: GET /api/offices/busiest
    @GetMapping(value = "/busiest")
    public ResponseEntity<?> getBusiestOffice() {
        return officeServ.getBusiestOffice()
                .<ResponseEntity<?>>map(row -> new ResponseEntity<>(row, HttpStatus.OK))
                .orElse(new ResponseEntity<>("No appointments yet", HttpStatus.OK));
    }

    // A3: GET /api/offices/free
    @GetMapping(value = "/free")
    public ResponseEntity<List<Office>> getFreeOffices() {
        return new ResponseEntity<>(officeServ.getFreeOffices(), HttpStatus.OK);
    }

    // CREATE
    @PostMapping(value = "/save")
    public ResponseEntity<?> saveOffice(@RequestBody Office office) {
        String returnedMessage = officeServ.saveOffice(office);

        if (returnedMessage.equals("Office saved successfully")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.CONFLICT);
        }
    }

    // READ (all)
    @GetMapping(value = "/all")
    public ResponseEntity<List<Office>> getAllOffices() {
        return new ResponseEntity<>(officeServ.getAllOffices(), HttpStatus.OK);
    }

    // READ (one)
    @GetMapping(value = "/{id}")
    public ResponseEntity<?> getOfficeById(@PathVariable UUID id) {
        Office office = officeServ.getOfficeById(id);

        if (office == null) {
            return new ResponseEntity<>("Office not found", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(office, HttpStatus.OK);
    }

    // UPDATE
    @PutMapping(value = "/update/{id}")
    public ResponseEntity<?> updateOffice(@PathVariable UUID id, @RequestBody Office office) {
        String returnedMessage = officeServ.updateOffice(id, office);

        if (returnedMessage.equals("Office updated successfully")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
    }

    // DELETE BY ID
    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> deleteOffice(@PathVariable UUID id) {
        String returnedMessage = officeServ.deleteOffice(id);

        if (returnedMessage.equals("Office deleted successfully")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
    }

    // DELETE BY NUMBER
    @DeleteMapping(value = "/deleteByNumber/{officeNumber}")
    public ResponseEntity<?> deleteOfficeByNumber(@PathVariable int officeNumber) {
        String returnedMessage = officeServ.deleteOfficeByNumber(officeNumber);

        if (returnedMessage.equals("Office deleted successfully")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
    }

    // DELETE BY NAME
    @DeleteMapping(value = "/deleteByName/{name}")
    public ResponseEntity<?> deleteOfficeByName(@PathVariable String name) {
        String returnedMessage = officeServ.deleteOfficeByName(name);

        if (returnedMessage.equals("Office deleted successfully")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
    }
}
