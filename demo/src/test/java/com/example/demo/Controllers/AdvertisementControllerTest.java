package com.example.demo.Controllers;

import com.example.demo.Models.Advertisement;
import com.example.demo.Models.Customer;
import com.example.demo.Models.Packages;
import com.example.demo.Services.AdvertisementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdvertisementControllerTest {

    private MockMvc mockMvc;
    private AdvertisementService advertisementService;

    @BeforeEach
    void setUp() {
        advertisementService = Mockito.mock(AdvertisementService.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new AdvertisementController(advertisementService))
                .setValidator(validator)
                .build();
    }

    @Test
    void checkZoneReturnsNoContentWhenNoActiveAdvertisementExists() throws Exception {
        when(advertisementService.getOrUpdateActiveAd(5)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/ads/check-zone/5"))
                .andExpect(status().isNoContent());
    }

    @Test
    void uploadAdReturnsCreatedResponseWithImageMetadata() throws Exception {
        Customer customer = new Customer("customer@example.com", "secret");
        Packages adPackage = new Packages(3, 100, 14);
        Advertisement advertisement = new Advertisement(
                9L,
                LocalDateTime.of(2026, 5, 27, 10, 15),
                adPackage,
                customer,
                0,
                8,
                true,
                "banner.png"
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "banner.png",
                MediaType.IMAGE_PNG_VALUE,
                "png-content".getBytes()
        );

        when(advertisementService.saveNewAd(any(), eq("customer@example.com"), eq(3), eq(8))).thenReturn(advertisement);
        when(advertisementService.buildImageUrl("banner.png")).thenReturn("/uploads/banner.png");

        mockMvc.perform(multipart("/api/ads/upload")
                        .file(file)
                        .param("email", "customer@example.com")
                        .param("packageId", "3")
                        .param("zone", "8"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.imageName").value("banner.png"))
                .andExpect(jsonPath("$.imageUrl").value("/uploads/banner.png"))
                .andExpect(jsonPath("$.customerEmail").value("customer@example.com"))
                .andExpect(jsonPath("$.packageId").value(3))
                .andExpect(jsonPath("$.zoneNumber").value(8));
    }
}
