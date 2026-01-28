package org.mesik.adminstatisticsagent.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.*;
import com.anthropic.services.blocking.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.adminstatisticsagent.config.ClaudeProperties;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ClaudeServiceTest {

    @Mock
    private AnthropicClient anthropicClient;

    @Mock
    private MessageService messageService;

    @Mock
    private Message mockMessage;

    private ClaudeProperties claudeProperties;

    private ClaudeService claudeService;

    @BeforeEach
    void setUp() {
        claudeProperties = new ClaudeProperties();
        claudeProperties.setApiKey("test-api-key");
        claudeProperties.setModel("claude-sonnet-4-20250514");
        claudeProperties.setMaxTokens(4096);
        claudeProperties.setTimeout(Duration.ofSeconds(30));

        when(anthropicClient.messages()).thenReturn(messageService);
        claudeService = new ClaudeServiceImpl(anthropicClient, claudeProperties);
    }

    @Test
    @DisplayName("Tool 없이 메시지를 전송하고 응답을 받을 수 있다")
    void shouldSendMessageWithoutTools() {
        // given
        when(mockMessage.id()).thenReturn("msg-123");
        when(mockMessage.stopReason()).thenReturn(Optional.of(StopReason.END_TURN));
        TextBlock textBlock = mock(TextBlock.class);
        when(textBlock.text()).thenReturn("안녕하세요! 무엇을 도와드릴까요?");
        when(mockMessage.content()).thenReturn(List.of(ContentBlock.ofText(textBlock)));
        when(messageService.create(any(MessageCreateParams.class))).thenReturn(mockMessage);

        // when & then
        StepVerifier.create(claudeService.sendMessage("안녕하세요", List.of()))
                .assertNext(message -> {
                    assertThat(message).isNotNull();
                    assertThat(message.id()).isEqualTo("msg-123");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Tool과 함께 메시지를 전송할 수 있다")
    void shouldSendMessageWithTools() {
        // given
        Tool tool = Tool.builder()
                .name("get_restaurant_stats")
                .description("Get restaurant statistics")
                .inputSchema(Tool.InputSchema.builder()
                        .putAdditionalProperty("type", JsonValue.from("object"))
                        .build())
                .build();

        when(mockMessage.id()).thenReturn("msg-456");
        when(mockMessage.stopReason()).thenReturn(Optional.of(StopReason.TOOL_USE));
        when(messageService.create(any(MessageCreateParams.class))).thenReturn(mockMessage);

        // when & then
        StepVerifier.create(claudeService.sendMessage("레스토랑 통계 보여줘", List.of(tool)))
                .assertNext(message -> {
                    assertThat(message).isNotNull();
                    assertThat(message.id()).isEqualTo("msg-456");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("여러 메시지를 전송할 수 있다")
    void shouldSendMultipleMessages() {
        // given
        Tool tool = Tool.builder()
                .name("get_restaurant_stats")
                .description("Get restaurant statistics")
                .inputSchema(Tool.InputSchema.builder()
                        .putAdditionalProperty("type", JsonValue.from("object"))
                        .build())
                .build();

        List<MessageParam> messages = List.of(
                MessageParam.builder()
                        .role(MessageParam.Role.USER)
                        .content("레스토랑 통계 보여줘")
                        .build()
        );

        when(mockMessage.id()).thenReturn("msg-789");
        when(mockMessage.stopReason()).thenReturn(Optional.of(StopReason.END_TURN));
        when(messageService.create(any(MessageCreateParams.class))).thenReturn(mockMessage);

        // when & then
        StepVerifier.create(claudeService.sendMessages(messages, List.of(tool)))
                .assertNext(message -> {
                    assertThat(message).isNotNull();
                    assertThat(message.id()).isEqualTo("msg-789");
                })
                .verifyComplete();
    }
}
