package in.instello.module.program;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.common.responses.PageResponse;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.program.dto.CreateProgramRequest;
import in.instello.module.program.dto.CreateProgramResponse;
import in.instello.module.program.dto.ProgramAliasAvailabilityRequest;
import in.instello.module.program.dto.ProgramAliasAvailabilityResponse;
import in.instello.module.program.dto.ProgramArchiveResponse;
import in.instello.module.program.dto.ProgramResponse;
import in.instello.module.program.dto.UpdateProgramAliasRequest;
import in.instello.module.program.dto.UpdateProgramNameRequest;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgramService {

  private final InstitutionRepository institutionRepository;
  private final ProgramRepository programRepository;

  public ProgramService(
      InstitutionRepository institutionRepository, ProgramRepository programRepository) {
    this.institutionRepository = institutionRepository;
    this.programRepository = programRepository;
  }

  public CreateProgramResponse create(
      CreateProgramRequest createProgramRequest, String institutionIdOrSlug) {

    Institution institution = findInstitution(institutionIdOrSlug);

    String alias = findAliasAvailabilityOrThrow(institutionIdOrSlug, createProgramRequest.alias());

    Program newProgram =
        programRepository.save(
            Program.builder()
                .institution(institution)
                .name(createProgramRequest.name())
                .alias(alias)
                .build());
    return CreateProgramResponse.fromProgram(newProgram);
  }

  @Transactional(readOnly = true)
  public PageResponse<ProgramResponse> listByScope(
      String institutionIdOrSlug, Boolean archived, @Nullable String search, Pageable pageable) {
    Institution institution = findInstitution(institutionIdOrSlug);

    Specification<Program> specification =
        (root, query, cb) -> {
          List<Predicate> predicates = new ArrayList<>();
          predicates.add(
              cb.and(
                  cb.equal(root.get("institution"), institution),
                  cb.equal(root.get("archive"), archived)));

          String term = trimToNull(search);
          if (term != null) {
            String pattern = "%" + term.toLowerCase(Locale.ROOT) + "%";
            predicates.add(
                cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("alias")), pattern)));
          }
          return cb.and(predicates.toArray(Predicate[]::new));
        };

    Page<ProgramResponse> page =
        programRepository.findAll(specification, pageable).map(ProgramResponse::from);

    return PageResponse.from(page);
  }

  public ProgramAliasAvailabilityResponse checkAlias(
      String institution, ProgramAliasAvailabilityRequest programAliasAvailabilityRequest) {
    findOrThrow(institution, programAliasAvailabilityRequest.alias());

    return new ProgramAliasAvailabilityResponse(
        !programRepository.existsByAlias(programAliasAvailabilityRequest.alias().strip()));
  }

  public ProgramResponse show(String institutionIdOrSlug, String programIdOrAlias) {
    Program program = findOrThrow(institutionIdOrSlug, programIdOrAlias);

    return ProgramResponse.from(program);
  }

  public ProgramResponse update(
      UpdateProgramNameRequest updateProgramNameRequest,
      String institutionIdOrSlug,
      String programIdOrAlias) {

    Program program = findOrThrow(institutionIdOrSlug, programIdOrAlias);

    program.setName(updateProgramNameRequest.name().strip());
    programRepository.save(program);

    return ProgramResponse.from(program);
  }

  public ProgramResponse updateAlias(
      UpdateProgramAliasRequest updateProgramAliasRequest,
      String institutionIdOrSlug,
      String programIdOrAlias) {

    Program program = findOrThrow(institutionIdOrSlug, programIdOrAlias);

    String alias =
        findAliasAvailabilityOrThrow(institutionIdOrSlug, updateProgramAliasRequest.alias());

    program.setAlias(alias);

    programRepository.save(program);

    return ProgramResponse.from(program);
  }

  public ProgramArchiveResponse archive(String institutionIdOrSlug, String programIdOrAlias) {

    Program program = findOrThrow(institutionIdOrSlug, programIdOrAlias);

    if (program.isArchive()) {
      throw new BadRequestException("Program archived already");
    }

    program.setArchive(true);
    programRepository.save(program);

    return ProgramArchiveResponse.from(program);
  }

  public ProgramArchiveResponse unarchive(String institutionIdOrSlug, String programIdOrAlias) {

    Program program = findOrThrow(institutionIdOrSlug, programIdOrAlias);

    if (!program.isArchive()) {
      throw new BadRequestException("Program is not archived");
    }

    program.setArchive(false);
    programRepository.save(program);

    return ProgramArchiveResponse.from(program);
  }

  public Program findOrThrow(String institutionIdOrSlug, String programIdOrAlias) {
    Institution institution = findInstitution(institutionIdOrSlug);

    return programRepository
        .findByIdOrAliasAndInstitution(programIdOrAlias, programIdOrAlias, institution)
        .orElseThrow(() -> new ResourceNotFoundException("Program not found"));
  }

  // private methods starts here

  private Institution findInstitution(String institution) {
    return institutionRepository
        .findByIdOrSlug(institution, institution)
        .orElseThrow(() -> new ResourceNotFoundException("InstitutionId not found"));
  }

  private @Nullable Program find(String institutionIdOrSlug, String programIdOrAlias) {
    Institution institution = findInstitution(institutionIdOrSlug);
    return programRepository
        .findByIdOrAliasAndInstitution(programIdOrAlias, programIdOrAlias, institution)
        .orElse(null);
  }

  private String findAliasAvailabilityOrThrow(String institution, String alias) {
    Program program = find(institution, alias);
    if (program != null) throw new ConflictException("Alias exists already");
    return alias;
  }

  private static @Nullable String trimToNull(@Nullable String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }
}
