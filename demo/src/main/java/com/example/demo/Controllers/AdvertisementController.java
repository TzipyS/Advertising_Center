package com.example.demo.Controllers;

import com.example.demo.Models.Advertisement;
import com.example.demo.Services.AdvertisementService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/ads")
@Validated
public class AdvertisementController {

    private final AdvertisementService advertisementService;//dependency injection

    public AdvertisementController(AdvertisementService advertisementService) {
        this.advertisementService = advertisementService;
    }

    @GetMapping("/check-zone/{zone}")
    public ResponseEntity<?> checkZone(
            @PathVariable @Positive(message = "Zone must be greater than zero") int zone//<0
    ) {
        Optional<Advertisement> advertisement = advertisementService.getOrUpdateActiveAd(zone);
        if (advertisement.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        Advertisement currentAdvertisement = advertisement.get();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("imageName", currentAdvertisement.getImageName());
        response.put("imageUrl", advertisementService.buildImageUrl(currentAdvertisement.getImageName()));
        response.put("currentEntries", currentAdvertisement.getCurrentEntries());
        response.put("remainingEntries", advertisementService.getRemainingEntries(currentAdvertisement));
        response.put("remainingDays", advertisementService.getRemainingDays(currentAdvertisement));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadAd(
            @RequestParam("file") MultipartFile file,
            @RequestParam("email") @Email(message = "Email must be valid") String email,
            @RequestParam("packageId") @Positive(message = "Package id must be greater than zero") int packageId,
            @RequestParam("zone") @Positive(message = "Zone must be greater than zero") int zone
    ) throws IOException {
        Advertisement newAd = advertisementService.saveNewAd(file, email, packageId, zone);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", newAd.getId());
        response.put("zoneNumber", newAd.getZoneNumber());
        response.put("imageName", newAd.getImageName());
        response.put("imageUrl", advertisementService.buildImageUrl(newAd.getImageName()));
        response.put("customerEmail", newAd.getCustomer().getEmail());
        response.put("packageId", newAd.getAdPackage().getId());
        response.put("creationDate", newAd.getCreationDate());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
