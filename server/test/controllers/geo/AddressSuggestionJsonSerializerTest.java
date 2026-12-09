package controllers.geo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.common.collect.ImmutableList;
import controllers.BadRequestException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.Test;
import play.test.WithApplication;
import services.Address;
import services.geo.AddressLocation;
import services.geo.AddressSuggestion;

public final class AddressSuggestionJsonSerializerTest extends WithApplication {
  @Test
  public void serializingAndDeserializingANode() {
    AddressSuggestionJsonSerializer addressSuggestionJsonSerializer =
        instanceOf(AddressSuggestionJsonSerializer.class);

    ImmutableList<AddressSuggestion> suggestions = ImmutableList.of(buildSuggestion());

    String serializedSuggestions = addressSuggestionJsonSerializer.serialize(suggestions);

    ImmutableList<AddressSuggestion> deserializedSuggestions =
        addressSuggestionJsonSerializer.deserialize(serializedSuggestions);

    assertThat(deserializedSuggestions).isEqualTo(suggestions);
  }

  @Test
  public void deserializingANodeWhosePayloadWasEdited() {
    AddressSuggestionJsonSerializer addressSuggestionJsonSerializer =
        instanceOf(AddressSuggestionJsonSerializer.class);

    String serializedNode =
        addressSuggestionJsonSerializer.serialize(ImmutableList.of(buildSuggestion()));
    String nodeJson =
        new String(Base64.getDecoder().decode(serializedNode), StandardCharsets.UTF_8);
    // Edit the suggestion the session user is offered, leaving the signature alone.
    String editedNodeJson = nodeJson.replace("92373", "92374");
    assertThat(editedNodeJson).isNotEqualTo(nodeJson);
    String editedNode =
        Base64.getEncoder().encodeToString(editedNodeJson.getBytes(StandardCharsets.UTF_8));

    assertThatThrownBy(() -> addressSuggestionJsonSerializer.deserialize(editedNode))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("signature invalid");
  }

  private static AddressSuggestion buildSuggestion() {
    Address address =
        Address.builder()
            .setStreet("380 New York St")
            .setLine2("")
            .setCity("Redlands")
            .setState("CA")
            .setZip("92373")
            .build();
    AddressLocation location =
        AddressLocation.builder()
            .setLongitude(-122.3360380354971)
            .setLatitude(47.578374020558954)
            .setWellKnownId(4326)
            .build();
    return AddressSuggestion.builder()
        .setAddress(address)
        .setLocation(location)
        .setSingleLineAddress("380 New York St, Redlands, California, 92373")
        .setScore(100)
        .build();
  }
}
