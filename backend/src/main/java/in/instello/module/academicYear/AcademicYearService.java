package in.instello.module.academicYear;

import static org.apache.logging.log4j.util.Strings.trimToNull;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.common.responses.PageResponse;
import in.instello.module.academicYear.dto.AcademicYearResponse;
import in.instello.module.academicYear.dto.CompleteAcademicYearResponse;
import in.instello.module.academicYear.dto.UpdateAcademicYearRequest;
import in.instello.module.academicYear.dto.UpdateAcademicYearResponse;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AcademicYearService {

  private static final ZoneId CALENDAR_ZONE = ZoneId.of("Asia/Kolkata");
  private static final int MAX_PAGE_SIZE = 100;
  private static final Set<String> SORTABLE_FIELDS =
      Set.of("id", "academicYear", "label", "createdAt");

  private final InstitutionRepository institutionRepository;
  private final AcademicYearRepository academicYearRepository;

  public AcademicYearService(
      InstitutionRepository institutionRepository, AcademicYearRepository academicYearRepository) {
    this.institutionRepository = institutionRepository;
    this.academicYearRepository = academicYearRepository;
  }

  public void initialize(Institution institution) {
    int currentYear = LocalDate.now(CALENDAR_ZONE).getYear();
    institution.setAcademicYear(
        List.of(
            buildAcademicYear(institution, currentYear, AcademicYear.Status.ACTIVE),
            buildAcademicYear(institution, currentYear + 1, AcademicYear.Status.UPCOMING)));
  }

  public PageResponse<AcademicYearResponse> list(
      String institutionIdentifier,
      AcademicYear.@Nullable Status status,
      @Nullable String search,
      Pageable pageable) {
    Institution institution = findInstitution(institutionIdentifier);
    Specification<AcademicYear> filter =
        (root, query, cb) -> cb.equal(root.get("institution"), institution);

    if (status != null) {
      filter = filter.and((root, query, cb) -> cb.equal(root.get("status"), status));
    }

    String term = trimToNull(search);
    if (term != null) {
      String pattern =
          "%"
              + term.toLowerCase(Locale.ROOT)
                  .replace("!", "!!")
                  .replace("%", "!%")
                  .replace("_", "!_")
              + "%";
      filter =
          filter.and(
              (root, query, cb) ->
                  cb.or(
                      cb.like(cb.lower(root.get("label")), pattern, '!'),
                      cb.equal(root.<Integer>get("academicYear").cast(String.class), term)));
    }

    return PageResponse.from(
        academicYearRepository.findAll(filter, pageable).map(AcademicYearResponse::from));
  }

  public AcademicYearResponse get(String institutionIdentifier, String academicYearIdentifier) {
    Institution institution = findInstitution(institutionIdentifier);
    return AcademicYearResponse.from(findAcademicYear(institution, academicYearIdentifier));
  }

  @Transactional
  public UpdateAcademicYearResponse update(
      String institutionIdentifier,
      String academicYearIdentifier,
      UpdateAcademicYearRequest updateAcademicYearRequest) {
    Institution institution = findAndLockInstitution(institutionIdentifier);
    AcademicYear year = findAcademicYear(institution, academicYearIdentifier);

    String label = year.getLabel();
    String requestedLabel = updateAcademicYearRequest.label();
    if (requestedLabel != null) {
      label = requestedLabel.toLowerCase(Locale.ROOT);
      if (!label.equals(year.getLabel())
          && academicYearRepository.existsByInstitutionAndLabelAndIdNot(
              institution, label, year.getId())) {
        throw new ConflictException("label is already used by another academic year");
      }
    }

    LocalDate requestedStartDate = updateAcademicYearRequest.startDate();
    LocalDate requestedEndDate = updateAcademicYearRequest.endDate();
    LocalDate startDate = requestedStartDate == null ? year.getStartDate() : requestedStartDate;
    LocalDate endDate = requestedEndDate == null ? year.getEndDate() : requestedEndDate;
    if (requestedStartDate != null || requestedEndDate != null) {
      validateDates(startDate, endDate);
    }

    year.setLabel(label);
    year.setStartDate(startDate);
    year.setEndDate(endDate);
    academicYearRepository.flush();

    return new UpdateAcademicYearResponse(
        year.getId(),
        year.getLabel(),
        year.getStartDate(),
        year.getEndDate(),
        year.getStatus(),
        year.getUpdatedAt());
  }

  @Transactional
  public CompleteAcademicYearResponse complete(
      String institutionIdentifier, String academicYearIdentifier) {
    Institution institution = findAndLockInstitution(institutionIdentifier);
    String institutionId = institution.getId();

    AcademicYear active = findAcademicYear(institution, academicYearIdentifier);
    if (active.getStatus() != AcademicYear.Status.ACTIVE) {
      throw new ConflictException("Only an active academic year can be completed");
    }

    List<AcademicYear> openYears =
        academicYearRepository.findAllByInstitutionAndStatusIn(
            institution, List.of(AcademicYear.Status.ACTIVE, AcademicYear.Status.UPCOMING));
    if (openYears.size() != 2) {
      throw new ConflictException("Institution must have exactly one active and one upcoming year");
    }
    AcademicYear upcoming =
        openYears.stream()
            .filter(year -> year.getStatus() == AcademicYear.Status.UPCOMING)
            .findFirst()
            .orElseThrow(
                () ->
                    new ConflictException(
                        "Institution must have exactly one active and one upcoming year"));
    if (upcoming.getAcademicYear() != active.getAcademicYear() + 1L) {
      throw new ConflictException("The upcoming academic year must follow the active year");
    }
    validateStoredDateOrder(active);
    validateStoredDateOrder(upcoming);

    int nextYear = Math.addExact(upcoming.getAcademicYear(), 1);
    AcademicYear next = buildAcademicYear(institution, nextYear, AcademicYear.Status.UPCOMING);
    if (academicYearRepository.existsByInstitutionAndAcademicYear(institution, nextYear)
        || academicYearRepository.existsByInstitutionAndLabel(institution, next.getLabel())) {
      throw new ConflictException("The next academic year or its label already exists");
    }

    active.setStatus(AcademicYear.Status.COMPLETED);
    upcoming.setStatus(AcademicYear.Status.ACTIVE);
    academicYearRepository.save(next);

    return new CompleteAcademicYearResponse(
        active.getId(),
        active.getLabel(),
        Integer.toString(active.getAcademicYear()),
        Integer.toString(upcoming.getAcademicYear()),
        Integer.toString(nextYear));
  }

  private static AcademicYear buildAcademicYear(
      Institution institution, int year, AcademicYear.Status status) {
    LocalDate startDate = LocalDate.of(year, 6, 1);
    LocalDate nextStartDate = startDate.plusYears(1);
    String label =
        String.format(
            Locale.ROOT,
            "%s_%d-%02d",
            institution.getSlug().toUpperCase(Locale.ROOT),
            year,
            nextStartDate.getYear() % 100);
    return AcademicYear.builder()
        .institution(institution)
        .academicYear(year)
        .label(label)
        .status(status)
        .startDate(startDate.atStartOfDay(CALENDAR_ZONE).toLocalDate())
        .endDate(nextStartDate.atStartOfDay(CALENDAR_ZONE).toLocalDate())
        .build();
  }

  private static void validateStoredDateOrder(AcademicYear year) {
    LocalDate startDate = year.getStartDate();
    LocalDate endDate = year.getEndDate();
    if (!endDate.isAfter(startDate)) {
      throw new ConflictException("Each academic year's endDate must be after its startDate");
    }
  }

  private static void validateDates(@Nullable LocalDate startDate, @Nullable LocalDate endDate) {
    LocalDate now = LocalDate.now();
    if (startDate == null || !startDate.isAfter(now)) {
      throw new BadRequestException("startDate must be in the future");
    }
    if (endDate == null || !endDate.isAfter(now)) {
      throw new BadRequestException("endDate must be in the future");
    }
    if (!endDate.isAfter(startDate)) {
      throw new BadRequestException("endDate must be after startDate");
    }
  }

  private AcademicYear findAcademicYear(Institution institutionId, String academicYearIdentifier) {
    return academicYearRepository.findByIdentifier(institutionId, academicYearIdentifier).stream()
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException("Academic year not found"));
  }

  public AcademicYear findOrThrow(Institution institution, String academicYearIdentifier) {
    return findAcademicYear(institution, academicYearIdentifier);
  }

  private Institution findInstitution(String institutionidentifier) {
    return institutionRepository
        .findByIdentifier(institutionidentifier)
        .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
  }

  private Institution findAndLockInstitution(String institutionIdentifier) {
    Institution institution = findInstitution(institutionIdentifier);
    return academicYearRepository
        .lockInstitution(institution)
        .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
  }
}
