package org.mesik.crawling.config;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BrowserManager 테스트")
class BrowserManagerTest {

    @Mock
    private Browser browser;

    @Mock
    private PlaywrightProperties properties;

    @Mock
    private BrowserContext browserContext;

    @Mock
    private Page page;

    @InjectMocks
    private BrowserManager browserManager;

    @Test
    @DisplayName("새 페이지를 생성할 수 있어야 한다")
    void shouldCreateNewPage() {
        // given
        when(browser.newContext(any())).thenReturn(browserContext);
        when(browserContext.newPage()).thenReturn(page);

        PlaywrightProperties.Timeout timeout = new PlaywrightProperties.Timeout();
        timeout.setNavigation(30000);
        when(properties.getTimeout()).thenReturn(timeout);
        when(properties.getUserAgent()).thenReturn("TestUserAgent");

        // when
        Page result = browserManager.createPage();

        // then
        assertThat(result).isNotNull();
        verify(browser).newContext(any());
        verify(browserContext).newPage();
    }

    @Test
    @DisplayName("페이지를 안전하게 닫을 수 있어야 한다")
    void shouldClosePageSafely() {
        // when
        browserManager.closePage(page);

        // then
        verify(page).close();
    }

    @Test
    @DisplayName("null 페이지를 닫아도 예외가 발생하지 않아야 한다")
    void shouldHandleNullPageGracefully() {
        // when & then
        browserManager.closePage(null);
    }
}
