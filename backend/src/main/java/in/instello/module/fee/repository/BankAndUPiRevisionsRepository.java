package in.instello.module.fee.repository;

import in.instello.module.fee.entity.BankAndUPiRevisions;
import in.instello.module.fee.entity.BankAndUPiRevisions.ResourceType;
import in.instello.module.institution.entity.Institution;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BankAndUPiRevisionsRepository extends JpaRepository<BankAndUPiRevisions, String> {

  @Query(
      """
      select revision from BankAndUPiRevisions revision
      where revision.institution = :institution
        and revision.resourceType = coalesce(:resourceType, revision.resourceType)
        and revision.resourceId = coalesce(:resourceId, revision.resourceId)
        and revision.actor.id = coalesce(:actorId, revision.actor.id)
      order by revision.occurredAt desc, revision.id desc
      """)
  Page<BankAndUPiRevisions> search(
      @Param("institution") Institution institution,
      @Param("resourceType") @Nullable ResourceType resourceType,
      @Param("resourceId") @Nullable String resourceId,
      @Param("actorId") @Nullable String actorId,
      Pageable pageable);
}
