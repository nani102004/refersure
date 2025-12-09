package com.webapp.refermart.controller;

import com.neovisionaries.i18n.CountryCode;
import com.webapp.refermart.controller.request.EmailOtpRequest;
import com.webapp.refermart.controller.request.PhoneOtpRequest;
import com.webapp.refermart.controller.request.VerifyPhoneOtpRequest;
import com.webapp.refermart.controller.request.VerifyWorkEmailRequest;
import com.webapp.refermart.controller.request.candidate.CreateCandidateRequest;
import com.webapp.refermart.controller.request.referrer.CreateReferrerProfileRequest;
import com.webapp.refermart.controller.response.OptionDTO;
import com.webapp.refermart.controller.response.ReferrerOnboardingMetadataDTO;
import com.webapp.refermart.model.Discipline;
import com.webapp.refermart.service.OtpService;
import com.webapp.refermart.service.ReferrerService;
import com.webapp.refermart.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static com.webapp.refermart.constant.SecurityConstants.REGISTER_ENDPOINT_PREFIX;

@RestController
@RequestMapping(REGISTER_ENDPOINT_PREFIX)
public class RegistrationController {

    private final ReferrerService referrerService;

    private final OtpService otpService;
    private final UserProfileService userProfileService;


    @Autowired
    public RegistrationController(ReferrerService referrerService, OtpService otpService, UserProfileService userProfileService) {
        this.referrerService = referrerService;
        this.otpService = otpService;
        this.userProfileService = userProfileService;
    }

    @PostMapping("/verify/work-email")
    public ResponseEntity<Void> verifyWorkEmail(
            @RequestBody @Valid final VerifyWorkEmailRequest verifyWorkEmailRequest) {
        referrerService.verifyWorkEmail(verifyWorkEmailRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verify/generate-otp")
    public ResponseEntity<Void> generateOtp(@RequestBody @Valid final EmailOtpRequest emailOtpRequest) {
        otpService.sendOTPEmail(emailOtpRequest) ;
        return ResponseEntity.ok().build();
    }

    @PostMapping("/candidate")
    public ResponseEntity<Void> registerCandidate(@RequestBody @Valid final CreateCandidateRequest request) {
        userProfileService.createCandidateProfile(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/referrer")
    public ResponseEntity<Void> registerReferrer(
            @RequestBody @Valid final CreateReferrerProfileRequest createReferrerProfileRequest) {
        referrerService.createReferrerProfile(createReferrerProfileRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verify/phone/generate-otp")
    public ResponseEntity<Void> generatePhoneOtp(@RequestBody @Valid PhoneOtpRequest request) {
        otpService.sendPhoneOTP(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verify/phone")
    public ResponseEntity<Void> verifyPhone(@RequestBody @Valid VerifyPhoneOtpRequest request) {
        otpService.verifyPhoneOTP(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/referrer/metadata")
    public ReferrerOnboardingMetadataDTO getMetadata() {
        List<OptionDTO> disciplines = Arrays.stream(Discipline.values())
            .map(d -> new OptionDTO(formatLabel(d.name()), d.name()))
            .toList();

        List<OptionDTO> countries = Arrays.stream(CountryCode.values())
            .map(code -> new OptionDTO(code.getName(), code.getAlpha2()))
            .sorted(Comparator.comparing(OptionDTO::label))
            .toList();

        return new ReferrerOnboardingMetadataDTO(disciplines, countries);
    }

    private String formatLabel(String enumName) {
        return enumName.charAt(0) + enumName.substring(1).toLowerCase().replace("_", " ");
    }

}
