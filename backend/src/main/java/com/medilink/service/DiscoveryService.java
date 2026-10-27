package com.medilink.service;

import com.medilink.dto.DiscoveryResponse;
import com.medilink.model.Inventory;
import com.medilink.model.Medicine;
import com.medilink.model.Pharmacy;
import com.medilink.repository.InventoryRepository;
import com.medilink.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DiscoveryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    public List<DiscoveryResponse> searchNearbyMedicines(
            Double lat, Double lng, Double radius, String query, String sortBy) {

        List<Inventory> stockList = inventoryRepository.searchNearbyInventory(lat, lng, radius, query);
        List<DiscoveryResponse> responses = new ArrayList<>();

        for (Inventory stock : stockList) {
            Pharmacy p = stock.getPharmacy();
            double distance = calculateDistance(lat, lng, p.getLatitude(), p.getLongitude());
            responses.add(new DiscoveryResponse(stock, distance));
        }

        // Sort dynamically
        if ("price".equalsIgnoreCase(sortBy)) {
            responses.sort(Comparator.comparing(DiscoveryResponse::getFinalPrice));
        } else {
            responses.sort(Comparator.comparing(DiscoveryResponse::getDistance));
        }

        return responses;
    }

    public List<DiscoveryResponse> findGenericAlternatives(
            Long medicineId, Double lat, Double lng, Double radius) {
        
        Medicine medicine = medicineRepository.findById(medicineId).orElse(null);
        if (medicine == null) {
            return new ArrayList<>();
        }

        // Fetch generic equivalent medicines
        List<Medicine> genericEquivalents = medicineRepository
                .findByGenericNameIgnoreCase(medicine.getGenericName());

        List<Long> medicineIds = genericEquivalents.stream()
                .map(Medicine::getId)
                .filter(id -> !id.equals(medicineId))
                .collect(Collectors.toList());

        List<DiscoveryResponse> responses = new ArrayList<>();
        if (medicineIds.isEmpty()) {
            return responses;
        }

        // Find stocks for alternative medicines in nearby stores
        for (Long altId : medicineIds) {
            List<Inventory> stocks = inventoryRepository.searchNearbyInventory(lat, lng, radius, "");
            for (Inventory stock : stocks) {
                if (stock.getMedicine().getId().equals(altId)) {
                    double distance = calculateDistance(lat, lng, stock.getPharmacy().getLatitude(), stock.getPharmacy().getLongitude());
                    responses.add(new DiscoveryResponse(stock, distance));
                }
            }
        }

        responses.sort(Comparator.comparing(DiscoveryResponse::getFinalPrice));
        return responses;
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        if (lat1 == lat2 && lon1 == lon2) {
            return 0.0;
        }
        double theta = lon1 - lon2;
        double dist = Math.sin(Math.toRadians(lat1)) * Math.sin(Math.toRadians(lat2)) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.cos(Math.toRadians(theta));
        dist = Math.acos(dist);
        dist = Math.toDegrees(dist);
        dist = dist * 60 * 1.1515 * 1.609344; // convert to kilometers
        return dist;
    }
}
