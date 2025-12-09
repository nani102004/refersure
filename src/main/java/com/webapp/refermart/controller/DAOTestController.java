package com.webapp.refermart.controller;

import com.webapp.refermart.dao.CompanyDetailsDAO;
import com.webapp.refermart.model.ddb.CompanyDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/public/dao-test")
public class DAOTestController {

    private final CompanyDetailsDAO companyDetailsDAO;

    @Autowired
    public DAOTestController(final CompanyDetailsDAO companyDetailsDAO) {
        this.companyDetailsDAO = companyDetailsDAO;
    }

    @PostMapping("/create")
    public void saveItem(@RequestBody final CompanyDetails companyDetails) {
        companyDetailsDAO.create(companyDetails);
    }

    @GetMapping("/fetch/{id}")
    public ResponseEntity<CompanyDetails> getItemById(@PathVariable final String id) {
        final CompanyDetails companyDetails = companyDetailsDAO.fetch(id).orElseThrow();
        return ResponseEntity.ok(companyDetails);
    }

    @PutMapping("/update")
    public void updateItemById(@RequestBody final CompanyDetails companyDetails) {
        companyDetailsDAO.update(companyDetails);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteItem(@PathVariable final String id) {
        companyDetailsDAO.delete(id);
    }

    @GetMapping("/index/{indexName}/{id}")
    public Optional<CompanyDetails> getItemFromIndex(@PathVariable final String indexName,
                                                     @PathVariable final String id) {
        return companyDetailsDAO.getFromIndex(id, indexName);
    }

    @GetMapping("/index/{indexName}/all/{id}")
    public List<CompanyDetails> getItemsFromIndex(@PathVariable final String indexName,
                                                  @PathVariable final String id) {
        return companyDetailsDAO.getAllFromIndex(id, indexName);
    }
}