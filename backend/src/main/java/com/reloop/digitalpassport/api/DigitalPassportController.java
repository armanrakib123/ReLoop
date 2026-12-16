package com.reloop.digitalpassport.api;

import com.reloop.digitalpassport.application.DigitalPassportService;
import com.reloop.digitalpassport.domain.MaterialPassport;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/passports")
public class DigitalPassportController {

    private final DigitalPassportService passportService;

    public DigitalPassportController(DigitalPassportService passportService) {
        this.passportService = passportService;
    }

    public record RevokeDto(String reason) {}

    @GetMapping
    public List<MaterialPassport> list() {
        return passportService.listAll();
    }

    @PostMapping("/issue")
    public MaterialPassport issue(@RequestBody DigitalPassportService.IssuePassportDto dto) {
        return passportService.issuePassport(dto);
    }

    @GetMapping("/verify/{passportCode}")
    public DigitalPassportService.PassportVerificationView verify(@PathVariable String passportCode) {
        return passportService.verifyPublic(passportCode);
    }

    @PostMapping("/{passportCode}/revoke")
    public MaterialPassport revoke(@PathVariable String passportCode, @RequestBody RevokeDto dto) {
        return passportService.revokePassport(passportCode, dto.reason());
    }
}
