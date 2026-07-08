package com.joeqiao.butterfly.user.service;

import com.joeqiao.butterfly.family.entity.FamilyMember;
import com.joeqiao.butterfly.family.repository.FamilyMemberRepository;
import com.joeqiao.butterfly.user.entity.AppUser;
import com.joeqiao.butterfly.user.repository.AppUserRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AppUserService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(AppUserService.class);

    private final AppUserRepository userRepo;
    private final FamilyMemberRepository memberRepo;
    private final PasswordEncoder encoder;

    public AppUserService(AppUserRepository userRepo, FamilyMemberRepository memberRepo,
                           PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.memberRepo = memberRepo;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser u = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
        return User.builder()
                .username(u.getUsername())
                .password(u.getPassword())
                .roles(u.getRole())
                .build();
    }

    public Optional<AppUser> getByUsername(String username) {
        return userRepo.findByUsername(username);
    }

    public Optional<AppUser> getById(Long id) {
        return userRepo.findById(id);
    }

    public List<AppUser> findAll() {
        return userRepo.findAll();
    }

    /** 创建用户 + 对应的 FamilyMember(1对1)。返回创建的 AppUser。 */
    @Transactional
    public AppUser createUser(String username, String rawPassword, String role,
                              String displayName, String gender, String relationship) {
        if (userRepo.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在: " + username);
        }
        // 1. 创建 FamilyMember(ownerUserId 先留空,后面回填)
        FamilyMember m = new FamilyMember();
        m.setName(displayName);
        m.setGender(gender);
        m.setRelationship(relationship);
        m = memberRepo.save(m);

        // 2. 创建 AppUser
        AppUser u = new AppUser();
        u.setUsername(username);
        u.setPassword(encoder.encode(rawPassword));
        u.setRole(role == null ? "USER" : role);
        u.setDisplayName(displayName);
        u.setMemberId(m.getId());
        u = userRepo.save(u);

        // 3. 回填 FamilyMember.ownerUserId
        m.setOwnerUserId(u.getId());
        memberRepo.save(m);
        return u;
    }

    @Transactional
    public void deleteUser(Long id) {
        AppUser u = userRepo.findById(id).orElse(null);
        if (u == null) return;
        // 删除关联的 FamilyMember(如果有)
        if (u.getMemberId() != null) {
            memberRepo.deleteById(u.getMemberId());
        }
        userRepo.deleteById(id);
    }

    /** 启动时初始化 admin 账号(数据库没有 admin 时创建)。 */
    @PostConstruct
    public void initAdmin() {
        if (userRepo.existsByUsername("admin")) {
            log.info("Admin account already exists");
            return;
        }
        AppUser admin = new AppUser();
        admin.setUsername("admin");
        admin.setPassword(encoder.encode("admin*1"));
        admin.setRole("ADMIN");
        admin.setDisplayName("管理员");
        admin.setMemberId(null);
        userRepo.save(admin);
        log.info("Initialized default admin account: admin / admin*1");
    }
}
