package com.gomilkyway.profile.adari.utils;
import org.owasp.html.PolicyFactory;
import org.owasp.html.Sanitizers;
public final class SanitizingUtil {
    private static final PolicyFactory POLICY = Sanitizers.FORMATTING.and(Sanitizers.BLOCKS)
            .and(Sanitizers.LINKS).and(Sanitizers.IMAGES).and(Sanitizers.TABLES).and(Sanitizers.STYLES);
    private SanitizingUtil() {}
    public static String safeHtml(String html) { return POLICY.sanitize(html == null ? "" : html); }
    public static String stripHtml(String html) { return org.jsoup.Jsoup.parse(html == null ? "" : html).text().trim(); }
    public static String stripAndOneLine(String html) { return stripHtml(html).replaceAll("\\s+", " "); }
    public static String sanitizeFileName(String name) { return name.replaceAll("[^a-zA-Z0-9-_.]", ""); }
}
