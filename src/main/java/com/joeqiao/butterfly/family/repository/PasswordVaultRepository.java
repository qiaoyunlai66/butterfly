package com.joeqiao.butterfly.family.repository;

import com.joeqiao.butterfly.family.entity.PasswordVault;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PasswordVaultRepository extends JpaRepository<PasswordVault, Long> {
    List<PasswordVault> findByMemberId(Long memberId);
    void deleteByMemberId(Long memberId);
}
