package services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import junitparams.JUnitParamsRunner;
import junitparams.Parameters;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JUnitParamsRunner.class)
public class UrlUtilsTest {

  @Test
  @Parameters({"/programs/1/blocks", "/", "relative/path", "", " "})
  public void checkIsRelativeUrl_allowsRelativeUrls(String value) {
    assertEquals(value, UrlUtils.checkIsRelativeUrl(value));
  }

  @Test
  @Parameters({
    "https://evil.example",
    "http://evil.example",
    "//evil.example",
    "/\\evil.example",
    "\\\\evil.example",
    "\\/evil.example"
  })
  public void checkIsRelativeUrl_rejectsOffsiteUrls(String value) {
    assertThrows(RuntimeException.class, () -> UrlUtils.checkIsRelativeUrl(value));
  }
}
