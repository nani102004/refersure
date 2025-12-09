package com.webapp.refermart.controller;

import com.webapp.refermart.controller.response.CompanyDTO;
import com.webapp.refermart.service.CompanyDetailsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import static com.webapp.refermart.constant.SecurityConstants.COMPANIES_ENDPOINT_PREFIX;

import java.util.List;

@RestController
@RequestMapping(COMPANIES_ENDPOINT_PREFIX)
public class CompanyController {

    private final CompanyDetailsService companyDetailsService;

    public CompanyController(final CompanyDetailsService companyDetailsService) {
        this.companyDetailsService = companyDetailsService;
    }

    @GetMapping
    public ResponseEntity<List<CompanyDTO>> getCompanies() {
        List<CompanyDTO> companies = companyDetailsService.getAllCompanies();
        return ResponseEntity.ok(companies);
    }

}
