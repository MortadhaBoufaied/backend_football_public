package com.footballacademy.controllers_rest.academy;

import com.footballacademy.model.AcademyInfo;
import com.footballacademy.model.Division;
import com.footballacademy.repository.DivisionRepository;
import com.footballacademy.services.academy.AcademyInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academy")
@CrossOrigin(origins = "*")
public class AcademyInfoController {

    private final AcademyInfoService academyInfoService;

    @Autowired
    private DivisionRepository divisionRepository;

    public AcademyInfoController(AcademyInfoService academyInfoService) {
        this.academyInfoService = academyInfoService;
    }

    /** GET /api/academy */
    @GetMapping
    public ResponseEntity<?> getAcademyInfo() {
        var info = academyInfoService.getAcademyInfo();
        return ResponseEntity.ok(info);
    }

    /** PUT /api/academy */
    @PutMapping
    public ResponseEntity<?> updateAcademyInfo(@RequestBody AcademyInfo incoming) {
        var updated = academyInfoService.updateAcademyInfo(incoming);
        return ResponseEntity.ok(updated);
    }

    /** Attach division */
    @PostMapping("/divisions/{divisionId}")
    public ResponseEntity<?> addDivisionToAcademy(@PathVariable Long divisionId) {
        var updated = academyInfoService.addDivision(divisionId);
        return ResponseEntity.ok(updated);
    }

    /** Detach division */
    @DeleteMapping("/divisions/{divisionId}")
    public ResponseEntity<?> removeDivisionFromAcademy(@PathVariable Long divisionId) {
        var updated = academyInfoService.removeDivision(divisionId);
        return ResponseEntity.ok(updated);
    }

    /** Return resolved Division entities */
    @GetMapping("/divisions")
    public ResponseEntity<?> getAcademyDivisions() {
        var info = academyInfoService.getAcademyInfo();

        List<Division> divisions = new ArrayList<>();
        for (Long id : info.getDivisionsList()) {
            divisionRepository.findById(id).ifPresent(divisions::add);
        }

        return ResponseEntity.ok(divisions);
    }
}






