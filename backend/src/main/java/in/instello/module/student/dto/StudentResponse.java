package in.instello.module.student.dto;

import in.instello.common.address.dto.AddressResponse;
import in.instello.module.programClass.ProgramClass;
import in.instello.module.student.Student;
import in.instello.module.studentBatch.StudentBatch;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public record StudentResponse(
    String id,
    String usn,
    InstitutionDetails institution,
    ProgramDetails program,
    ClassDetails programClass,
    @Schema(description = "Assigned batch. Null when the student is unassigned.")
        @Nullable BatchDetails batch,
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
    var institution = student.getInstitution();
    var program = student.getProgram();
    ProgramClass programClass = student.getProgramClass();
    StudentBatch batch = student.getBatch();

    return new StudentResponse(
        student.getId(),
        student.getUsn(),
        new InstitutionDetails(institution.getId(), institution.getName()),
        new ProgramDetails(program.getId(), program.getName(), program.getAlias()),
        new ClassDetails(programClass.getId(), programClass.getName(), programClass.getAlias()),
        batch == null
            ? null
            : new BatchDetails(
                Objects.requireNonNull(batch.getId()),
                batch.getNumIdx(),
                "Batch-" + batch.getDisplayName(),
                batch.getStatus()),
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

  public record InstitutionDetails(String id, String name) {}

  public record ProgramDetails(String id, String name, String alias) {}

  public record ClassDetails(String id, String name, String alias) {}

  public record BatchDetails(String id, int numIdx, String batchName, StudentBatch.Status status) {}
}
