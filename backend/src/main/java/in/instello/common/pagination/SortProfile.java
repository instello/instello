package in.instello.common.pagination;

import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;

@Getter
@RequiredArgsConstructor
public enum SortProfile {
  PROGRAM(Map.of("name", "name", "alias", "alias"), Sort.by("name")),

  FIELD_GROUP(Map.of("displayOrder", "displayOrder"), Sort.by("displayOrder", "id")),

  STUDENT(Map.of("usn", "usn"), Sort.by("usn")),

  ACADEMIC_YEAR(Map.of("createdAt", "createdAt"), Sort.by("createdAt")),

  PROGRAM_SUBJECT(
      Map.of(
          "name", "subject.name",
          "alias", "subject.alias",
          "code", "subject.code",
          "createdAt", "createdAt"),
      Sort.by("subject.name")),

  SUBJECT_TYPE(Map.of("name", "name", "createdAt", "createdAt"), Sort.by("name"));

  private final Map<String, String> properties;
  private final Sort defaultSort;
}
