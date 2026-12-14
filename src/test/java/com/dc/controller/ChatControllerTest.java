package com.dc.controller;

import com.dc.service.RagRetrievalService;
import com.dc.vo.RetrievalHitVO;
import com.dc.vo.RetrievalRequest;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChatControllerTest {

    private final RagRetrievalService retrieval = mock(RagRetrievalService.class);
    private final ChatClient client = mock(ChatClient.class, RETURNS_DEEP_STUBS);
    private final MockMvc mvc = createMvc();

    @Test
    void successfulStreamSendsCitationsThenDeltasThenDone() throws Exception {
        when(retrieval.search(any(RetrievalRequest.class))).thenReturn(List.of(hit()));
        when(client.prompt(any(Prompt.class)).stream().content())
                .thenReturn(Flux.just("Answer", " [1]"));

        String stream = response();
        assertThat(stream).contains("event:citations", "source-1", "event:delta", "Answer", " [1]", "event:done");
        assertThat(stream.indexOf("event:citations")).isLessThan(stream.indexOf("event:delta"));
        assertThat(stream.lastIndexOf("event:delta")).isLessThan(stream.indexOf("event:done"));
    }

    @Test
    void noHitsDoesNotCallModel() throws Exception {
        when(retrieval.search(any(RetrievalRequest.class))).thenReturn(List.of());
        clearInvocations(client);

        assertThat(response()).contains("event:citations", "data: []", "event:delta", "event:done");
        verifyNoInteractions(client);
    }

    @Test
    void upstreamFailureSendsErrorWithoutDone() throws Exception {
        when(retrieval.search(any(RetrievalRequest.class))).thenReturn(List.of(hit()));
        when(client.prompt(any(Prompt.class)).stream().content())
                .thenReturn(Flux.error(new IllegalStateException("private upstream details")));

        assertThat(response()).contains("event:citations", "event:error")
                .doesNotContain("event:done", "private upstream details");
    }

    private MockMvc createMvc() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        when(builder.build()).thenReturn(client);
        return MockMvcBuilders.standaloneSetup(new ChatController(retrieval, builder)).build();
    }

    private String response() throws Exception {
        MvcResult pending = mvc.perform(post("/api/v1/chat/stream")
                        .contentType("application/json")
                        .content("""
                                {"knowledgeBaseId":"1","query":"What is JVM?","topK":5,"threshold":0.55}
                                """))
                .andExpect(request().asyncStarted())
                .andReturn();
        pending.getAsyncResult(3000);
        return mvc.perform(asyncDispatch(pending)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    private static RetrievalHitVO hit() {
        RetrievalHitVO hit = new RetrievalHitVO();
        hit.setId("source-1");
        hit.setContent("JVM runs Java bytecode.");
        return hit;
    }
}
