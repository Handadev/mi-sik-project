package org.mesik.crawling.util;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitUntilState;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public final class PlaywrightHelper {

    private PlaywrightHelper() {
    }

    public static void navigateTo(Page page, String url) {
        log.debug("Navigating to: {}", url);
        page.navigate(url, new Page.NavigateOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE));
    }

    public static String getTextSafe(Page page, String selector) {
        try {
            Locator locator = page.locator(selector).first();
            if (locator.count() > 0) {
                return locator.textContent().trim();
            }
        } catch (Exception e) {
            log.trace("Selector not found: {}", selector);
        }
        return null;
    }

    public static String getTextSafe(Locator parent, String selector) {
        try {
            Locator locator = parent.locator(selector).first();
            if (locator.count() > 0) {
                return locator.textContent().trim();
            }
        } catch (Exception e) {
            log.trace("Selector not found in parent: {}", selector);
        }
        return null;
    }

    public static String getAttributeSafe(Page page, String selector, String attribute) {
        try {
            Locator locator = page.locator(selector).first();
            if (locator.count() > 0) {
                return locator.getAttribute(attribute);
            }
        } catch (Exception e) {
            log.trace("Selector or attribute not found: {} [{}]", selector, attribute);
        }
        return null;
    }

    public static List<String> getAllTextSafe(Page page, String selector) {
        List<String> texts = new ArrayList<>();
        try {
            List<Locator> locators = page.locator(selector).all();
            for (Locator locator : locators) {
                String text = locator.textContent();
                if (text != null && !text.isBlank()) {
                    texts.add(text.trim());
                }
            }
        } catch (Exception e) {
            log.trace("Selectors not found: {}", selector);
        }
        return texts;
    }

    public static List<Map<String, String>> getAllElementsWithAttributes(Page page, String selector, String... attributes) {
        List<Map<String, String>> elements = new ArrayList<>();
        try {
            List<Locator> locators = page.locator(selector).all();
            for (Locator locator : locators) {
                Map<String, String> attrs = new HashMap<>();
                attrs.put("text", locator.textContent());
                for (String attr : attributes) {
                    attrs.put(attr, locator.getAttribute(attr));
                }
                elements.add(attrs);
            }
        } catch (Exception e) {
            log.trace("Selectors not found: {}", selector);
        }
        return elements;
    }

    public static Double parseDoubleSafe(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            String cleaned = value.replaceAll("[^0-9.]", "");
            if (cleaned.isEmpty()) {
                return null;
            }
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Long parseLongSafe(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            String cleaned = value.replaceAll("[^0-9]", "");
            if (cleaned.isEmpty()) {
                return null;
            }
            return Long.parseLong(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
