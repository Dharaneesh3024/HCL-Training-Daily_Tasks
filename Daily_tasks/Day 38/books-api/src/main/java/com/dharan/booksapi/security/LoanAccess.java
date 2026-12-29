package com.dharan.booksapi.security;

import com.dharan.booksapi.repository.LoanRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("loanAccess")
public class LoanAccess {

    private final AppUserRepository users;
    private final LoanRepository loans;

    public LoanAccess(AppUserRepository users, LoanRepository loans) {
        this.users = users;
        this.loans = loans;
    }

    public boolean ownsMember(int memberId) {
        Integer own = currentMemberId();
        return own != null && own == memberId;
    }

    public boolean ownsLoan(int loanId) {
        Integer own = currentMemberId();
        return own != null && loans.existsByIdAndMemberId(loanId, own);
    }

    private Integer currentMemberId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return null;
        }
        return users.findByUsername(auth.getName()).map(AppUser::getMemberId).orElse(null);
    }
}
