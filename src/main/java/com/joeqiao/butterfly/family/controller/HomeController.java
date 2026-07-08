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
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {

    private final FamilyService familyService;
    private final PassportService passportService;
    private final AccountService accountService;
    private final PasswordVaultService passwordVaultService;
    private final ReminderService reminderService;

    public HomeController(FamilyService familyService, PassportService passportService,
                          AccountService accountService, PasswordVaultService passwordVaultService,
                          ReminderService reminderService) {
        this.familyService = familyService;
        this.passportService = passportService;
        this.accountService = accountService;
        this.passwordVaultService = passwordVaultService;
        this.reminderService = reminderService;
    }

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                        @RequestParam(value = "logout", required = false) String logout,
                        Model model) {
        if (error != null) model.addAttribute("error", "用户名或密码错误");
        if (logout != null) model.addAttribute("msg", "已退出登录");
        return "login";
    }

    @GetMapping("/")
    public String home(@RequestParam(value = "memberId", required = false) Long memberId,
                       @RequestParam(value = "tab", required = false) String tab,
                       Model model) {
        var members = familyService.findAll();
        model.addAttribute("members", members);
        Map<Long, String> nameMap = familyService.memberIdNameMap();
        model.addAttribute("nameMap", nameMap);

        FamilyMember selected = null;
        if (memberId != null) {
            selected = familyService.findById(memberId).orElse(null);
        }
        if (selected == null && !members.isEmpty()) {
            selected = members.get(0);
        }
        model.addAttribute("selected", selected);
        model.addAttribute("activeTab", tab == null ? "basic" : tab);

        // 子资源列表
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

        // 解密密码用于展示
        model.addAttribute("vaultService", passwordVaultService);

        return "home";
    }
}
