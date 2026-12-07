package in.instello.module.subjectBatch;

import in.instello.module.programClass.ProgramClass;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentBatchRepository extends JpaRepository<StudentBatch, String> {
  boolean existsByProgramClass(ProgramClass programClass);

  Optional<StudentBatch> findByProgramClassAndId(ProgramClass programClass, String id);

  @Query(
      """
      select batch from StudentBatch batch
      where batch.programClass = :programClass and batch.numIdx = :numIdx
        and batch.status <> :excludedStatus
      """)
  Optional<StudentBatch> findCurrentBatchByIndex(
      @Param("programClass") ProgramClass programClass,
      @Param("numIdx") int numIdx,
      @Param("excludedStatus") StudentBatch.Status excludedStatus);

  boolean existsByProgramClassAndNumIdxGreaterThan(ProgramClass programClass, int numIdx);

  long countByProgramClass(ProgramClass programClass);

  @Query(
      """
      select batch from StudentBatch batch
      where batch.programClass = :programClass and batch.status = :status
      order by batch.numIdx asc
      """)
  List<StudentBatch> findBatchesByStatus(
      @Param("programClass") ProgramClass programClass,
      @Param("status") StudentBatch.Status status);

  @Query(
      """
      select batch from StudentBatch batch
      where batch.programClass = :programClass and batch.status <> :excludedStatus
      order by batch.numIdx asc
      """)
  List<StudentBatch> findCurrentBatches(
      @Param("programClass") ProgramClass programClass,
      @Param("excludedStatus") StudentBatch.Status excludedStatus);

  @Query(
      """
      select coalesce(max(batch.numIdx), 0)
      from StudentBatch batch
      where batch.programClass = :programClass and batch.status <> :excludedStatus
      """)
  int findHighestBatchIndex(
      @Param("programClass") ProgramClass programClass,
      @Param("excludedStatus") StudentBatch.Status excludedStatus);

  @Query(
      value =
          """
          select batch as batch, size(batch.students) as memberCount
          from StudentBatch batch
          where batch.programClass = :programClass and batch.status <> :excludedStatus
            and (:search = '' or batch.id = :search or batch.numIdx = :searchIndex)
          order by batch.numIdx asc
          """,
      countQuery =
          """
          select count(batch)
          from StudentBatch batch
          where batch.programClass = :programClass and batch.status <> :excludedStatus
            and (:search = '' or batch.id = :search or batch.numIdx = :searchIndex)
          """)
  Page<BatchListRow> findClassBatches(
      @Param("programClass") ProgramClass programClass,
      @Param("excludedStatus") StudentBatch.Status excludedStatus,
      @Param("search") String search,
      @Param("searchIndex") int searchIndex,
      Pageable pageable);

  interface BatchListRow {
    StudentBatch getBatch();

    int getMemberCount();
  }
}
