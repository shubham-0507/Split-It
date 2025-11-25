package com.shubham.splitIt.repository;

import com.shubham.splitIt.model.DebtUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DebtUserRepository extends JpaRepository<DebtUser, Long> {
}
