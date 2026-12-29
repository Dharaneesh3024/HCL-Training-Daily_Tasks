package com.dharan.booksapi.repository;

import com.dharan.booksapi.model.Loan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanRepository extends JpaRepository<Loan, Integer> {

    boolean existsByIdAndMemberId(Integer id, Integer memberId);

    long countByMemberIdAndReturnedOnIsNull(Integer memberId);

    @Query("select l from Loan l join fetch l.book where l.member.id = :memberId order by l.id")
    List<Loan> findByMemberWithBook(@Param("memberId") Integer memberId);
}
