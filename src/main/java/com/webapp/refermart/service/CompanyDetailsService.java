package com.webapp.refermart.service;

import com.webapp.refermart.controller.response.CompanyDTO;
import com.webapp.refermart.dao.CompanyDetailsDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.model.ddb.CompanyDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.List;

@Service
public class CompanyDetailsService {

    private final CompanyDetailsDAO companyDetailsDAO;

    @Autowired
    public CompanyDetailsService(final CompanyDetailsDAO companyDetailsDAO) {
        this.companyDetailsDAO = companyDetailsDAO;
    }

    public List<CompanyDTO> getAllCompanies() {
        return companyDetailsDAO.getAllCompanies().stream()
            .map(this::toCompanyDTO)
            .toList();
    }

    private CompanyDTO toCompanyDTO(CompanyDetails company) {
        return CompanyDTO.builder()
            .companyId(company.getCompanyId())
            .name(company.getName())
            .logoUrl(company.getLogoUrl())
            .careerPageUrl(company.getCareerPageUrl())
            .description(company.getDescription())
            .benefits(company.getBenefits())
            .industryType(company.getIndustryType())
            .size(company.getSize())
            .build();
    }

    public Optional<CompanyDetails> getCompanyDetails(final String key) {
        return companyDetailsDAO.fetch(key);
    }

    public CompanyDetails getCompanyDetailsOrException(final String key) {
        return getCompanyDetails(key)
            .orElseThrow(() ->
                new InvalidInputException("No company details found for key - " + key, "Company not found"));
    }

}
