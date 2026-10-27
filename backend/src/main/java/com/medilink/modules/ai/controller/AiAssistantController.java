package com.medilink.modules.ai.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.modules.ai.dto.ChatRequest;
import com.medilink.modules.ai.dto.ChatResponse;
import com.medilink.modules.ai.service.AiAssistantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AI Assistant", description = "Dual-mode AI Healthcare Assistant: Medicine catalog lookup and General health guidance")
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;

    public AiAssistantController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @PostMapping("/chat")
    @PreAuthorize("isAuthenticated()")
    @Operation(
        summary = "Send a message to the AI Assistant",
        description = "Use mode=MEDICINE for medicine catalog lookup (dosage, side effects, composition). " +
                      "Use mode=GENERAL for health guidance, symptom advice, and preventive care tips."
    )
    public ResponseEntity<ApiResponse<ChatResponse>> chat(@Valid @RequestBody ChatRequest request) {
        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(400, "Message cannot be empty", null));
        }
        String mode = (request.getMode() == null || request.getMode().trim().isEmpty())
                ? "GENERAL"
                : request.getMode().toUpperCase();

        ChatResponse response = aiAssistantService.processChat(request.getMessage().trim(), mode);
        return ResponseEntity.ok(new ApiResponse<>(200, "AI response generated", response));
    }
}
