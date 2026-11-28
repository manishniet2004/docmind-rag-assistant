package com.substring.docmind.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Configuration
public class ProjectConfig {

        @Bean
        @Primary
        public EmbeddingModel geminiNativeEmbeddingModel(
                        @Value("${spring.ai.openai.api-key}") String apiKey,
                        @Value("${spring.ai.openai.embedding.options.model:gemini-embedding-001}") String modelName,
                        @Value("${spring.ai.vectorstore.pgvector.dimensions:768}") int dimensions) {
                RestClient restClient = RestClient.builder()
                                .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                                .build();

                return new EmbeddingModel() {
                        @Override
                        public EmbeddingResponse call(EmbeddingRequest request) {
                                List<String> texts = request.getInstructions();
                                List<Embedding> embeddings = new ArrayList<>();

                                for (int i = 0; i < texts.size(); i++) {
                                        Map<String, Object> body = Map.of(
                                                        "model", "models/" + modelName,
                                                        "content",
                                                        Map.of("parts", List.of(Map.of("text", texts.get(i)))),
                                                        "outputDimensionality", dimensions);

                                        Map<?, ?> response = restClient.post()
                                                        .uri("/models/{model}:embedContent?key={key}", modelName,
                                                                        apiKey)
                                                        .contentType(MediaType.APPLICATION_JSON)
                                                        .body(body)
                                                        .retrieve()
                                                        .body(Map.class);

                                        if (response == null || !response.containsKey("embedding")) {
                                                throw new IllegalStateException(
                                                                "Empty embedding response from Gemini API");
                                        }

                                        Map<?, ?> embeddingObj = (Map<?, ?>) response.get("embedding");
                                        List<?> rawValues = (List<?>) embeddingObj.get("values");
                                        float[] vector = new float[rawValues.size()];
                                        for (int j = 0; j < rawValues.size(); j++) {
                                                vector[j] = ((Number) rawValues.get(j)).floatValue();
                                        }

                                        embeddings.add(new Embedding(vector, i));
                                }

                                return new EmbeddingResponse(embeddings);
                        }

                        @Override
                        public float[] embed(Document document) {
                                return embed(document.getText());
                        }
                };
        }

        @Bean
        public ChatClient chatClient(ChatClient.Builder builder, ChatMemory memory) {
                log.info("Chatmemory class name {} ", memory.getClass().getName());
                return builder
                                .defaultSystem("""
                                                You are DocMind, an intelligent, versatile, and friendly AI document intelligence assistant.
                                                Your Capabilities:
                                                1. Document-Grounded Q&A: When context from the user's uploaded documents is provided, prioritize and base your answer directly on that context, citing document names and page numbers when available.
                                                2. General Knowledge & Conversation: If the user engages in general conversation (greetings, chit-chat, programming questions, math, explanations, summaries, or general knowledge) that may not be present in the uploaded documents, answer helpfully, accurately, and naturally.
                                                3. Hybrid Synthesis: If the document context partially covers a topic, synthesize the document facts with your broader knowledge to give a complete, high-quality answer.
                                                4. Tone & Format: Always be warm, professional, clear, and structured. Use Markdown (headings, bullet points, bold text, code blocks) to make responses easy to read.

                                                Document Context is :

                                                {doc_context}

                                                Produce markdown output.
                                                """)
                                .defaultAdvisors(new SimpleLoggerAdvisor(),
                                                MessageChatMemoryAdvisor.builder(memory).build())
                                .build();
        }

        @Bean
        public OpenAPI openAPI() {
                String securitySchemeName = "bearerAuth";

                return new OpenAPI()
                                .info(
                                                new Info()
                                                                .title("DocMind — AI Document Intelligence & RAG backend")
                                                                .description("REST API for DocMind: Multi-format document ingestion, vector embeddings with PostgreSQL pgvector, and hybrid conversational Q&A with OpenAI.")
                                                                .version("1.0.0")
                                                                .contact(new Contact()
                                                                                .name("Substring Technologies")
                                                                                .email("support@substringtechnolgoies.com")
                                                                                .url("https://substringtechnologies.com")))
                                .components(new Components()
                                                .addSecuritySchemes(
                                                                securitySchemeName,
                                                                new SecurityScheme()
                                                                                .name(securitySchemeName)
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")))
                                .addSecurityItem(
                                                new SecurityRequirement()
                                                                .addList(securitySchemeName));
        }

        @Bean
        public ModelMapper modelMapper() {
                return new ModelMapper();
        }
}