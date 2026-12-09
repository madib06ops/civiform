package services;

import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import javax.annotation.Nullable;

public final class CryptographicUtils {

  /** Apply the HMAC-SHA-256 hashing function to the input using the provided key. */
  public static String sign(String message, String key) {
    byte[] rawMessage = message.getBytes(StandardCharsets.UTF_8);
    byte[] rawKey = key.getBytes(StandardCharsets.UTF_8);

    HashFunction hashFunction = Hashing.hmacSha256(rawKey);
    HashCode saltedMessage = hashFunction.hashBytes(rawMessage);

    return Base64.getEncoder().encodeToString(saltedMessage.asBytes());
  }

  /**
   * Compares a value derived from a secret, such as a signature produced by {@link #sign}, against
   * a value supplied by the caller.
   *
   * <p>Use this rather than {@link String#equals} wherever {@code actual} comes from a request.
   * {@code String.equals} stops at the first character that differs, so how long it runs says how
   * many leading characters of {@code expected} were guessed correctly, and a caller that can
   * submit candidate values can read the expected one off that. This compares every byte.
   *
   * @param expected the value the server computed
   * @param actual the value to check it against, null if the caller supplied none
   */
  public static boolean constantTimeEquals(String expected, @Nullable String actual) {
    if (actual == null) {
      return false;
    }
    return MessageDigest.isEqual(
        expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
  }
}
