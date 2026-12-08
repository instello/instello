package in.instello.module.student.dto;

import in.instello.module.student.Student;

public record StudentActivationResponse(
    String id, String usn, String firstName, String lastName, boolean active) {

  public static StudentActivationResponse from(Student student) {
    return new StudentActivationResponse(
        student.getId(),
        student.getUsn(),
        student.getFirstName(),
        student.getLastName(),
        student.isActive());
  }
}
