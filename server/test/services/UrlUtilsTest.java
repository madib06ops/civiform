package services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.Test;

public final class UrlUtilsTest {

  @Test
  public void checkIsRelativeUrl_relativeValues_returnsValue() {
    assertThat(UrlUtils.checkIsRelativeUrl("/programs")).isEqualTo("/programs");
    assertThat(UrlUtils.checkIsRelativeUrl("/programs/1?a=b#c")).isEqualTo("/programs/1?a=b#c");
    assertThat(UrlUtils.checkIsRelativeUrl("programs/1")).isEqualTo("programs/1");
    assertThat(UrlUtils.checkIsRelativeUrl("")).isEmpty();
    assertThat(UrlUtils.checkIsRelativeUrl("  ")).isEqualTo("  ");
  }

  @Test
  public void checkIsRelativeUrl_absoluteUrl_throws() {
    assertThatThrownBy(() -> UrlUtils.checkIsRelativeUrl("https://example.com"))
        .isInstanceOf(RuntimeException.class);
  }

  @Test
  public void checkIsRelativeUrl_protocolRelativeUrl_throws() {
    assertThatThrownBy(() -> UrlUtils.checkIsRelativeUrl("//example.com"))
        .isInstanceOf(RuntimeException.class);
    assertThatThrownBy(() -> UrlUtils.checkIsRelativeUrl("//example.com/login"))
        .isInstanceOf(RuntimeException.class);
  }

  @Test
  public void checkIsRelativeUrl_extraLeadingSlashes_throws() {
    // Browsers treat these as another host, even though URI parses them as a path.
    assertThatThrownBy(() -> UrlUtils.checkIsRelativeUrl("///example.com"))
        .isInstanceOf(RuntimeException.class);
    assertThatThrownBy(() -> UrlUtils.checkIsRelativeUrl("////example.com"))
        .isInstanceOf(RuntimeException.class);
  }

  @Test
  public void checkIsRelativeUrl_slashBackslash_throws() {
    // Browsers read this as "//example.com". URI.create rejects the backslash.
    assertThatThrownBy(() -> UrlUtils.checkIsRelativeUrl("/\\example.com"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  public void httpUrlOrEmpty_httpUrls_returnsUrl() {
    assertThat(UrlUtils.httpUrlOrEmpty("https://example.com/details"))
        .isEqualTo("https://example.com/details");
    assertThat(UrlUtils.httpUrlOrEmpty("http://example.com/details"))
        .isEqualTo("http://example.com/details");
    assertThat(UrlUtils.httpUrlOrEmpty("HTTPS://example.com")).isEqualTo("HTTPS://example.com");
    assertThat(UrlUtils.httpUrlOrEmpty(" https://example.com ")).isEqualTo("https://example.com");
  }

  @Test
  public void httpUrlOrEmpty_schemeRunsInPage_returnsEmpty() {
    // These run in the page that links to them rather than navigating away.
    assertThat(UrlUtils.httpUrlOrEmpty("javascript:alert(document.cookie)")).isEmpty();
    assertThat(UrlUtils.httpUrlOrEmpty("JavaScript:alert(1)")).isEmpty();
    assertThat(UrlUtils.httpUrlOrEmpty("\tjavascript:alert(1)")).isEmpty();
    assertThat(UrlUtils.httpUrlOrEmpty("data:text/html,<script>alert(1)</script>")).isEmpty();
  }

  @Test
  public void httpUrlOrEmpty_notAnAbsoluteHttpUrl_returnsEmpty() {
    assertThat(UrlUtils.httpUrlOrEmpty(null)).isEmpty();
    assertThat(UrlUtils.httpUrlOrEmpty("")).isEmpty();
    assertThat(UrlUtils.httpUrlOrEmpty("/details")).isEmpty();
    assertThat(UrlUtils.httpUrlOrEmpty("//example.com")).isEmpty();
    assertThat(UrlUtils.httpUrlOrEmpty("example.com/details")).isEmpty();
  }
}
