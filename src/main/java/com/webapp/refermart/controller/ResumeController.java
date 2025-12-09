package com.webapp.refermart.controller;

import com.webapp.refermart.model.ddb.Resume;
import com.webapp.refermart.service.ResumeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.webapp.refermart.constant.SecurityConstants.RESUMES_ENDPOINT_PREFIX;

@RestController
@RequestMapping(RESUMES_ENDPOINT_PREFIX)
public class ResumeController {
    private final ResumeService resumeService;

    public ResumeController(final ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/parse")
    public ResponseEntity<String> parseUserResume(@RequestBody String resumeId) {
        resumeService.parseResume(resumeId.trim());
        return ResponseEntity.ok(resumeId);
    }

    @PostMapping("/parse-with-feedback")
    public ResponseEntity<String> parseUserResumeWithFeedback(@RequestBody String resumeId) {
        resumeService.parseResumeWithFeedback(resumeId.trim());
        return ResponseEntity.ok(resumeId);
    }

    @PostMapping("/feedback")
    public ResponseEntity<String> userResumeFeedback(@RequestBody String resumeId) {
        resumeService.resumeFeedback(resumeId);
        return ResponseEntity.ok(resumeId);
    }

    @GetMapping("/{resumeId}")
    public ResponseEntity<Resume> getResume(@PathVariable String resumeId) {
        return ResponseEntity.ok(resumeService.getResumeOrException(resumeId));
    }
}
