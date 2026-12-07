package in.instello.module.subjectBatch;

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
import in.instello.module.programClass.ProgramClassService;
import in.instello.module.student.Student;
import in.instello.module.student.StudentRepository;
import in.instello.module.subjectBatch.dto.*;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubjectBatchService {
  private static final int CHUNK_SIZE = 200;
  private static final int MAX_ROMAN_INDEX = 3999;
  private final ProgramClassRepository programClassRepository;
  private final StudentBatchRepository studentBatchRepository;
  private final StudentRepository studentRepository;
  private final InstitutionRepository institutionRepository;
  private final ProgramService programService;
  private final ProgramClassService programClassService;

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
      Pageable pageable) {
    ProgramClass programClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);

    if (!programClass.isBatchesEnabled()) {
      throw new ConflictException("Batches are not enabled for this class");
    }

    String term = search == null ? "" : search.strip();
    var orderedPage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
    int searchIndex = displayIndex(unprefixedLabel(term), programClass.getBatchDisplaySequence());
    var page =
        studentBatchRepository.findClassBatches(
            programClass, StudentBatch.Status.TOMBSTONE, term, searchIndex, orderedPage);

    return PageResponse.from(
        page.map(row -> toBatchResponse(row.getBatch(), row.getMemberCount())));
  }

  @Transactional(readOnly = true)
  public BatchResponse show(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String batchIdOrLabel) {
    ProgramClass programClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    StudentBatch batch = findBatch(programClass, batchIdOrLabel, true);

    return toBatchResponse(batch);
  }

  @Transactional(readOnly = true)
  public PageResponse<StudentBatchResponse> listAssignedStudents(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String batchIdOrLabel,
      Pageable pageable) {
    ProgramClass programClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    StudentBatch batch = findBatch(programClass, batchIdOrLabel, false);
    if (batch.getStatus() == StudentBatch.Status.TOMBSTONE) {
      throw new ResourceNotFoundException("Batch not found");
    }

    return PageResponse.from(
        studentRepository
            .findAssignedStudents(
                programClass,
                programClass.getInstitution(),
                programClass.getProgram(),
                batch,
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()))
            .map(StudentBatchResponse::from));
  }

  @Transactional(readOnly = true)
  public PageResponse<StudentBatchResponse> listUnassignedStudents(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      Pageable pageable) {
    ProgramClass programClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    return PageResponse.from(
        studentRepository
            .findUnassignedStudents(
                programClass,
                programClass.getInstitution(),
                programClass.getProgram(),
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()))
            .map(StudentBatchResponse::from));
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
    StudentBatch batch = findBatch(programClass, batchIdOrLabel, true);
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
  public List<MoveStudentsResponse> move(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String sourceClassIdOrAlias,
      String sourceBatchIdOrLabel,
      MoveStudentsRequest moveStudentsRequest) {
    ProgramClass sourceClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, sourceClassIdOrAlias);
    ProgramClass targetClass =
        programClassService.findOrThrow(
            sourceClass.getInstitution(),
            sourceClass.getProgram(),
            moveStudentsRequest.targetClassIdOrAlias().strip());
    Stream.of(sourceClass.getId(), targetClass.getId())
        .distinct()
        .sorted()
        .forEach(this::lockProgramClass);

    if (!sourceClass.isBatchesEnabled() || !targetClass.isBatchesEnabled()) {
      throw new ConflictException("Batches must be enabled for both classes");
    }
    StudentBatch sourceBatch = findBatch(sourceClass, sourceBatchIdOrLabel, true);
    StudentBatch targetBatch =
        findBatch(targetClass, moveStudentsRequest.targetBatchIdOrLabel(), true);
    if (sourceBatch.getStatus() == StudentBatch.Status.TOMBSTONE) {
      throw new ResourceNotFoundException("Source batch not found");
    }
    if (targetBatch.getStatus() != StudentBatch.Status.ACTIVE) {
      throw new ConflictException("Students can only move to an active batch");
    }

    String sourceBatchId = Objects.requireNonNull(sourceBatch.getId());
    if (sourceBatchId.equals(targetBatch.getId())) {
      throw new BadRequestException("Source and destination batches must be different");
    }

    Set<Student> selectedStudents =
        findSelectedStudents(sourceClass, moveStudentsRequest.studentIdsOrUsns());
    for (Student student : selectedStudents) {
      StudentBatch currentBatch = student.getBatch();
      if (currentBatch == null || !sourceBatchId.equals(currentBatch.getId())) {
        throw new BadRequestException(
            "Student does not belong to the source batch: " + student.getUsn());
      }
    }

    for (Student student : selectedStudents) {
      student.setProgramClass(targetClass);
      student.setBatch(targetBatch);
    }
    studentRepository.flush();

    String sourceBatchName = "Batch-" + sourceBatch.getDisplayName();
    String destinationBatchId = Objects.requireNonNull(targetBatch.getId());
    String destinationBatchName = "Batch-" + targetBatch.getDisplayName();
    return selectedStudents.stream()
        .map(
            student ->
                new MoveStudentsResponse(
                    student.getId(),
                    student.getUsn(),
                    sourceBatchId,
                    sourceBatchName,
                    destinationBatchId,
                    destinationBatchName,
                    sourceClass.getId(),
                    sourceClass.getName(),
                    targetClass.getId(),
                    targetClass.getName()))
        .toList();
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
    return studentBatchRepository
        .findClassBatches(programClass, StudentBatch.Status.TOMBSTONE, "", 0, Pageable.unpaged())
        .stream()
        .filter(row -> row.getBatch().getStatus() == StudentBatch.Status.ACTIVE)
        .map(row -> toBatchResponse(row.getBatch(), row.getMemberCount()))
        .toList();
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
    StudentBatch batch = findBatch(programClass, batchIdOrLabel, true);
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
    StudentBatch batch = findBatch(programClass, batchIdOrLabel, true);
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
      compactBatchIndexes(programClass);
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

  private void compactBatchIndexes(ProgramClass programClass) {
    int nextIndex = programClass.getFirstBatchNumIdx();
    for (StudentBatch batch :
        studentBatchRepository.findCurrentBatches(programClass, StudentBatch.Status.TOMBSTONE)) {
      if (batch.getNumIdx() != nextIndex) {
        batch.renumber(nextIndex);
        // Update in index order so each slot is free before the next batch moves into it.
        studentBatchRepository.flush();
      }
      nextIndex++;
    }
  }

  private Set<Student> findSelectedStudents(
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

  private static void validateBatchIndex(long numIdx, BatchDisplaySequence displaySequence) {
    if (numIdx > Integer.MAX_VALUE
        || (displaySequence == BatchDisplaySequence.ROMAN && numIdx > MAX_ROMAN_INDEX)) {
      throw new ConflictException("The requested batch indexes exceed the supported range");
    }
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

  private StudentBatch findBatch(
      ProgramClass programClass, String batchIdOrLabel, boolean allowNumericIndex) {
    String term = batchIdOrLabel.strip();
    int numericIndex = allowNumericIndex ? displayIndex(term, BatchDisplaySequence.NUMBERING) : 0;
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

  private ProgramClass findProgramClassForBatchUpdate(
      String institutionIdOrSlug, String programIdOrAlias, String programClassIdOrAlias) {
    ProgramClass programClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    return lockProgramClass(programClass.getId());
  }

  private ProgramClass lockProgramClass(String classId) {
    return programClassRepository
        .findForBatchUpdate(classId)
        .orElseThrow(() -> new ResourceNotFoundException("Class not found"));
  }

  private ProgramClass findProgramClass(
      String institutionIdOrSlug, String programIdOrAlias, String programClassIdOrAlias) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    return programClassService.findOrThrow(institution, program, programClassIdOrAlias);
  }

  private Institution findInstitution(String institutionIdOrSlug) {
    return institutionRepository
        .findByIdOrSlug(institutionIdOrSlug, institutionIdOrSlug)
        .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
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
