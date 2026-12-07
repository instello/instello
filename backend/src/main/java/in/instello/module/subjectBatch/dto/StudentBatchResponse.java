package in.instello.module.subjectBatch.dto;

import in.instello.module.student.Student;
import in.instello.module.subjectBatch.StudentBatch;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public record StudentBatchResponse(
    String studentId,
    String usn,
    String firstName,
    String lastName,
    String primaryPhoneNumber,
    @Nullable String secondaryPhoneNumber,
    InstitutionDetails institution,
    ProgramDetails program,
    ClassDetails programClass,
    @Nullable BatchDetails batch) {

  public static StudentBatchResponse from(Student student) {
    var institution = student.getInstitution();
    var program = student.getProgram();
    var programClass = student.getProgramClass();
    StudentBatch batch = student.getBatch();

    return new StudentBatchResponse(
        student.getId(),
        student.getUsn(),
        student.getFirstName(),
        student.getLastName(),
        student.getPrimaryPhoneNumber(),
        student.getSecondaryPhoneNumber(),
        new InstitutionDetails(institution.getId(), institution.getName()),
        new ProgramDetails(program.getId(), program.getName(), program.getAlias()),
        new ClassDetails(programClass.getId(), programClass.getName(), programClass.getAlias()),
        batch == null
            ? null
            : new BatchDetails(
                Objects.requireNonNull(batch.getId()),
                batch.getNumIdx(),
                "Batch-" + batch.getDisplayName(),
                batch.getStatus()));
  }

  public record InstitutionDetails(String id, String name) {}

  public record ProgramDetails(String id, String name, String alias) {}

  public record ClassDetails(String id, String name, String alias) {}

  public record BatchDetails(String id, int numIdx, String batchName, StudentBatch.Status status) {}
}
