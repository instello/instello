package in.instello.module.student.dto;

import in.instello.common.address.dto.AddressResponse;
import in.instello.module.student.Student;
import java.time.Instant;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public record StudentResponse(
    String id,
    String usn,
    String institutionId,
    String institutionName,
    String programId,
    String programName,
    String programAlias,
    String programClassId,
    String className,
    String classAlias,
    String firstName,
    String lastName,
    String email,
    AddressResponse address,
    String fatherName,
    @Nullable String fatherPrimaryPhoneNumber,
    @Nullable String fatherSecondaryPhoneNumber,
    String motherName,
    @Nullable String motherPrimaryPhoneNumber,
    @Nullable String motherSecondaryPhoneNumber,
    String primaryPhoneNumber,
    @Nullable String secondaryPhoneNumber,
    @Nullable String profilePhoto,
    boolean active,
    Instant createdAt,
    @Nullable Instant updatedAt) {

  public static StudentResponse from(Student student) {
    return new StudentResponse(
        student.getId(),
        student.getUsn(),
        student.getInstitution().getId(),
        student.getInstitution().getName(),
        student.getProgram().getId(),
        student.getProgram().getName(),
        student.getProgram().getAlias(),
        student.getProgramClass().getId(),
        student.getProgramClass().getName(),
        student.getProgramClass().getAlias(),
        student.getFirstName(),
        student.getLastName(),
        student.getEmail(),
        Objects.requireNonNull(AddressResponse.from(student.getAddress())),
        student.getFatherName(),
        student.getFatherPrimaryPhoneNumber(),
        student.getFatherSecondaryPhoneNumber(),
        student.getMotherName(),
        student.getMotherPrimaryPhoneNumber(),
        student.getMotherSecondaryPhoneNumber(),
        student.getPrimaryPhoneNumber(),
        student.getSecondaryPhoneNumber(),
        student.getProfilePhoto(),
        student.isActive(),
        student.getCreatedAt(),
        student.getUpdatedAt());
  }
}
