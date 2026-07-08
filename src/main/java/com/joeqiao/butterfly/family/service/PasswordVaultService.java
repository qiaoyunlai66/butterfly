package com.joeqiao.butterfly.family.service;

import com.joeqiao.butterfly.family.crypto.AesCryptoUtil;
import com.joeqiao.butterfly.family.entity.PasswordVault;
import com.joeqiao.butterfly.family.repository.PasswordVaultRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class PasswordVaultService {

    private final PasswordVaultRepository repo;
    private final String secretKey;

    public PasswordVaultService(PasswordVaultRepository repo,
                                @Value("${app.secret-key}") String secretKey) {
        this.repo = repo;
        this.secretKey = secretKey;
    }

    public List<PasswordVault> findByMember(Long memberId) {
        return repo.findByMemberId(memberId);
    }

    /** 保存时对明文密码加密。 */
    @Transactional
    public PasswordVault save(PasswordVault v) {
        if (v.getEncryptedPassword() != null && !v.getEncryptedPassword().isEmpty()) {
            v.setEncryptedPassword(AesCryptoUtil.encrypt(v.getEncryptedPassword(), secretKey));
        }
        v.setUpdatedAt(Instant.now());
        return repo.save(v);
    }

    /** 解密某条密码,用于界面"显示密码"。 */
    public String decryptPassword(PasswordVault v) {
        if (v.getEncryptedPassword() == null || v.getEncryptedPassword().isEmpty()) return "";
        return AesCryptoUtil.decrypt(v.getEncryptedPassword(), secretKey);
    }

    @Transactional
    public void delete(Long id) { repo.deleteById(id); }
}
