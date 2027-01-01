package in.instello.module.fee.dto.BankAndUPiRevisions;

import in.instello.module.fee.entity.BankAndUPiRevisions.Action;
import in.instello.module.fee.entity.BankAndUPiRevisions.ResourceType;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class BankAndUPiRevisionsResponse {

  private BankAndUPiRevisionsResponse() {}

  public record Revision(
      String id,
      ResourceType resourceType,
      String resourceId,
      Action action,
      String actorId,
      Map<String, Object> beforeValues,
      Map<String, Object> afterValues,
      Instant occurredAt) {}

  public record RevisionListResponse(
      List<Revision> items, int page, int size, long totalElements, int totalPages) {}
}
