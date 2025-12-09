package com.webapp.refermart.controller;

import com.webapp.refermart.controller.request.InvestigationStatusUpdateDTO;
import com.webapp.refermart.controller.response.InvestigationDTO;
import com.webapp.refermart.service.InvestigationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/investigation")
public class InvestigationController {

    private final InvestigationService investigationService;

    public InvestigationController(InvestigationService investigationService) {
        this.investigationService = investigationService;
    }

    @GetMapping
    public ResponseEntity<List<InvestigationDTO>> getAllInvestigations() {
        List<InvestigationDTO> investigations = investigationService.getAllInvestigationDTOs();
        return ResponseEntity.ok(investigations);
    }

    @PatchMapping("/{userId}/status")
    public ResponseEntity<Void> updateInvestigationStatus(
        @PathVariable String userId,
        @Valid @RequestBody InvestigationStatusUpdateDTO request) {

        investigationService.updateInvestigationStatus(userId, request.getStatus(), request.getIsVerified());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/audit")
    public ResponseEntity<Void> runInvestigationAudit(){
        investigationService.runWeeklyInvestigationAudit();
        return ResponseEntity.ok().build();
    }
}
