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
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    public FamilyController(FamilyService familyService, PassportService passportService,
                            AccountService accountService, PasswordVaultService passwordVaultService,
                            ReminderService reminderService) {
        this.familyService = familyService;
        this.passportService = passportService;
        this.accountService = accountService;
        this.passwordVaultService = passwordVaultService;
        this.reminderService = reminderService;
    }

    // ---------- 成员 CRUD ----------

    @PostMapping("/members/save")
    public String saveMember(@ModelAttribute FamilyMember member) {
        familyService.save(member);
        return "redirect:/?memberId=" + (member.getId() == null ? "" : member.getId()) + "&tab=basic";
    }

    @PostMapping("/members/new")
    public String newMember(@ModelAttribute FamilyMember member) {
        FamilyMember saved = familyService.save(member);
        return "redirect:/?memberId=" + saved.getId() + "&tab=basic";
    }

    @PostMapping("/members/{id}/delete")
    public String deleteMember(@PathVariable Long id) {
        familyService.delete(id);
        return "redirect:/";
    }

    // ---------- 护照 ----------

    @PostMapping("/members/{memberId}/passports")
    public String addPassport(@PathVariable Long memberId, @ModelAttribute Passport passport) {
        passport.setMemberId(memberId);
        passportService.save(passport);
        return "redirect:/?memberId=" + memberId + "&tab=passport";
    }

    @PostMapping("/passports/{id}/delete")
    public String deletePassport(@PathVariable Long id, @RequestParam Long memberId) {
        passportService.delete(id);
        return "redirect:/?memberId=" + memberId + "&tab=passport";
    }

    // ---------- 账户 ----------

    @PostMapping("/members/{memberId}/accounts")
    public String addAccount(@PathVariable Long memberId, @ModelAttribute Account account) {
        account.setMemberId(memberId);
        accountService.save(account);
        return "redirect:/?memberId=" + memberId + "&tab=account";
    }

    @PostMapping("/accounts/{id}/delete")
    public String deleteAccount(@PathVariable Long id, @RequestParam Long memberId) {
        accountService.delete(id);
        return "redirect:/?memberId=" + memberId + "&tab=account";
    }

    // ---------- 密码保管 ----------

    @PostMapping("/members/{memberId}/vaults")
    public String addVault(@PathVariable Long memberId, @ModelAttribute PasswordVault vault) {
        vault.setMemberId(memberId);
        passwordVaultService.save(vault);
        return "redirect:/?memberId=" + memberId + "&tab=vault";
    }

    @PostMapping("/vaults/{id}/delete")
    public String deleteVault(@PathVariable Long id, @RequestParam Long memberId) {
        passwordVaultService.delete(id);
        return "redirect:/?memberId=" + memberId + "&tab=vault";
    }

    // ---------- 提醒 ----------

    @PostMapping("/members/{memberId}/reminders")
    public String addReminder(@PathVariable Long memberId,
                              @RequestParam String title,
                              @RequestParam String remindAt,
                              @RequestParam(defaultValue = "NONE") String repeat,
                              @RequestParam(required = false) String notes) {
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
        return "redirect:/?memberId=" + memberId + "&tab=reminder";
    }

    @PostMapping("/reminders/{id}/toggle")
    public String toggleReminder(@PathVariable Long id, @RequestParam Long memberId) {
        reminderService.findByMember(memberId).stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .ifPresent(r -> {
                    r.setDone(!r.isDone());
                    reminderService.save(r);
                });
        return "redirect:/?memberId=" + memberId + "&tab=reminder";
    }

    @PostMapping("/reminders/{id}/delete")
    public String deleteReminder(@PathVariable Long id, @RequestParam Long memberId) {
        reminderService.delete(id);
        return "redirect:/?memberId=" + memberId + "&tab=reminder";
    }
}
