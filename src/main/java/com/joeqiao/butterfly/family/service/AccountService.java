package com.joeqiao.butterfly.family.service;

import com.joeqiao.butterfly.family.entity.Account;
import com.joeqiao.butterfly.family.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private final AccountRepository repo;

    public AccountService(AccountRepository repo) { this.repo = repo; }

    public List<Account> findByMember(Long memberId) { return repo.findByMemberId(memberId); }

    @Transactional
    public Account save(Account a) { return repo.save(a); }

    @Transactional
    public void delete(Long id) { repo.deleteById(id); }
}
