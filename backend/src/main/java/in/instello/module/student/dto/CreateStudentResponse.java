package in.instello.module.student.dto;

public record CreateStudentResponse(
    String id, String usn, String firstName, String lastName, boolean active) {}
