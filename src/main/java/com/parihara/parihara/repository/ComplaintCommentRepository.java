package com.parihara.parihara.repository;

import com.parihara.parihara.model.ComplaintComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ComplaintCommentRepository extends JpaRepository<ComplaintComment, UUID> {
    List<ComplaintComment> findByComplaint_ComplaintIdOrderByCreatedAtAsc(UUID complaintId);
}
