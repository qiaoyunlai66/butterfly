package com.joeqiao.butterfly.family.repository;

import com.joeqiao.butterfly.family.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByMemberId(Long memberId);
    void deleteByMemberId(Long memberId);
}
