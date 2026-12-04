package com.gomilkyway.profile.adari.pages;

import com.gomilkyway.profile.adari.utils.SanitizingUtil;

/** Deliberate public contract: never serialize JPA audit/account metadata. */
public record PublicPage(Long id, String title, String content, String slug, String excerpt) {
    public static PublicPage from(Page page) {
        String safe = SanitizingUtil.safeHtml(page.getContent());
        return new PublicPage(page.getId(), page.getTitle(), safe, page.getSlug(),
                SanitizingUtil.stripAndOneLine(safe).substring(0,
                        Math.min(50, SanitizingUtil.stripAndOneLine(safe).length())));
    }
}
