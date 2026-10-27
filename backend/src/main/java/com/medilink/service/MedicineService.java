package com.medilink.service;

import com.medilink.dto.MedicineRequest;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.model.Medicine;
import com.medilink.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    @Transactional
    public Medicine createMedicine(MedicineRequest request) {
        Optional<Medicine> existing = medicineRepository.findByBarcode(request.getBarcode());
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Medicine with this barcode is already in catalog");
        }

        Medicine medicine = new Medicine(
                request.getName(),
                request.getGenericName(),
                request.getBrandName(),
                request.getComposition(),
                request.getDescription(),
                request.getManufacturer(),
                request.getIsPrescriptionRequired(),
                request.getBarcode(),
                request.getCategory()
        );

        return medicineRepository.save(medicine);
    }

    @Transactional
    public Medicine updateMedicine(Long id, MedicineRequest request) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found in catalog"));

        medicine.setName(request.getName());
        medicine.setGenericName(request.getGenericName());
        medicine.setBrandName(request.getBrandName());
        medicine.setComposition(request.getComposition());
        medicine.setDescription(request.getDescription());
        medicine.setManufacturer(request.getManufacturer());
        medicine.setIsPrescriptionRequired(request.getIsPrescriptionRequired());
        medicine.setBarcode(request.getBarcode());
        medicine.setCategory(request.getCategory());

        return medicineRepository.save(medicine);
    }

    public Medicine getMedicineById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found"));
    }

    public Page<Medicine> searchCatalog(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return medicineRepository.searchCatalog(query, pageable);
    }

    public Page<Medicine> getCatalogList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return medicineRepository.findAll(pageable);
    }
}
