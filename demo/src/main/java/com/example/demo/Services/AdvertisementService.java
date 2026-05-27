package com.example.demo.Services;

import com.example.demo.Models.Advertisement;
import com.example.demo.Models.Customer;
import com.example.demo.Models.Packages;
import com.example.demo.Repositories.AdvertisementRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AdvertisementService {

    private final AdvertisementRepository adRepository;
    private final CustomerService customerService;
    private final PackagesService packagesService;
    private final Path uploadPath;
    private final List<String> allowedImageTypes;

    public AdvertisementService(
            AdvertisementRepository adRepository,
            CustomerService customerService,
            PackagesService packagesService,
            @Value("${app.upload-dir:./runtime/uploads}") String uploadDir,
            @Value("${app.allowed-image-types:image/jpeg,image/png,image/gif,image/webp}") List<String> allowedImageTypes
    ) {
        this.adRepository = adRepository;
        this.customerService = customerService;
        this.packagesService = packagesService;
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.allowedImageTypes = allowedImageTypes;
    }

    @Transactional
    public Optional<Advertisement> getOrUpdateActiveAd(int zoneNumber) {
        validateZone(zoneNumber);

        Optional<Advertisement> adOpt = adRepository.findFirstByZoneNumberAndIsActiveTrueOrderByCreationDateDesc(zoneNumber);
        if (adOpt.isEmpty()) {
            return Optional.empty();
        }

        Advertisement advertisement = adOpt.get();
        if (isExpired(advertisement, advertisement.getAdPackage())) {
            advertisement.setActive(false);
            adRepository.save(advertisement);
            return Optional.empty();
        }

        advertisement.setCurrentEntries(advertisement.getCurrentEntries() + 1);
        return Optional.of(adRepository.save(advertisement));
    }

    @Transactional
    public Advertisement saveNewAd(MultipartFile file, String email, int packageId, int zone) throws IOException {
        validateZone(zone);
        validatePackageId(packageId);
        validateFile(file);

        Customer customer = customerService.requireCustomerByEmail(email);
        Packages adPackage = packagesService.requirePackageById(packageId);

        Files.createDirectories(uploadPath);
        String fileName = buildSafeFileName(file);
        Path destination = uploadPath.resolve(fileName);

        try {
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            deactivateActiveAdsForZone(zone);

            Advertisement advertisement = new Advertisement(
                    null,
                    LocalDateTime.now(),
                    adPackage,
                    customer,
                    0,
                    zone,
                    true,
                    fileName
            );
            return adRepository.save(advertisement);
        } catch (IOException | RuntimeException exception) {
            Files.deleteIfExists(destination);
            throw exception;
        }
    }

    public int getRemainingEntries(Advertisement advertisement) {
        return Math.max(0, advertisement.getAdPackage().getMaxEntries() - advertisement.getCurrentEntries());
    }

    public long getRemainingDays(Advertisement advertisement) {
        long daysPassed = ChronoUnit.DAYS.between(advertisement.getCreationDate(), LocalDateTime.now());
        return Math.max(0, advertisement.getAdPackage().getMaxDays() - daysPassed);
    }

    public String buildImageUrl(String imageName) {
        return "/uploads/" + imageName;
    }

    private void deactivateActiveAdsForZone(int zone) {
        List<Advertisement> activeAdvertisements = adRepository.findAllByZoneNumberAndIsActiveTrue(zone);
        for (Advertisement activeAdvertisement : activeAdvertisements) {
            activeAdvertisement.setActive(false);
        }
        if (!activeAdvertisements.isEmpty()) {
            adRepository.saveAll(activeAdvertisements);
        }
    }

    private boolean isExpired(Advertisement advertisement, Packages adPackage) {
        long daysPassed = ChronoUnit.DAYS.between(advertisement.getCreationDate(), LocalDateTime.now());
        return daysPassed >= adPackage.getMaxDays()
                || advertisement.getCurrentEntries() >= adPackage.getMaxEntries();
    }

    private void validateZone(int zone) {
        if (zone < 1 || zone > 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Zone must be between 1 and 4");
        }
    }

    private void validatePackageId(int packageId) {
        if (packageId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Package id must be greater than zero");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A non-empty image file is required");
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedImageTypes.contains(contentType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only image uploads are allowed");
        }

        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (!StringUtils.hasText(extension)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file must include an extension");
        }
    }

    private String buildSafeFileName(MultipartFile file) {
        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String extension = StringUtils.getFilenameExtension(originalName);

        if (!StringUtils.hasText(extension)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file must include an extension");
        }

        return UUID.randomUUID() + "." + extension.toLowerCase();
    }
}
