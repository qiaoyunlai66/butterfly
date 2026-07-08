package com.joeqiao.butterfly.family.controller;

import com.joeqiao.butterfly.family.entity.Account;
import com.joeqiao.butterfly.family.entity.FamilyMember;
import com.joeqiao.butterfly.family.entity.Passport;
import com.joeqiao.butterfly.family.entity.PasswordVault;
import com.joeqiao.butterfly.family.entity.Reminder;
import com.joeqiao.butterfly.family.service.AccountService;
import com.joeqiao.butterfly.family.service.FamilyService;
import com.joeqiao.butterfly.family.service.PassportService;
import com.joeqiao.butterfly.family.service.PasswordVaultService;
import com.joeqiao.butterfly.family.service.ReminderService;
import com.joeqiao.butterfly.user.entity.AppUser;
import com.joeqiao.butterfly.user.service.AppUserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/family")
public class FamilyController {

    private final FamilyService familyService;
    private final PassportService passportService;
    private final AccountService accountService;
    private final PasswordVaultService passwordVaultService;
    private final ReminderService reminderService;
    private final AppUserService userService;

    public FamilyController(FamilyService familyService, PassportService passportService,
                            AccountService accountService, PasswordVaultService passwordVaultService,
                            ReminderService reminderService, AppUserService userService) {
        this.familyService = familyService;
        this.passportService = passportService;
        this.accountService = accountService;
        this.passwordVaultService = passwordVaultService;
        this.reminderService = reminderService;
        this.userService = userService;
    }

    /** 校验当前用户对某成员的访问权限。ADMIN 允许;USER 仅允许自己的。 */
    private void checkOwnership(Long memberId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw new AccessDeniedException("未登录");
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) return;
        // USER:校验 member.ownerUserId == currentUser.id
        if (auth.getPrincipal() instanceof UserDetails ud) {
            AppUser u = userService.getByUsername(ud.getUsername()).orElse(null);
            FamilyMember m = familyService.findById(memberId).orElse(null);
            if (u == null || m == null || !u.getId().equals(m.getOwnerUserId())) {
                throw new AccessDeniedException("无权操作此成员数据");
            }
        }
    }

    /** 根据当前角色返回操作后的跳转目标。 */
    private String redirectAfter(Long memberId, String tab) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            // admin 操作后回到 admin 主页(选中该成员所属用户)
            FamilyMember m = familyService.findById(memberId).orElse(null);
            if (m != null && m.getOwnerUserId() != null) {
                return "redirect:/admin/home?userId=" + m.getOwnerUserId() + "&tab=" + tab;
            }
            return "redirect:/admin/home?tab=" + tab;
        }
        return "redirect:/user/home?tab=" + tab;
    }

    // ---------- 成员 CRUD ----------

    @PostMapping("/members/save")
    public String saveMember(@ModelAttribute FamilyMember member) {
        if (member.getId() != null) checkOwnership(member.getId());
        familyService.save(member);
        return redirectAfter(member.getId(), "basic");
    }

    @PostMapping("/members/{id}/delete")
    public String deleteMember(@PathVariable Long id) {
        checkOwnership(id);
        familyService.delete(id);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return isAdmin ? "redirect:/admin/home" : "redirect:/user/home";
    }

    // ---------- 护照 ----------

    @PostMapping("/members/{memberId}/passports")
    public String addPassport(@PathVariable Long memberId, @ModelAttribute Passport passport) {
        checkOwnership(memberId);
        passport.setMemberId(memberId);
        passportService.save(passport);
        return redirectAfter(memberId, "passport");
    }

    @PostMapping("/passports/{id}/delete")
    public String deletePassport(@PathVariable Long id, @RequestParam Long memberId) {
        checkOwnership(memberId);
        passportService.delete(id);
        return redirectAfter(memberId, "passport");
    }

    // ---------- 账户 ----------

    @PostMapping("/members/{memberId}/accounts")
    public String addAccount(@PathVariable Long memberId, @ModelAttribute Account account) {
        checkOwnership(memberId);
        account.setMemberId(memberId);
        accountService.save(account);
        return redirectAfter(memberId, "account");
    }

    @PostMapping("/accounts/{id}/delete")
    public String deleteAccount(@PathVariable Long id, @RequestParam Long memberId) {
        checkOwnership(memberId);
        accountService.delete(id);
        return redirectAfter(memberId, "account");
    }

    // ---------- 密码保管 ----------

    @PostMapping("/members/{memberId}/vaults")
    public String addVault(@PathVariable Long memberId, @ModelAttribute PasswordVault vault) {
        checkOwnership(memberId);
        vault.setMemberId(memberId);
        passwordVaultService.save(vault);
        return redirectAfter(memberId, "vault");
    }

    @PostMapping("/vaults/{id}/delete")
    public String deleteVault(@PathVariable Long id, @RequestParam Long memberId) {
        checkOwnership(memberId);
        passwordVaultService.delete(id);
        return redirectAfter(memberId, "vault");
    }

    // ---------- 提醒 ----------

    @PostMapping("/members/{memberId}/reminders")
    public String addReminder(@PathVariable Long memberId,
                              @RequestParam String title,
                              @RequestParam String remindAt,
                              @RequestParam(defaultValue = "NONE") String repeat,
                              @RequestParam(required = false) String notes) {
        checkOwnership(memberId);
        Reminder r = new Reminder();
        r.setMemberId(memberId);
        r.setTitle(title);
        if (remindAt != null && !remindAt.isEmpty()) {
            r.setRemindAt(LocalDateTime.parse(remindAt, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }
        r.setRepeat(repeat);
        r.setNotes(notes);
        r.setDone(false);
        reminderService.save(r);
        return redirectAfter(memberId, "reminder");
    }

    @PostMapping("/reminders/{id}/toggle")
    public String toggleReminder(@PathVariable Long id, @RequestParam Long memberId) {
        checkOwnership(memberId);
        reminderService.findByMember(memberId).stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .ifPresent(r -> {
                    r.setDone(!r.isDone());
                    reminderService.save(r);
                });
        return redirectAfter(memberId, "reminder");
    }

    @PostMapping("/reminders/{id}/delete")
    public String deleteReminder(@PathVariable Long id, @RequestParam Long memberId) {
        checkOwnership(memberId);
        reminderService.delete(id);
        return redirectAfter(memberId, "reminder");
    }
}
