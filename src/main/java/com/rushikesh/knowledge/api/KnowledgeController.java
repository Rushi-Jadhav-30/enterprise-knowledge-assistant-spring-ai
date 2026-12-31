package com.rushikesh.knowledge.api;

import com.rushikesh.knowledge.service.KnowledgeIngestionService;
import com.rushikesh.knowledge.service.RagChatService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class KnowledgeController {

    private final KnowledgeIngestionService ingestionService;
    private final RagChatService ragChatService;

    public KnowledgeController(KnowledgeIngestionService ingestionService,
                               RagChatService ragChatService) {
        this.ingestionService = ingestionService;
        this.ragChatService = ragChatService;
    }

    /** Ingest a document: it is chunked, embedded and stored in pgvector. */
    @PostMapping("/documents")
    public Map<String, Object> ingest(@Valid @RequestBody IngestRequest request) {
        int chunks = ingestionService.ingest(request.source(), request.content());
        return Map.of("source", request.source(), "chunksIndexed", chunks);
    }

    /** Ask a question and receive a grounded answer with cited sources. */
    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        RagChatService.Answer answer = ragChatService.ask(request.question());
        return new ChatResponse(answer.answer(), answer.sources());
    }

    public record IngestRequest(@NotBlank String source, @NotBlank String content) {
    }

    public record ChatRequest(@NotBlank String question) {
    }

    public record ChatResponse(String answer, List<String> sources) {
    }
}
