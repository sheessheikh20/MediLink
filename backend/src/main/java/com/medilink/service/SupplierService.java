package com.medilink.service;

import com.medilink.dto.SupplierProductRequest;
import com.medilink.dto.SupplierRequest;
import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.model.Medicine;
import com.medilink.model.Supplier;
import com.medilink.model.SupplierProduct;
import com.medilink.model.User;
import com.medilink.repository.MedicineRepository;
import com.medilink.repository.SupplierProductRepository;
import com.medilink.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private SupplierProductRepository supplierProductRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Transactional
    public Supplier getOrCreateSupplierProfile(User owner) {
        return supplierRepository.findByOwnerId(owner.getId())
                .orElseGet(() -> {
                    Supplier s = new Supplier(owner.getName() + " Wholesalers", owner.getEmail(), "", "", owner);
                    return supplierRepository.save(s);
                });
    }

    @Transactional
    public Supplier updateSupplierProfile(SupplierRequest req, User owner) {
        Supplier s = getOrCreateSupplierProfile(owner);
        s.setName(req.getName());
        s.setContactEmail(req.getContactEmail());
        s.setContactPhone(req.getContactPhone());
        s.setAddress(req.getAddress());
        return supplierRepository.save(s);
    }

    public List<SupplierProduct> listSupplierProducts(Long supplierId) {
        return supplierProductRepository.findBySupplierId(supplierId);
    }

    @Transactional
    public SupplierProduct addOrUpdateProduct(SupplierProductRequest req, User owner) {
        Supplier supplier = getOrCreateSupplierProfile(owner);
        Medicine medicine = medicineRepository.findById(req.getMedicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found"));

        SupplierProduct sp = supplierProductRepository.findBySupplierIdAndMedicineId(
                supplier.getId(), req.getMedicineId())
                .orElse(new SupplierProduct(supplier, medicine, req.getPrice(), req.getAvailableStock(), req.getDeliveryDays()));

        sp.setPrice(req.getPrice());
        sp.setAvailableStock(req.getAvailableStock());
        sp.setDeliveryDays(req.getDeliveryDays());

        return supplierProductRepository.save(sp);
    }
}
