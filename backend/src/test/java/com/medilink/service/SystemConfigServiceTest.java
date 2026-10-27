package com.medilink.service;

import com.medilink.model.SystemConfig;
import com.medilink.repository.SystemConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SystemConfigServiceTest {

    @Mock
    private SystemConfigRepository systemConfigRepository;

    @InjectMocks
    private SystemConfigService systemConfigService;

    private SystemConfig testConfig;

    @BeforeEach
    void setUp() {
        testConfig = new SystemConfig("GST_RATE_PERCENT", "18.0", "Standard GST Percentage");
        testConfig.setId(1L);
    }

    @Test
    void testGetValuePresent() {
        when(systemConfigRepository.findByConfigKey("GST_RATE_PERCENT")).thenReturn(Optional.of(testConfig));

        String value = systemConfigService.getValue("GST_RATE_PERCENT", "10.0");

        assertEquals("18.0", value);
    }

    @Test
    void testGetValueFallback() {
        when(systemConfigRepository.findByConfigKey("UNKNOWN_KEY")).thenReturn(Optional.empty());

        String value = systemConfigService.getValue("UNKNOWN_KEY", "10.0");

        assertEquals("10.0", value);
    }

    @Test
    void testUpdateConfig() {
        when(systemConfigRepository.findByConfigKey("GST_RATE_PERCENT")).thenReturn(Optional.of(testConfig));
        when(systemConfigRepository.save(any(SystemConfig.class))).thenAnswer(i -> i.getArgument(0));

        SystemConfig updated = systemConfigService.updateConfig("GST_RATE_PERCENT", "20.0");

        assertEquals("20.0", updated.getConfigValue());
        verify(systemConfigRepository, times(1)).save(testConfig);
    }
}
