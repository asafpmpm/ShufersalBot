package com.whatsappbot.core.service.extractor.impl;

import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

@Log4j2
@Component
@NoArgsConstructor
final class CsrfTokenExtractor {

    public String extractToken(final String pageContent) {
        if (StringUtils.isBlank(pageContent)) {
            log.warn("Unable to extract CSRF token from empty page");
            return StringUtils.EMPTY;
        }

        Document document = Jsoup.parse(pageContent);
        Element csrfMetaTag = document.selectFirst("meta[name=_csrf]");

        if (csrfMetaTag != null) {
            String csrfToken = csrfMetaTag.attr("content");
            log.info("CSRF Token: {}", csrfToken);
            return csrfToken;
        } else {
            log.warn("CSRF token not found.");
            return StringUtils.EMPTY;
        }
    }
}
