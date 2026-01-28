package org.mesik.adminstatisticsagent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ToolRegistryTest {

    private ToolRegistry toolRegistry;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        toolRegistry = new ToolRegistry(List.of(
                createMockTool("testTool1", "Test tool 1 description"),
                createMockTool("testTool2", "Test tool 2 description")
        ));
    }

    @Test
    @DisplayName("등록된 Tool을 이름으로 조회할 수 있다")
    void shouldGetToolByName() {
        // when
        Optional<StatisticsTool> tool = toolRegistry.getTool("testTool1");

        // then
        assertThat(tool).isPresent();
        assertThat(tool.get().getName()).isEqualTo("testTool1");
        assertThat(tool.get().getDescription()).isEqualTo("Test tool 1 description");
    }

    @Test
    @DisplayName("존재하지 않는 Tool 조회 시 빈 Optional을 반환한다")
    void shouldReturnEmptyForNonExistentTool() {
        // when
        Optional<StatisticsTool> tool = toolRegistry.getTool("nonExistentTool");

        // then
        assertThat(tool).isEmpty();
    }

    @Test
    @DisplayName("모든 등록된 Tool 목록을 조회할 수 있다")
    void shouldGetAllTools() {
        // when
        List<StatisticsTool> tools = toolRegistry.getAllTools();

        // then
        assertThat(tools).hasSize(2);
        assertThat(tools).extracting(StatisticsTool::getName)
                .containsExactlyInAnyOrder("testTool1", "testTool2");
    }

    @Test
    @DisplayName("모든 Tool 이름 목록을 조회할 수 있다")
    void shouldGetAllToolNames() {
        // when
        List<String> toolNames = toolRegistry.getAllToolNames();

        // then
        assertThat(toolNames).hasSize(2);
        assertThat(toolNames).containsExactlyInAnyOrder("testTool1", "testTool2");
    }

    private StatisticsTool createMockTool(String name, String description) {
        return new StatisticsTool() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public String getDescription() {
                return description;
            }

            @Override
            public JsonNode getInputSchema() {
                return objectMapper.createObjectNode()
                        .put("type", "object")
                        .set("properties", objectMapper.createObjectNode());
            }

            @Override
            public Mono<Object> execute(Map<String, Object> params) {
                return Mono.just(Map.of("result", "success"));
            }
        };
    }
}
