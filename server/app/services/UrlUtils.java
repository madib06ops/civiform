package services;

import java.net.URI;

/** Contains helpers related to parsing and validating URLs. */
public final class UrlUtils {
  private UrlUtils() {}

  public static String checkIsRelativeUrl(String value) {
    if (value.isBlank()) {
      return value;
    }
    // Browsers resolve backslashes as forward slashes, so normalize first to
    // catch `/\host` and `\\host` style protocol-relative URLs.
    String normalized = value.replace('\\', '/');
    // A protocol-relative URL (`//host`) has no scheme, so URI.isAbsolute()
    // returns false for it, yet a browser navigates it off-site like any
    // absolute URL. Reject both.
    if (normalized.startsWith("//") || URI.create(normalized).isAbsolute()) {
      throw new RuntimeException("Invalid absolute URL. Only relative URLs are allowed.");
    }
    return value;
  }
}
