package services;

import java.net.URI;
import java.util.Locale;

/** Contains helpers related to parsing and validating URLs. */
public final class UrlUtils {
  private UrlUtils() {}

  /**
   * Returns the value if it is a path on this site and throws otherwise. A protocol-relative URL
   * such as {@code //example.com} has no scheme but still names another host, so it is rejected
   * along with absolute URLs.
   */
  public static String checkIsRelativeUrl(String value) {
    if (value.isBlank()) {
      return value;
    }
    // URI.create throws for a backslash, so a value like "/\host" never gets past it.
    URI uri = URI.create(value);
    if (uri.isAbsolute() || value.startsWith("//")) {
      throw new RuntimeException("Invalid absolute URL. Only relative URLs are allowed.");
    }
    return value;
  }

  /**
   * Returns the value if it is an absolute {@code http} or {@code https} URL and an empty string
   * otherwise, so the result is safe to set an {@code href} to. A scheme such as {@code
   * javascript:} or {@code data:} runs in the page that links to it instead of navigating away, so
   * only the two web schemes are kept.
   */
  public static String httpUrlOrEmpty(String value) {
    if (value == null) {
      return "";
    }
    // Browsers ignore leading whitespace and control characters when they read a URL, and the
    // scheme is case insensitive, so match against the trimmed, lower cased value.
    String url = value.trim();
    String lowerCasedUrl = url.toLowerCase(Locale.ROOT);
    if (lowerCasedUrl.startsWith("http://") || lowerCasedUrl.startsWith("https://")) {
      return url;
    }
    return "";
  }
}
