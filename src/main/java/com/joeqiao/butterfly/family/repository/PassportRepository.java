package com.joeqiao.butterfly.family.repository;

import com.joeqiao.butterfly.family.entity.Passport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PassportRepository extends JpaRepository<Passport, Long> {
    List<Passport> findByMemberId(Long memberId);
    void deleteByMemberId(Long memberId);
}
