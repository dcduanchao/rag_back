package com.dc.controller;

import com.dc.vo.ChatErrorVO;
import com.dc.vo.RetrievalRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

/** SSE 接口骨架，不调用模型或检索服务。 */
@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestBody RetrievalRequest request) throws IOException {
        // TODO: 实现 citations、delta、done 事件及异常处理。
        SseEmitter emitter = new SseEmitter();
        ChatErrorVO error = new ChatErrorVO();
        error.setMessage("接口暂未实现");
        emitter.send(SseEmitter.event().name("error").data(error, MediaType.APPLICATION_JSON));
        emitter.complete();
        return emitter;
    }
}
