package com.parihara.parihara.repository;

import com.parihara.parihara.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint,String> {
    List<Complaint> findByUserId(String userId);
}
