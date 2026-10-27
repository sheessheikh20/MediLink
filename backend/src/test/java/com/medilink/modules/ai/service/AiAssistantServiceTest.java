package com.medilink.modules.ai.service;

import com.medilink.modules.ai.dto.ChatResponse;
import com.medilink.repository.MedicineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AiAssistantServiceTest {

    @Mock
    private MedicineRepository medicineRepository;

    private AiAssistantService aiAssistantService;

    @BeforeEach
    void setUp() {
        aiAssistantService = new AiAssistantService(medicineRepository);
    }

    @Test
    void testProcessChatGeneralMode() {
        ChatResponse response = aiAssistantService.processChat("What are common flu symptoms?", "GENERAL");

        assertNotNull(response);
        assertNotNull(response.getReply());
        assertEquals("GENERAL", response.getMode());
    }

    @Test
    void testProcessChatMedicineModeEmptyMatches() {
        when(medicineRepository.searchCatalog(anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        ChatResponse response = aiAssistantService.processChat("Paracetamol", "MEDICINE");

        assertNotNull(response);
        assertEquals("MEDICINE", response.getMode());
        assertTrue(response.getReply().contains("couldn't find"));
    }
}
