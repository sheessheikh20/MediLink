package com.medilink.modules.ai.service;

import com.medilink.model.Medicine;
import com.medilink.modules.ai.dto.ChatResponse;
import com.medilink.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AiAssistantService {

    private final MedicineRepository medicineRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${medilink.ai.gemini-key:}")
    private String geminiApiKey;

    public AiAssistantService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    public ChatResponse processChat(String message, String mode) {
        if ("MEDICINE".equalsIgnoreCase(mode)) {
            return handleMedicineMode(message);
        } else {
            return handleGeneralMode(message);
        }
    }

    private ChatResponse handleMedicineMode(String message) {
        // Try to find matching medicine in local catalog
        String query = cleanQuery(message);
        Page<Medicine> matches = medicineRepository.searchCatalog(query, PageRequest.of(0, 3));

        if (matches.isEmpty()) {
            return new ChatResponse(
                    "I couldn't find any medicine matching '" + query + "' in the MediLink catalog. " +
                    "Please double-check the spelling or ask your pharmacist for details.",
                    "MEDICINE",
                    true
            );
        }

        Medicine med = matches.getContent().get(0);
        StringBuilder reply = new StringBuilder();
        reply.append("### ").append(med.getName()).append(" (").append(med.getGenericName()).append(")\n\n");
        reply.append("**Category:** ").append(med.getCategory() != null ? med.getCategory() : "General Medicine").append("\n");
        reply.append("**Manufacturer:** ").append(med.getManufacturer() != null ? med.getManufacturer() : "Unknown").append("\n");
        reply.append("**Prescription Required:** ").append(med.getIsPrescriptionRequired() ? "Yes ⚠️" : "No").append("\n\n");
        
        reply.append("#### Composition & Description:\n");
        reply.append(med.getComposition() != null ? med.getComposition() : "N/A").append("\n\n");
        reply.append(med.getDescription() != null ? med.getDescription() : "No detailed description available.").append("\n\n");

        reply.append("--- \n*Disclaimer: This information is from the MediLink catalog and does not substitute for professional medical advice.*");

        return new ChatResponse(reply.toString(), "MEDICINE", true);
    }

    private ChatResponse handleGeneralMode(String message) {
        if (geminiApiKey != null && !geminiApiKey.trim().isEmpty()) {
            try {
                String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + geminiApiKey;
                
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                // Prepare request body for Gemini API
                Map<String, Object> textPart = Map.of("text", "You are the MediLink AI Health Assistant. Provide professional, concise, clear clinical guidance, symptom advice, or health tips. Always end with a medical disclaimer. Message: " + message);
                Map<String, Object> parts = Map.of("parts", List.of(textPart));
                Map<String, Object> content = Map.of("contents", List.of(parts));

                HttpEntity<Map<String, Object>> request = new HttpEntity<>(content, headers);
                ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    List candidates = (List) response.getBody().get("candidates");
                    if (candidates != null && !candidates.isEmpty()) {
                        Map candidate = (Map) candidates.get(0);
                        Map contentMap = (Map) candidate.get("content");
                        if (contentMap != null) {
                            List partsList = (List) contentMap.get("parts");
                            if (partsList != null && !partsList.isEmpty()) {
                                Map part = (Map) partsList.get(0);
                                String text = (String) part.get("text");
                                return new ChatResponse(text, "GENERAL", false);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                // Fallback to rule-based response on API error
            }
        }

        // Rule-based diagnostic simulator fallback
        return new ChatResponse(getMockHealthResponse(message), "GENERAL", true);
    }

    private String cleanQuery(String message) {
        // Simple cleanup: extract words, remove questions like "what is", "about" etc.
        String clean = message.toLowerCase()
                .replaceAll("what is", "")
                .replaceAll("tell me about", "")
                .replaceAll("details on", "")
                .replaceAll("dosage of", "")
                .replaceAll("info for", "")
                .replaceAll("[?.!,]", "")
                .trim();
        return clean.isEmpty() ? message : clean;
    }

    private String getMockHealthResponse(String message) {
        String msg = message.toLowerCase();
        if (msg.contains("fever") || msg.contains("temperature")) {
            return "### Fever Guidance\n\n" +
                    "- Keep hydrated by drinking water, clear broths, or electrolyte solutions.\n" +
                    "- Get plenty of rest to help your body fight the infection.\n" +
                    "- Over-the-counter fever reducers (like Paracetamol or Ibuprofen) can help reduce fever. Always follow package dosage.\n\n" +
                    "⚠️ **Seek immediate medical attention if:**\n" +
                    "- Fever exceeds 103°F (39.4°C) or lasts more than 3 days.\n" +
                    "- Accompanied by severe headache, stiff neck, shortness of breath, or confusion.\n\n" +
                    "--- \n*Disclaimer: This is simulated guidance. Consult a qualified doctor for actual medical treatment.*";
        } else if (msg.contains("cough") || msg.contains("cold") || msg.contains("flu")) {
            return "### Cold & Flu Advice\n\n" +
                    "- Stay warm and rest.\n" +
                    "- Drink warm liquids (tea with honey, warm water) to soothe a sore throat.\n" +
                    "- Use a saline nasal spray or humidifier to relieve congestion.\n" +
                    "- Wash hands frequently to avoid spreading germs to others.\n\n" +
                    "--- \n*Disclaimer: This is simulated guidance. Consult a qualified doctor for actual medical treatment.*";
        } else if (msg.contains("headache") || msg.contains("migraine")) {
            return "### Headache Relief\n\n" +
                    "- Rest in a quiet, dark room.\n" +
                    "- Apply a cool compress to your forehead or temple.\n" +
                    "- Stay hydrated; dehydration is a common headache trigger.\n" +
                    "- Limit screen time and stress.\n\n" +
                    "--- \n*Disclaimer: This is simulated guidance. Consult a qualified doctor for actual medical treatment.*";
        } else {
            return "### MediLink Health Assistant\n\n" +
                    "Hello! I can provide guidance on common symptoms (like fever, cough, colds, headaches) and general wellness advice.\n\n" +
                    "- For medicine-specific inquiries, please toggle to **Medicine Assistant** mode.\n" +
                    "- For symptom check-ups, try typing your symptom (e.g., 'fever' or 'cough').\n\n" +
                    "--- \n*Disclaimer: The assistant provides general health tips and info. Please seek professional advice for any serious symptoms.*";
        }
    }
}
