package services.applicant.question;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import models.ApplicantModel;
import org.junit.Before;
import org.junit.Test;
import repository.ResetPostgres;
import services.LocalizedStrings;
import services.applicant.ApplicantData;
import services.geojson.Feature;
import services.geojson.Geometry;
import services.question.MapSettingType;
import services.question.QuestionSetting;
import services.question.types.MapQuestionDefinition;
import services.question.types.QuestionDefinitionConfig;

public final class MapQuestionTest extends ResetPostgres {
  private static final MapQuestionDefinition mapQuestionDefinition =
      new MapQuestionDefinition(
          QuestionDefinitionConfig.builder()
              .setName("map question")
              .setDescription("map description")
              .setQuestionText(LocalizedStrings.of(Locale.US, "What is your location?"))
              .setQuestionHelpText(LocalizedStrings.of(Locale.US, "Select a location"))
              .setId(OptionalLong.of(1))
              .setLastModifiedTime(Optional.empty())
              .build());

  private static final MapQuestionDefinition mapQuestionDefinitionWithSettings =
      new MapQuestionDefinition(
          QuestionDefinitionConfig.builder()
              .setName("map question")
              .setDescription("map description")
              .setQuestionText(LocalizedStrings.of(Locale.US, "What is your location?"))
              .setQuestionHelpText(LocalizedStrings.of(Locale.US, "Select a location"))
              .setId(OptionalLong.of(1))
              .setLastModifiedTime(Optional.empty())
              .setQuestionSettings(
                  ImmutableSet.of(
                      QuestionSetting.create("name", MapSettingType.LOCATION_NAME_GEO_JSON_KEY),
                      QuestionSetting.create(
                          "address", MapSettingType.LOCATION_ADDRESS_GEO_JSON_KEY),
                      QuestionSetting.create(
                          "details_url", MapSettingType.LOCATION_DETAILS_URL_GEO_JSON_KEY)))
              .build());

  private ApplicantModel applicant;
  private ApplicantData applicantData;

  @Before
  public void setUp() {
    applicant = new ApplicantModel();
    applicantData = applicant.getApplicantData();
  }

  @Test
  public void createLocationJson_withNullName_usesUnknownLocation() {
    ApplicantQuestion applicantQuestion =
        new ApplicantQuestion(mapQuestionDefinition, applicant, applicantData, Optional.empty());
    MapQuestion mapQuestion = applicantQuestion.createMapQuestion();

    String result = mapQuestion.createLocationJson("feature-123", null);

    assertThat(result).contains("\"featureId\":\"feature-123\"");
    assertThat(result).contains("\"locationName\":\"Unknown Location\"");
  }

  @Test
  public void createLocationJson_withProvidedName_usesProvidedName() {
    ApplicantQuestion applicantQuestion =
        new ApplicantQuestion(mapQuestionDefinition, applicant, applicantData, Optional.empty());
    MapQuestion mapQuestion = applicantQuestion.createMapQuestion();

    String result = mapQuestion.createLocationJson("feature-456", "Seattle Downtown");

    assertThat(result).contains("\"featureId\":\"feature-456\"");
    assertThat(result).contains("\"locationName\":\"Seattle Downtown\"");
  }

  @Test
  public void createLocationJson_withEmptyName_usesEmptyLocationName() {
    ApplicantQuestion applicantQuestion =
        new ApplicantQuestion(mapQuestionDefinition, applicant, applicantData, Optional.empty());
    MapQuestion mapQuestion = applicantQuestion.createMapQuestion();

    String result = mapQuestion.createLocationJson("feature-789", "");

    assertThat(result).contains("\"featureId\":\"feature-789\"");
    // Empty string is not null, so it should use the empty string
    assertThat(result).contains("\"locationName\":\"\"");
  }

  @Test
  public void getLocationDetailsUrl_httpUrl_returnsUrl() {
    MapQuestion mapQuestion = createMapQuestionWithSettings();

    String result =
        mapQuestion.getLocationDetailsUrl(featureWithDetailsUrl("https://example.com/details"));

    assertThat(result).isEqualTo("https://example.com/details");
  }

  @Test
  public void getLocationDetailsUrl_schemeRunsInPage_returnsEmpty() {
    MapQuestion mapQuestion = createMapQuestionWithSettings();

    String result =
        mapQuestion.getLocationDetailsUrl(
            featureWithDetailsUrl("javascript:alert(document.cookie)"));

    assertThat(result).isEmpty();
  }

  private MapQuestion createMapQuestionWithSettings() {
    return new ApplicantQuestion(
            mapQuestionDefinitionWithSettings, applicant, applicantData, Optional.empty())
        .createMapQuestion();
  }

  private static Feature featureWithDetailsUrl(String detailsUrl) {
    return new Feature(
        "Feature",
        new Geometry("Point", List.of(1.0, 2.0)),
        Map.of("name", "Location 1", "address", "123 Main St", "details_url", detailsUrl),
        "1");
  }
}
