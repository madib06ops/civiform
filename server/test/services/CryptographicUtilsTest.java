package services;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public final class CryptographicUtilsTest {

  private static final String KEY = "signing-key";
  private static final String MESSAGE = "{\"pageSize\":10}";

  @Test
  public void sign_sameMessageAndKey_returnsSameSignature() {
    assertThat(CryptographicUtils.sign(MESSAGE, KEY))
        .isEqualTo(CryptographicUtils.sign(MESSAGE, KEY));
  }

  @Test
  public void sign_differentKey_returnsDifferentSignature() {
    assertThat(CryptographicUtils.sign(MESSAGE, KEY))
        .isNotEqualTo(CryptographicUtils.sign(MESSAGE, "other-signing-key"));
  }

  @Test
  public void constantTimeEquals_matchingSignature_returnsTrue() {
    String signature = CryptographicUtils.sign(MESSAGE, KEY);
    // An equal value that is not the same instance, as it is when it arrives on a request.
    String equalSignature = signature.substring(0, 10) + signature.substring(10);

    assertThat(CryptographicUtils.constantTimeEquals(signature, signature)).isTrue();
    assertThat(CryptographicUtils.constantTimeEquals(signature, equalSignature)).isTrue();
  }

  @Test
  public void constantTimeEquals_signatureForAnotherMessage_returnsFalse() {
    assertThat(
            CryptographicUtils.constantTimeEquals(
                CryptographicUtils.sign(MESSAGE, KEY),
                CryptographicUtils.sign("{\"pageSize\":1000}", KEY)))
        .isFalse();
  }

  @Test
  public void constantTimeEquals_signatureDifferingInLastCharacter_returnsFalse() {
    String signature = CryptographicUtils.sign(MESSAGE, KEY);
    String lastCharacter = signature.substring(signature.length() - 1);
    String tampered =
        signature.substring(0, signature.length() - 1) + (lastCharacter.equals("A") ? "B" : "A");

    assertThat(CryptographicUtils.constantTimeEquals(signature, tampered)).isFalse();
  }

  @Test
  public void constantTimeEquals_differentLengths_returnsFalse() {
    String signature = CryptographicUtils.sign(MESSAGE, KEY);

    assertThat(CryptographicUtils.constantTimeEquals(signature, signature + "A")).isFalse();
    assertThat(
            CryptographicUtils.constantTimeEquals(
                signature, signature.substring(0, signature.length() - 1)))
        .isFalse();
    assertThat(CryptographicUtils.constantTimeEquals(signature, "")).isFalse();
  }

  @Test
  public void constantTimeEquals_nullActual_returnsFalse() {
    assertThat(CryptographicUtils.constantTimeEquals(CryptographicUtils.sign(MESSAGE, KEY), null))
        .isFalse();
  }
}
