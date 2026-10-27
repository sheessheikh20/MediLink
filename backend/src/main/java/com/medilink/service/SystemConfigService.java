package com.medilink.service;

import com.medilink.model.SystemConfig;
import com.medilink.repository.SystemConfigRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SystemConfigService {

    @Autowired
    private SystemConfigRepository systemConfigRepository;

    @PostConstruct
    public void initDefaultConfigs() {
        createIfNotExists("GST_RATE_PERCENT", "18.0", "Standard GST Percentage for Medicine Orders");
        createIfNotExists("DELIVERY_CHARGE_DEFAULT", "5.0", "Default Flat Delivery Charge ($)");
        createIfNotExists("RESERVATION_TIMEOUT_MINUTES", "30", "Inventory Hold Expiry Time in Minutes");
        createIfNotExists("OTP_EXPIRY_MINUTES", "10", "Email OTP Expiry Window");
        createIfNotExists("LOW_STOCK_THRESHOLD", "15", "Global Inventory Low Stock Alert Threshold");
        createIfNotExists("TRANSFER_EXPIRY_HOURS", "4", "Inter-Pharmacy Transfer Request Expiry Window");
    }

    private void createIfNotExists(String key, String defaultValue, String desc) {
        if (systemConfigRepository.findByConfigKey(key).isEmpty()) {
            systemConfigRepository.save(new SystemConfig(key, defaultValue, desc));
        }
    }

    @Transactional(readOnly = true)
    public List<SystemConfig> getAllConfigs() {
        return systemConfigRepository.findAll();
    }

    @Transactional(readOnly = true)
    public String getValue(String key, String fallback) {
        return systemConfigRepository.findByConfigKey(key)
                .map(SystemConfig::getConfigValue)
                .orElse(fallback);
    }

    @Transactional
    public SystemConfig updateConfig(String key, String newValue) {
        SystemConfig config = systemConfigRepository.findByConfigKey(key)
                .orElseGet(() -> new SystemConfig(key, newValue, "Dynamic Platform Config"));

        config.setConfigValue(newValue);
        config.setUpdatedAt(java.time.LocalDateTime.now());
        return systemConfigRepository.save(config);
    }
}
