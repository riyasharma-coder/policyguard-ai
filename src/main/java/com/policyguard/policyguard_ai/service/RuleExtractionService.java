package com.policyguard.policyguard_ai.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.policyguard.policyguard_ai.model.ComplianceRule;
import com.policyguard.policyguard_ai.repository.ComplianceRuleRepository;
// import org.springframework.ai.chat.client.ChatClient; // Temporarily commented for Java upgrade
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RuleExtractionService {

    // private final ChatClient chatClient; // Temporarily commented for Java upgrade
    private final ComplianceRuleRepository repository;
    private final ObjectMapper objectMapper;

    // The ChatClient.Builder is automatically provided by the
    // spring-ai-starter-model-google-genai dependency.
    public RuleExtractionService(/* ChatClient.Builder builder, */ ComplianceRuleRepository repository) {
        // this.chatClient = builder.build(); // Temporarily commented for Java upgrade
        this.repository = repository;
        this.objectMapper = new ObjectMapper();
    }

    public String processAndSave(String pdfText) {
        // 1. Ask Gemini to extract data in a strict JSON format
        // The .call().content() handles the API communication
        // String response = chatClient.prompt() // Temporarily commented for Java upgrade
        //         .user("Extract compliance rules from the following text. " +
        //                 "Return ONLY a JSON array of objects with keys: 'ruleName', 'description', and 'severity'. " +
        //                 "Do not include any conversational text. Text: " + pdfText)
        //         .call()
        //         .content();

        String response = "[]"; // Temporary stub for Java upgrade

        // 2. Clean the response (strip Markdown code blocks)
        String cleanedJson = response.replaceAll("```json", "")
                .replaceAll("```", "")
                .trim();

        // 3. Convert JSON string to List of ComplianceRule and save to DB
        try {
            List<ComplianceRule> rules = objectMapper.readValue(cleanedJson, new TypeReference<List<ComplianceRule>>(){});
            repository.saveAll(rules);
            return "Successfully extracted and saved " + rules.size() + " rules.";
        } catch (Exception e) {
            // Check your IntelliJ console for this output if parsing fails!
            System.err.println("Failed to parse JSON. Raw response: " + response);
            return "Error parsing AI response: " + e.getMessage();
        }
    }
}
