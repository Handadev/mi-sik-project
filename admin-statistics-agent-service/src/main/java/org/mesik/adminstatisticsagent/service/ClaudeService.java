package org.mesik.adminstatisticsagent.service;

import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.Tool;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ClaudeService {

    Mono<Message> sendMessage(String userMessage, List<Tool> tools);

    Mono<Message> sendMessages(List<MessageParam> messages, List<Tool> tools);
}
