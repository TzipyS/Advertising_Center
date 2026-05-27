package com.example.demo.Services;

import com.example.demo.Models.Advertisement;
import com.example.demo.Models.Customer;
import com.example.demo.Models.Packages;
import com.example.demo.Repositories.AdvertisementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdvertisementServiceTest {

    @Mock
    private AdvertisementRepository advertisementRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private PackagesService packagesService;

    @TempDir
    Path tempDir;

    private AdvertisementService advertisementService;

    private AdvertisementService createService() {
        return new AdvertisementService(
                advertisementRepository,
                customerService,
                packagesService,
                tempDir.resolve("uploads").toString(),
                List.of("image/png", "image/jpeg")
        );
    }

    @Test
    void getOrUpdateActiveAdMarksExpiredAdvertisementsInactive() {
        advertisementService = createService();
        Packages adPackage = new Packages(1, 10, 2);
        Advertisement advertisement = new Advertisement(
                5L,
                LocalDateTime.now().minusDays(3),
                adPackage,
                new Customer("customer@example.com", "secret"),
                1,
                4,
                true,
                "banner.png"
        );

        when(advertisementRepository.findFirstByZoneNumberAndIsActiveTrueOrderByCreationDateDesc(4))
                .thenReturn(Optional.of(advertisement));

        Optional<Advertisement> result = advertisementService.getOrUpdateActiveAd(4);

        assertTrue(result.isEmpty());
        assertFalse(advertisement.isActive());
        verify(advertisementRepository).save(advertisement);
    }

    @Test
    void saveNewAdDeactivatesExistingAdvertisementsAndStoresUploadedFile() throws IOException {
        advertisementService = createService();

        Customer customer = new Customer("customer@example.com", "secret");
        Packages adPackage = new Packages(2, 100, 30);
        Advertisement existingAdvertisement = new Advertisement(
                1L,
                LocalDateTime.now().minusDays(1),
                adPackage,
                customer,
                3,
                4,
                true,
                "old.png"
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "summer-banner.png",
                "image/png",
                "demo-image".getBytes()
        );

        when(customerService.requireCustomerByEmail("customer@example.com")).thenReturn(customer);
        when(packagesService.requirePackageById(2)).thenReturn(adPackage);
        when(advertisementRepository.findAllByZoneNumberAndIsActiveTrue(4)).thenReturn(List.of(existingAdvertisement));
        when(advertisementRepository.save(any(Advertisement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Advertisement savedAdvertisement = advertisementService.saveNewAd(file, "customer@example.com", 2, 4);

        assertFalse(existingAdvertisement.isActive());
        assertEquals(4, savedAdvertisement.getZoneNumber());
        assertTrue(savedAdvertisement.getImageName().endsWith(".png"));
        assertTrue(Files.exists(tempDir.resolve("uploads").resolve(savedAdvertisement.getImageName())));
        verify(advertisementRepository).saveAll(List.of(existingAdvertisement));
        verify(advertisementRepository).save(any(Advertisement.class));
    }

    @Test
    void saveNewAdRejectsFilesWithoutAllowedImageType() {
        advertisementService = createService();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "script.txt",
                "text/plain",
                "not-an-image".getBytes()
        );

        assertThrows(ResponseStatusException.class,
                () -> advertisementService.saveNewAd(file, "customer@example.com", 1, 1));

        verify(customerService, never()).requireCustomerByEmail(any());
        verify(advertisementRepository, never()).save(any());
    }
}
