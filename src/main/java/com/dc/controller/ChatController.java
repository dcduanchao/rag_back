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

    /**
     * 通过 SSE 执行单轮知识库 RAG 问答。
     * <p>实现步骤：复用检索服务，先发送 citations（引用顺序对应答案编号）；无命中时返回无依据提示，不调用模型。有命中时按上下文预算构建 Prompt，调用 ChatClient 流式输出 delta，正常结束发送 done，异常发送 error 并关闭连接；处理客户端断开、取消及超时。SSE 不使用 ApiResponse 包装。</p>
     *
     * @param request 知识库 ID、问题、TopK 和相似度阈值
     * @return SSE 流式响应
     * @throws IOException SSE 发送失败
     */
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
