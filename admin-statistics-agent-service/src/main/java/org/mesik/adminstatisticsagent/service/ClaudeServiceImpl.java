package org.mesik.adminstatisticsagent.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.adminstatisticsagent.config.ClaudeProperties;
import org.mesik.adminstatisticsagent.exception.BusinessException;
import org.mesik.adminstatisticsagent.exception.ErrorCode;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClaudeServiceImpl implements ClaudeService {

    private static final String SYSTEM_PROMPT = """
            당신은 맛집 추천 서비스의 관리자 통계 분석 도우미입니다.
            사용자가 요청한 통계 질문에 대해 제공된 도구를 사용하여 데이터를 조회하고 분석 결과를 제공합니다.

            다음 규칙을 따르세요:
            1. 사용자의 질문을 분석하여 적절한 통계 도구를 선택합니다.
            2. 도구 실행 결과를 기반으로 명확하고 간결한 분석을 제공합니다.
            3. 숫자 데이터는 읽기 쉬운 형식으로 포맷합니다.
            4. 차트로 시각화할 수 있는 데이터인 경우 적절한 차트 타입을 추천합니다.
            5. 지원하지 않는 질문에 대해서는 친절하게 안내합니다.
            """;

    private final AnthropicClient anthropicClient;
    private final ClaudeProperties claudeProperties;

    @Override
    public Mono<Message> sendMessage(String userMessage, List<Tool> tools) {
        return Mono.fromCallable(() -> {
                    MessageCreateParams.Builder builder = MessageCreateParams.builder()
                            .model(claudeProperties.getModel())
                            .maxTokens(claudeProperties.getMaxTokens())
                            .system(SYSTEM_PROMPT)
                            .addUserMessage(userMessage);

                    tools.forEach(builder::addTool);

                    log.debug("Claude API 호출: userMessage={}, toolCount={}", userMessage, tools.size());
                    return anthropicClient.messages().create(builder.build());
                })
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(claudeProperties.getTimeout().plusSeconds(5))
                .doOnSuccess(message -> log.debug("Claude API 응답: id={}, stopReason={}",
                        message.id(), message.stopReason()))
                .doOnError(e -> log.error("Claude API 호출 실패: {}", e.getMessage()))
                .onErrorMap(e -> !(e instanceof BusinessException),
                        e -> new BusinessException(ErrorCode.AI_QUERY_FAILED, e));
    }

    @Override
    public Mono<Message> sendMessages(List<MessageParam> messages, List<Tool> tools) {
        return Mono.fromCallable(() -> {
                    MessageCreateParams.Builder builder = MessageCreateParams.builder()
                            .model(claudeProperties.getModel())
                            .maxTokens(claudeProperties.getMaxTokens())
                            .system(SYSTEM_PROMPT);

                    messages.forEach(builder::addMessage);
                    tools.forEach(builder::addTool);

                    log.debug("Claude API 호출 (messages): messageCount={}, toolCount={}",
                            messages.size(), tools.size());
                    return anthropicClient.messages().create(builder.build());
                })
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(claudeProperties.getTimeout().plusSeconds(5))
                .doOnSuccess(message -> log.debug("Claude API 응답: id={}, stopReason={}",
                        message.id(), message.stopReason()))
                .doOnError(e -> log.error("Claude API 호출 실패: {}", e.getMessage()))
                .onErrorMap(e -> !(e instanceof BusinessException),
                        e -> new BusinessException(ErrorCode.AI_QUERY_FAILED, e));
    }
}
