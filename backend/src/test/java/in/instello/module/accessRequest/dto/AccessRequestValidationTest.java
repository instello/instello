package in.instello.module.accessRequest.dto;

import static org.assertj.core.api.Assertions.assertThat;

import in.instello.common.address.dto.AddressRequest;
import in.instello.common.address.dto.Create;
import in.instello.module.accessRequest.entity.AccessRequestStatus;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@SuppressWarnings("NullAway") // passes null on purpose
class AccessRequestValidationTest {

  private static final Validator VALIDATOR =
      Validation.buildDefaultValidatorFactory().getValidator();

  private static final AddressRequest ADDRESS =
      new AddressRequest("1 Main St", null, "Chennai", "Tamil Nadu", "600001");

  // ---------- helpers ----------

  private static Set<String> violatedFields(Object value) {
    return VALIDATOR.validate(value).stream()
        .map(violation -> violation.getPropertyPath().toString())
        .collect(Collectors.toSet());
  }

  private static CreateAccessRequestRequest create(
      String organizationName,
      String firstName,
      String lastName,
      String email,
      String phone,
      AddressRequest address,
      String message) {
    return new CreateAccessRequestRequest(
        organizationName, firstName, lastName, email, phone, address, message);
  }

  private static CreateAccessRequestRequest createWithOrganizationName(String value) {
    return create(value, "Olivia", "Owner", "owner@example.com", "9876543210", ADDRESS, null);
  }

  private static CreateAccessRequestRequest createWithFirstName(String value) {
    return create("Acme", value, "Owner", "owner@example.com", "9876543210", ADDRESS, null);
  }

  private static CreateAccessRequestRequest createWithLastName(String value) {
    return create("Acme", "Olivia", value, "owner@example.com", "9876543210", ADDRESS, null);
  }

  private static CreateAccessRequestRequest createWithEmail(String value) {
    return create("Acme", "Olivia", "Owner", value, "9876543210", ADDRESS, null);
  }

  private static CreateAccessRequestRequest createWithPhone(String value) {
    return create("Acme", "Olivia", "Owner", "owner@example.com", value, ADDRESS, null);
  }

  private static CreateAccessRequestRequest createWithAddress(AddressRequest value) {
    return create("Acme", "Olivia", "Owner", "owner@example.com", "9876543210", value, null);
  }

  private static CreateAccessRequestRequest createWithMessage(String value) {
    return create("Acme", "Olivia", "Owner", "owner@example.com", "9876543210", ADDRESS, value);
  }

  // ---------- CreateAccessRequestRequest ----------

  @Test
  void aCompleteSubmissionWithoutAMessageIsValid() {
    assertThat(violatedFields(createWithMessage(null))).isEmpty();
  }

  @Test
  void aCompleteSubmissionWithAMessageIsValid() {
    assertThat(violatedFields(createWithMessage("We run three schools."))).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " "})
  void organizationNameIsRequired(String value) {
    assertThat(violatedFields(createWithOrganizationName(value))).contains("organizationName");
  }

  @Test
  void organizationNameIsLimitedTo200Characters() {
    assertThat(violatedFields(createWithOrganizationName("a".repeat(200)))).isEmpty();
    assertThat(violatedFields(createWithOrganizationName("a".repeat(201))))
        .containsExactly("organizationName");
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " "})
  void firstNameIsRequired(String value) {
    assertThat(violatedFields(createWithFirstName(value))).contains("firstName");
  }

  @Test
  void firstNameIsLimitedTo100Characters() {
    assertThat(violatedFields(createWithFirstName("a".repeat(100)))).isEmpty();
    assertThat(violatedFields(createWithFirstName("a".repeat(101)))).containsExactly("firstName");
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " "})
  void lastNameIsRequired(String value) {
    assertThat(violatedFields(createWithLastName(value))).contains("lastName");
  }

  @Test
  void lastNameIsLimitedTo100Characters() {
    assertThat(violatedFields(createWithLastName("a".repeat(100)))).isEmpty();
    assertThat(violatedFields(createWithLastName("a".repeat(101)))).containsExactly("lastName");
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " ", "not-an-email", "missing-at.example.com", "two@@example.com"})
  void emailMustBePresentAndWellFormed(String value) {
    assertThat(violatedFields(createWithEmail(value))).contains("email");
  }

  @Test
  void emailIsLimitedTo255Characters() {
    assertThat(violatedFields(createWithEmail("a".repeat(250) + "@b.com"))).contains("email");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "9876543210",
        "+919876543210",
        "+91 98765 43210",
        "(044) 2345-6789",
        "1234567",
        "11111111111111111111"
      })
  void phoneAcceptsDigitsSpacesBracketsHyphensAndALeadingPlus(String value) {
    assertThat(violatedFields(createWithPhone(value))).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        " ",
        "123456",
        "111111111111111111111",
        "abcdefghij",
        "98765@43210",
        "98+7654321"
      })
  void phoneRejectsOtherFormatsAndLengths(String value) {
    assertThat(violatedFields(createWithPhone(value))).contains("phone");
  }

  @Test
  void addressIsRequired() {
    assertThat(violatedFields(createWithAddress(null))).contains("address");
  }

  @ParameterizedTest
  @ValueSource(strings = {"60001", "6000011", "abcdef", "60 001", ""})
  void postalCodeMustBeExactlySixDigits(String value) {
    AddressRequest address = new AddressRequest("1 Main St", null, "Chennai", "Tamil Nadu", value);

    assertThat(violatedFields(createWithAddress(address))).contains("address.postalCode");
  }

  @Test
  void addressTextFieldsHaveLengthLimits() {
    assertThat(
            violatedFields(
                createWithAddress(
                    new AddressRequest(
                        "a".repeat(255),
                        "b".repeat(255),
                        "c".repeat(100),
                        "d".repeat(100),
                        "600001"))))
        .isEmpty();
    assertThat(
            violatedFields(
                createWithAddress(
                    new AddressRequest(
                        "a".repeat(256),
                        "b".repeat(256),
                        "c".repeat(101),
                        "d".repeat(101),
                        "600001"))))
        .containsExactlyInAnyOrder(
            "address.lineOne", "address.lineTwo", "address.city", "address.state");
  }

  @Test
  void addressFieldsAreRequiredInTheCreateGroup() {
    Set<String> violated =
        VALIDATOR.validate(new AddressRequest("", null, " ", "", ""), Create.class).stream()
            .map(violation -> violation.getPropertyPath().toString())
            .collect(Collectors.toSet());

    assertThat(violated).containsExactlyInAnyOrder("lineOne", "city", "state", "postalCode");
  }

  @Test
  void aCompleteAddressIsValidInTheCreateGroup() {
    assertThat(VALIDATOR.validate(ADDRESS, Create.class)).isEmpty();
  }

  @Test
  void messageIsLimitedTo2000Characters() {
    assertThat(violatedFields(createWithMessage("a".repeat(2000)))).isEmpty();
    assertThat(violatedFields(createWithMessage("a".repeat(2001)))).containsExactly("message");
  }

  // ---------- ApproveAccessRequestRequest ----------

  @Test
  void approveWithNoOverridesIsValid() {
    assertThat(violatedFields(new ApproveAccessRequestRequest(null, null, null, null))).isEmpty();
  }

  @Test
  void approveWithValidOverridesIsValid() {
    assertThat(
            violatedFields(
                new ApproveAccessRequestRequest(
                    "New Name", "new@example.com", "9123456780", ADDRESS)))
        .isEmpty();
  }

  @Test
  void approveOrganizationNameMustBeBetween1And200Characters() {
    assertThat(violatedFields(new ApproveAccessRequestRequest("", null, null, null)))
        .containsExactly("organizationName");
    assertThat(violatedFields(new ApproveAccessRequestRequest("a".repeat(200), null, null, null)))
        .isEmpty();
    assertThat(violatedFields(new ApproveAccessRequestRequest("a".repeat(201), null, null, null)))
        .containsExactly("organizationName");
  }

  @ParameterizedTest
  @ValueSource(strings = {"not-an-email", "two@@example.com"})
  void approveEmailMustBeWellFormed(String value) {
    assertThat(violatedFields(new ApproveAccessRequestRequest(null, value, null, null)))
        .containsExactly("email");
  }

  @ParameterizedTest
  @ValueSource(strings = {"abc", "123456", "111111111111111111111"})
  void approvePhoneMustMatchTheSubmissionFormat(String value) {
    assertThat(violatedFields(new ApproveAccessRequestRequest(null, null, value, null)))
        .containsExactly("phone");
  }

  @Test
  void approveAddressOverrideIsValidated() {
    AddressRequest address = new AddressRequest("1 Main St", null, "Chennai", "Tamil Nadu", "123");

    assertThat(violatedFields(new ApproveAccessRequestRequest(null, null, null, address)))
        .containsExactly("address.postalCode");
  }

  // ---------- RejectAccessRequestRequest ----------

  @ParameterizedTest
  @ValueSource(strings = {"", " "})
  void rejectionReasonIsRequired(String value) {
    assertThat(violatedFields(new RejectAccessRequestRequest(value))).containsExactly("reason");
  }

  @Test
  void rejectionReasonIsRequiredWhenMissing() {
    assertThat(violatedFields(new RejectAccessRequestRequest(null))).containsExactly("reason");
  }

  @Test
  void rejectionReasonIsLimitedTo2000Characters() {
    assertThat(violatedFields(new RejectAccessRequestRequest("a".repeat(2000)))).isEmpty();
    assertThat(violatedFields(new RejectAccessRequestRequest("a".repeat(2001))))
        .containsExactly("reason");
  }

  // ---------- UpdateAccessRequestRequest ----------

  @Test
  void updateWithNoFieldsIsValid() {
    assertThat(violatedFields(new UpdateAccessRequestRequest(null, null))).isEmpty();
  }

  @Test
  void updateAcceptsAStatusAndNotes() {
    assertThat(
            violatedFields(new UpdateAccessRequestRequest(AccessRequestStatus.CONTACTED, "note")))
        .isEmpty();
  }

  @Test
  void updateNotesAreLimitedTo5000Characters() {
    assertThat(violatedFields(new UpdateAccessRequestRequest(null, "a".repeat(5000)))).isEmpty();
    assertThat(violatedFields(new UpdateAccessRequestRequest(null, "a".repeat(5001))))
        .containsExactly("adminNotes");
  }
}
