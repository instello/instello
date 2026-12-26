package in.instello.module.studentBatch;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.common.responses.PageResponse;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.program.Program;
import in.instello.module.program.ProgramService;
import in.instello.module.programClass.ProgramClass;
import in.instello.module.programClass.ProgramClass.BatchDisplaySequence;
import in.instello.module.programClass.ProgramClassRepository;
import in.instello.module.student.Student;
import in.instello.module.student.StudentRepository;
import in.instello.module.studentBatch.dto.*;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentBatchService {
  private static final int CHUNK_SIZE = 200;
  private static final int MAX_ROMAN_INDEX = 3999;
  private final ProgramClassRepository programClassRepository;
  private final StudentBatchRepository studentBatchRepository;
  private final StudentRepository studentRepository;
  private final InstitutionRepository institutionRepository;
  private final ProgramService programService;

  @Transactional
  public EnableResponse enable(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      EnableRequest enableRequest) {
    ProgramClass programClass =
        findProgramClassForBatchUpdate(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);

    if (programClass.isBatchesEnabled()
        || studentBatchRepository.existsByProgramClass(programClass)) {
      throw new ConflictException("Batches already exist for this class");
    }

    int firstIndex = enableRequest.firstBatchNumIdx();
    int batchCount = enableRequest.initialBatchCount();
    long lastIndex = (long) firstIndex + batchCount - 1;
    validateBatchIndex(lastIndex, enableRequest.batchDisplaySequence());

    programClass.setFirstBatchNumIdx(firstIndex);
    programClass.setBatchDisplaySequence(enableRequest.batchDisplaySequence());
    List<StudentBatch> initialBatches =
        studentBatchRepository.saveAllAndFlush(
            IntStream.range(0, batchCount)
                .mapToObj(offset -> new StudentBatch(programClass, firstIndex + offset))
                .toList());
    distributeStudents(programClass, initialBatches, true);
    programClass.setBatchesEnabled(true);

    List<String> batchIds =
        initialBatches.stream().map(batch -> Objects.requireNonNull(batch.getId())).toList();
    return new EnableResponse(batchIds, batchIds.size());
  }

  @Transactional(readOnly = true)
  public PageResponse<BatchResponse> list(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      @Nullable String search,
      StudentBatch.Status status,
      Pageable pageable) {
    ProgramClass programClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);

    if (!programClass.isBatchesEnabled()) {
      throw new ConflictException("Batches are not enabled for this class");
    }

    String term = search == null ? "" : search.strip();
    var orderedPage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
    return PageResponse.from(findBatchSummaries(programClass, term, List.of(status), orderedPage));
  }

  public StudentBatch findBatchForStudentFilter(ProgramClass programClass, String batchIdOrLabel) {
    StudentBatch batch = findBatch(programClass, batchIdOrLabel);
    if (batch.getStatus() == StudentBatch.Status.TOMBSTONE) {
      throw new ResourceNotFoundException("Batch not found");
    }
    return batch;
  }

  private Page<BatchResponse> findBatchSummaries(
      ProgramClass programClass,
      String search,
      List<StudentBatch.Status> statuses,
      Pageable pageable) {
    int searchIndex = findDisplayIndex(programClass, search);
    return studentBatchRepository
        .findClassBatches(programClass, statuses, search, searchIndex, pageable)
        .map(row -> toBatchResponse(row.getBatch(), row.getMemberCount()));
  }

  @Transactional(readOnly = true)
  public BatchResponse show(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String batchIdOrLabel) {
    ProgramClass programClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    StudentBatch batch = findBatch(programClass, batchIdOrLabel);

    return toBatchResponse(batch);
  }

  @Transactional
  public UpdateDisplaySequenceResponse updateDisplaySequence(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      UpdateDisplaySequenceRequest updateDisplaySequenceRequest) {
    ProgramClass programClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);

    BatchDisplaySequence displaySequence = updateDisplaySequenceRequest.displaySequence();
    var classDetails =
        new UpdateDisplaySequenceResponse.ClassDetails(
            programClass.getId(), programClass.getName(), programClass.getAlias());
    if (displaySequence == programClass.getBatchDisplaySequence()) {
      return new UpdateDisplaySequenceResponse(0, classDetails, displaySequence);
    }

    if (displaySequence == BatchDisplaySequence.ROMAN
        && (nextBatchIndex(programClass) > MAX_ROMAN_INDEX
            || studentBatchRepository.existsByProgramClassAndNumIdxGreaterThan(
                programClass, MAX_ROMAN_INDEX))) {
      throw new ConflictException(
          "Existing and next batch indexes must fit the Roman range 1 to 3999");
    }

    programClass.setBatchDisplaySequence(displaySequence);
    return new UpdateDisplaySequenceResponse(
        studentBatchRepository.countByProgramClass(programClass), classDetails, displaySequence);
  }

  @Transactional
  public BatchResponse create(
      String institutionIdOrSlug, String programIdOrAlias, String programClassIdOrAlias) {
    ProgramClass programClass =
        findProgramClassForBatchUpdate(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    if (!programClass.isBatchesEnabled()) {
      throw new ConflictException("Batches are not enabled for this class");
    }

    long nextIndex = nextBatchIndex(programClass);
    validateBatchIndex(nextIndex, programClass.getBatchDisplaySequence());

    StudentBatch batch =
        studentBatchRepository.save(new StudentBatch(programClass, (int) nextIndex));
    return toBatchResponse(batch, 0);
  }

  @Transactional
  public AssignStudentsResponse assignStudent(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String batchIdOrLabel,
      AssignStudentsRequest assignStudentsRequest) {
    ProgramClass programClass =
        findProgramClassForBatchUpdate(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    if (!programClass.isBatchesEnabled()) {
      throw new ConflictException("Batches are not enabled for this class");
    }
    StudentBatch batch = findBatch(programClass, batchIdOrLabel);
    if (batch.getStatus() != StudentBatch.Status.ACTIVE) {
      throw new ConflictException("Students can only be assigned to an active batch");
    }

    Set<Student> selectedStudents =
        findSelectedStudents(programClass, assignStudentsRequest.studentIdsOrUsns());
    for (Student student : selectedStudents) {
      if (student.getBatch() != null) {
        throw new ConflictException("Student already belongs to a batch: " + student.getUsn());
      }
    }
    selectedStudents.forEach(student -> student.setBatch(batch));
    studentRepository.flush();
    return new AssignStudentsResponse(selectedStudents.size(), toBatchResponse(batch));
  }

  @Transactional
  public List<BatchResponse> equalize(
      String institutionIdOrSlug, String programIdOrAlias, String programClassIdOrAlias) {
    ProgramClass programClass =
        findProgramClassForBatchUpdate(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    if (!programClass.isBatchesEnabled()) {
      throw new ConflictException("Batches are not enabled for this class");
    }

    List<StudentBatch> activeBatches =
        studentBatchRepository.findBatchesByStatus(programClass, StudentBatch.Status.ACTIVE);
    if (activeBatches.isEmpty()) {
      throw new ConflictException("The class has no active batches to equalize");
    }

    distributeStudents(programClass, activeBatches, false);
    return findBatchSummaries(
            programClass, "", List.of(StudentBatch.Status.ACTIVE), Pageable.unpaged())
        .getContent();
  }

  @Transactional
  public BatchResponse updateStatus(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String batchIdOrLabel,
      UpdateBatchStatusRequest updateBatchStatusRequest) {
    ProgramClass programClass =
        findProgramClassForBatchUpdate(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    StudentBatch batch = findBatch(programClass, batchIdOrLabel);
    StudentBatch.Status requestedStatus = updateBatchStatusRequest.status();
    if (batch.getStatus() == requestedStatus) {
      return toBatchResponse(batch);
    }
    if (batch.getStatus() == StudentBatch.Status.TOMBSTONE) {
      throw new ConflictException("A tombstoned batch cannot change status");
    }
    if (requestedStatus == StudentBatch.Status.TOMBSTONE) {
      tombstoneEmptyBatch(programClass, batch);
      return toBatchResponse(batch, 0);
    }

    batch.changeStatus(requestedStatus);
    return toBatchResponse(batch);
  }

  @Transactional
  public DeleteBatchResponse delete(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String batchIdOrLabel) {
    ProgramClass programClass =
        findProgramClassForBatchUpdate(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    StudentBatch batch = findBatch(programClass, batchIdOrLabel);
    tombstoneEmptyBatch(programClass, batch);
    return new DeleteBatchResponse(
        Objects.requireNonNull(batch.getId()),
        batch.getNumIdx(),
        "Batch-" + batch.getDisplayName());
  }

  private void tombstoneEmptyBatch(ProgramClass programClass, StudentBatch batch) {
    if (studentRepository.countByBatch(batch) > 0) {
      throw new ConflictException("Move all assigned students before deleting the batch");
    }

    if (batch.getStatus() != StudentBatch.Status.TOMBSTONE) {
      batch.changeStatus(StudentBatch.Status.TOMBSTONE);
      studentBatchRepository.flush();
      renumberBatches(
          studentBatchRepository.findCurrentBatches(programClass, StudentBatch.Status.TOMBSTONE),
          programClass.getFirstBatchNumIdx());
    }
  }

  private long nextBatchIndex(ProgramClass programClass) {
    return Math.max(
        programClass.getFirstBatchNumIdx(),
        (long)
                studentBatchRepository.findHighestBatchIndex(
                    programClass, StudentBatch.Status.TOMBSTONE)
            + 1);
  }

  private BatchResponse toBatchResponse(StudentBatch batch) {
    return toBatchResponse(batch, Math.toIntExact(studentRepository.countByBatch(batch)));
  }

  private static BatchResponse toBatchResponse(StudentBatch batch, int memberCount) {
    return new BatchResponse(
        Objects.requireNonNull(batch.getId()),
        batch.getNumIdx(),
        "Batch-" + batch.getDisplayName(),
        memberCount,
        batch.getStatus(),
        batch.getProgramClass().getBatchDisplaySequence());
  }

  private ProgramClass findProgramClassForBatchUpdate(
      String institutionIdOrSlug, String programIdOrAlias, String programClassIdOrAlias) {
    ProgramClass programClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    return lockProgramClass(programClass.getId());
  }

  private ProgramClass findProgramClass(
      String institutionIdOrSlug, String programIdOrAlias, String programClassIdOrAlias) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    return findProgramClass(institution, program, programClassIdOrAlias);
  }

  private ProgramClass findProgramClass(
      Institution institution, Program program, String programClassIdOrAlias) {
    return programClassRepository
        .findByIdOrAliasInInstitution(
            programClassIdOrAlias, programClassIdOrAlias, institution, program)
        .orElseThrow(() -> new ResourceNotFoundException("Class not found"));
  }

  private Institution findInstitution(String institutionIdOrSlug) {
    return institutionRepository
        .findByIdentifier(institutionIdOrSlug)
        .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
  }

  private int findDisplayIndex(ProgramClass programClass, String search) {
    return displayIndex(unprefixedLabel(search), programClass.getBatchDisplaySequence());
  }

  public int renumberBatches(List<StudentBatch> batches, int firstIndex) {
    int renumberedCount = 0;
    // Process downward moves from the front and upward moves from the back to free each slot.
    for (int position = 0; position < batches.size(); position++) {
      StudentBatch batch = batches.get(position);
      int target = firstIndex + position;
      if (target < batch.getNumIdx()) {
        batch.renumber(target);
        studentBatchRepository.flush();
        renumberedCount++;
      }
    }
    for (int position = batches.size() - 1; position >= 0; position--) {
      StudentBatch batch = batches.get(position);
      int target = firstIndex + position;
      if (target > batch.getNumIdx()) {
        batch.renumber(target);
        studentBatchRepository.flush();
        renumberedCount++;
      }
    }
    return renumberedCount;
  }

  public Set<Student> findSelectedStudents(
      ProgramClass programClass, List<String> studentIdsOrUsns) {
    List<String> identifiers = studentIdsOrUsns.stream().map(String::strip).toList();
    List<String> usns = identifiers.stream().map(value -> value.toLowerCase(Locale.ROOT)).toList();
    List<Student> candidates =
        studentRepository.findSelectedStudentsForUpdate(
            programClass,
            programClass.getInstitution(),
            programClass.getProgram(),
            identifiers,
            usns);
    Map<String, Student> byId =
        candidates.stream().collect(Collectors.toMap(Student::getId, Function.identity()));
    Map<String, List<Student>> byUsn =
        candidates.stream()
            .collect(Collectors.groupingBy(student -> student.getUsn().toLowerCase(Locale.ROOT)));

    Set<Student> selected = new LinkedHashSet<>();
    for (String identifier : identifiers) {
      Student student = byId.get(identifier);
      if (student == null) {
        List<Student> matches = byUsn.getOrDefault(identifier.toLowerCase(Locale.ROOT), List.of());
        if (matches.size() != 1) {
          throw new BadRequestException(
              "Student identifier does not match exactly one student in this class: " + identifier);
        }
        student = matches.getFirst();
      }
      if (!selected.add(student)) {
        throw new BadRequestException(
            "The same student was selected more than once: " + identifier);
      }
    }
    return selected;
  }

  public void validateBatchIndex(long numIdx, BatchDisplaySequence displaySequence) {
    if (numIdx > Integer.MAX_VALUE
        || (displaySequence == BatchDisplaySequence.ROMAN && numIdx > MAX_ROMAN_INDEX)) {
      throw new ConflictException("The requested batch indexes exceed the supported range");
    }
  }

  public StudentBatch findActiveDestinationBatch(ProgramClass targetClass, String batchIdOrLabel) {
    if (batchIdOrLabel.isBlank()) {
      throw new BadRequestException("Destination batch must not be blank");
    }
    if (!targetClass.isBatchesEnabled()) {
      throw new ConflictException("Batches are not enabled for the destination class");
    }
    StudentBatch batch = findBatch(targetClass, batchIdOrLabel);
    if (batch.getStatus() != StudentBatch.Status.ACTIVE) {
      throw new ConflictException("Students can only move to an active batch");
    }
    return batch;
  }

  private StudentBatch findBatch(ProgramClass programClass, String batchIdOrLabel) {
    String term = batchIdOrLabel.strip();
    int numericIndex = displayIndex(term, BatchDisplaySequence.NUMBERING);
    int index =
        numericIndex > 0
            ? numericIndex
            : displayIndex(unprefixedLabel(term), programClass.getBatchDisplaySequence());
    return studentBatchRepository
        .findByProgramClassAndId(programClass, term)
        .or(
            () ->
                studentBatchRepository.findCurrentBatchByIndex(
                    programClass, index, StudentBatch.Status.TOMBSTONE))
        .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
  }

  public ProgramClass lockProgramClass(String classId) {
    return programClassRepository
        .findForBatchUpdate(classId)
        .orElseThrow(() -> new ResourceNotFoundException("Class not found"));
  }

  private static String unprefixedLabel(String term) {
    String value = term.toUpperCase(Locale.ROOT);
    return value.startsWith("BATCH-") ? value.substring("BATCH-".length()) : value;
  }

  private static int displayIndex(String label, BatchDisplaySequence sequence) {
    long index =
        switch (sequence) {
          case NUMBERING -> label.matches("[1-9][0-9]{0,9}") ? Long.parseLong(label) : 0;
          case ALPHABETICAL -> alphabeticalIndex(label);
          case ROMAN -> romanIndex(label);
        };
    return index <= Integer.MAX_VALUE ? (int) index : 0;
  }

  private static long alphabeticalIndex(String label) {
    if (!label.matches("[A-Z]{1,7}")) {
      return 0;
    }
    long index = 0;
    for (int position = 0; position < label.length(); position++) {
      index = index * 26 + label.charAt(position) - 'A' + 1;
    }
    return index;
  }

  private static int romanIndex(String label) {
    if (!label.matches("M{0,3}(CM|CD|D?C{0,3})(XC|XL|L?X{0,3})(IX|IV|V?I{0,3})")) {
      return 0;
    }
    int index = 0;
    int previous = 0;
    for (int position = label.length() - 1; position >= 0; position--) {
      int value =
          switch (label.charAt(position)) {
            case 'M' -> 1000;
            case 'D' -> 500;
            case 'C' -> 100;
            case 'L' -> 50;
            case 'X' -> 10;
            case 'V' -> 5;
            default -> 1;
          };
      index += value < previous ? -value : value;
      previous = value;
    }
    return index;
  }

  private void distributeStudents(
      ProgramClass programClass, List<StudentBatch> targetBatches, boolean unassignedOnly) {
    Institution institution = programClass.getInstitution();
    Program program = programClass.getProgram();
    long studentCount =
        studentRepository.countStudentsForDistribution(
            programClass, institution, program, unassignedOnly);
    if (studentCount == 0) {
      return;
    }

    int batchCount = targetBatches.size();
    long baseSize = studentCount / batchCount;
    long extraBatches = studentCount % batchCount;
    var page = PageRequest.of(0, CHUNK_SIZE);
    int batchIndex = 0;
    long spotsRemaining = baseSize + (extraBatches > 0 ? 1 : 0);
    long assigned = 0;
    String lastUsn = "";
    String lastId = "";
    List<Student> students;
    do {
      students =
          studentRepository.findStudentsForDistribution(
              programClass,
              institution,
              program,
              unassignedOnly,
              assigned == 0,
              lastUsn,
              lastId,
              page);
      if (students.size() > studentCount - assigned) {
        throw new ConflictException("The class roster changed during batch distribution");
      }

      for (Student student : students) {
        student.setBatch(targetBatches.get(batchIndex));
        spotsRemaining--;
        if (spotsRemaining == 0) {
          batchIndex++;
          spotsRemaining = baseSize + (batchIndex < extraBatches ? 1 : 0);
        }
      }
      if (!students.isEmpty()) {
        Student lastStudent = students.getLast();
        lastUsn = lastStudent.getUsn();
        lastId = lastStudent.getId();
      }
      assigned += students.size();
      studentRepository.flush();
    } while (students.size() == CHUNK_SIZE);

    if (assigned != studentCount) {
      throw new ConflictException("The class roster changed during batch distribution");
    }
  }
}
