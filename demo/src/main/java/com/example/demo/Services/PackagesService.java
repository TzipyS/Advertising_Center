package com.example.demo.Services;

import com.example.demo.Models.Packages;
import com.example.demo.Repositories.PackagesRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PackagesService {

    private final PackagesRepository packagesRepository;

    public PackagesService(PackagesRepository packagesRepository) {
        this.packagesRepository = packagesRepository;
    }

    public List<Packages> getAllPackages() {
        return packagesRepository.findAll();
    }

    public Packages requirePackageById(int id) {
        return packagesRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Package not found for id: " + id
                ));
    }
}
