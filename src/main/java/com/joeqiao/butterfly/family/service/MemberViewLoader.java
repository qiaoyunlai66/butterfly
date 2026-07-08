package com.joeqiao.butterfly.family.service;

import com.joeqiao.butterfly.family.entity.Account;
import com.joeqiao.butterfly.family.entity.FamilyMember;
import com.joeqiao.butterfly.family.entity.Passport;
import com.joeqiao.butterfly.family.entity.PasswordVault;
import com.joeqiao.butterfly.family.entity.Reminder;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 加载某成员的详情数据到 Model,供 admin/user 视图共用。
 */
@Component
public class MemberViewLoader {

    private final FamilyService familyService;
    private final PassportService passportService;
    private final AccountService accountService;
    private final PasswordVaultService passwordVaultService;
    private final ReminderService reminderService;

    public MemberViewLoader(FamilyService familyService, PassportService passportService,
                            AccountService accountService, PasswordVaultService passwordVaultService,
                            ReminderService reminderService) {
        this.familyService = familyService;
        this.passportService = passportService;
        this.accountService = accountService;
        this.passwordVaultService = passwordVaultService;
        this.reminderService = reminderService;
    }

    public void loadMemberDetail(Long memberId, String tab, Model model) {
        Map<Long, String> nameMap = familyService.memberIdNameMap();
        model.addAttribute("nameMap", nameMap);

        FamilyMember selected = (memberId != null) ? familyService.findById(memberId).orElse(null) : null;
        model.addAttribute("selected", selected);
        model.addAttribute("activeTab", tab == null ? "basic" : tab);

        List<Passport> passports = Collections.emptyList();
        List<Account> accounts = Collections.emptyList();
        List<PasswordVault> vaults = Collections.emptyList();
        List<Reminder> reminders = Collections.emptyList();
        if (selected != null) {
            passports = passportService.findByMember(selected.getId());
            accounts = accountService.findByMember(selected.getId());
            vaults = passwordVaultService.findByMember(selected.getId());
            reminders = reminderService.findByMember(selected.getId());
        }
        model.addAttribute("passports", passports);
        model.addAttribute("accounts", accounts);
        model.addAttribute("vaults", vaults);
        model.addAttribute("reminders", reminders);
        model.addAttribute("vaultService", passwordVaultService);
    }
}
