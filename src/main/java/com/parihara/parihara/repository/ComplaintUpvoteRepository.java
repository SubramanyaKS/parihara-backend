package com.parihara.parihara.repository;

import com.parihara.parihara.model.ComplaintUpvote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ComplaintUpvoteRepository extends JpaRepository<ComplaintUpvote, UUID> {

    Optional<ComplaintUpvote> findByComplaint_ComplaintIdAndUser_UserId(UUID complaintId, UUID userId);
}
