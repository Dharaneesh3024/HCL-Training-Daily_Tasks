package com.dharan.booksapi.service;

import com.dharan.booksapi.dto.LoanResponse;
import com.dharan.booksapi.mapper.BookMapper;
import com.dharan.booksapi.model.Book;
import com.dharan.booksapi.model.Loan;
import com.dharan.booksapi.model.Member;
import com.dharan.booksapi.repository.BookRepository;
import com.dharan.booksapi.repository.LoanRepository;
import com.dharan.booksapi.repository.MemberRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class LoanService {

    private final LoanRepository loans;
    private final BookRepository books;
    private final MemberRepository members;

    public LoanService(LoanRepository loans, BookRepository books, MemberRepository members) {
        this.loans = loans;
        this.books = books;
        this.members = members;
    }

    public List<LoanResponse> byMember(int memberId) {
        requireMember(memberId);
        return loans.findByMemberWithBook(memberId).stream().map(BookMapper::toLoanResponse).toList();
    }

    public LoanResponse get(int id) {
        return BookMapper.toLoanResponse(findLoan(id));
    }

    @Transactional
    public LoanResponse borrow(int memberId, int bookId) {
        Member member = requireMember(memberId);
        Book book = books.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No book with id " + bookId));
        if (book.getCopiesAvailable() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No copies of book " + bookId + " are available");
        }
        book.setCopiesAvailable(book.getCopiesAvailable() - 1);
        books.saveAndFlush(book);
        Loan loan = loans.saveAndFlush(new Loan(book, member, LocalDate.now()));
        if (loans.countByMemberIdAndReturnedOnIsNull(memberId) > member.getMaxLoans()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Member " + memberId + " already has " + member.getMaxLoans() + " books on loan");
        }
        return BookMapper.toLoanResponse(loan);
    }

    @Transactional
    public LoanResponse giveBack(int loanId) {
        Loan loan = findLoan(loanId);
        if (loan.getReturnedOn() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Loan " + loanId + " is already returned");
        }
        loan.setReturnedOn(LocalDate.now());
        Book book = loan.getBook();
        book.setCopiesAvailable(book.getCopiesAvailable() + 1);
        books.saveAndFlush(book);
        return BookMapper.toLoanResponse(loans.saveAndFlush(loan));
    }

    private Member requireMember(int id) {
        return members.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No member with id " + id));
    }

    private Loan findLoan(int id) {
        return loans.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No loan with id " + id));
    }
}
