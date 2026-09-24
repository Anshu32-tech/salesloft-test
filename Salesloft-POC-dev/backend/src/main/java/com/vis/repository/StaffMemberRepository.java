package com.vis.repository;

import com.vis.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StaffMemberRepository extends JpaRepository<Staff, Long> {

    /**
     * Resolves the staff record backing a login account via the users.staff_id foreign key.
     * Returns empty when the account has no staff record linked to it, rather than guessing
     * from a name or an incidentally matching primary key.
     */
    @Query(value = "SELECT s.* FROM staff_members s " +
                   "JOIN users u ON u.staff_id = s.id " +
                   "WHERE u.username = :username", nativeQuery = true)
    Optional<Staff> findByUsername(@Param("username") String username);
}