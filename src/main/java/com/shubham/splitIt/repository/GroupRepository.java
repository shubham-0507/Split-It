package com.shubham.splitIt.repository;

import com.shubham.splitIt.model.group.SplitItGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GroupRepository extends JpaRepository<SplitItGroup, Long> {
}
