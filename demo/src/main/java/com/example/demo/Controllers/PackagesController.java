package com.example.demo.Controllers;

import com.example.demo.Models.Packages;
import com.example.demo.Services.PackagesService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/packages")
@Validated
public class PackagesController {

    private final PackagesService packagesService;

    public PackagesController(PackagesService packagesService) {
        this.packagesService = packagesService;
    }

    @GetMapping
    public ResponseEntity<List<Packages>> getAllPackages() {
        return ResponseEntity.ok(packagesService.getAllPackages());
    }
}
