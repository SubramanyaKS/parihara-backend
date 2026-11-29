package com.parihara.parihara.repository;

import com.parihara.parihara.model.ComplaintUpvote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface ComplaintUpvoteRepository extends JpaRepository<ComplaintUpvote, UUID> {

    Optional<ComplaintUpvote> findByComplaint_ComplaintIdAndUser_UserId(UUID complaintId, UUID userId);

    boolean existsByComplaint_ComplaintIdAndUser_UserId(UUID complaintId, UUID userId);

    @Query("SELECT u.complaint.complaintId FROM ComplaintUpvote u WHERE u.user.userId = :userId AND u.complaint.complaintId IN :complaintIds")
    Set<UUID> findUpvotedComplaintIds(@Param("userId") UUID userId, @Param("complaintIds") Collection<UUID> complaintIds);
}
