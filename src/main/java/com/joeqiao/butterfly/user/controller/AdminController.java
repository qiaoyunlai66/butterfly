package com.joeqiao.butterfly.user.controller;

import com.joeqiao.butterfly.family.service.MemberViewLoader;
import com.joeqiao.butterfly.user.entity.AppUser;
import com.joeqiao.butterfly.user.service.AppUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppUserService userService;
    private final MemberViewLoader viewLoader;

    public AdminController(AppUserService userService, MemberViewLoader viewLoader) {
        this.userService = userService;
        this.viewLoader = viewLoader;
    }

    @GetMapping("/home")
    public String adminHome(@RequestParam(value = "userId", required = false) Long userId,
                            @RequestParam(value = "tab", required = false) String tab,
                            Model model) {
        var users = userService.findAll();
        model.addAttribute("users", users);

        AppUser selectedUser = null;
        if (userId != null) {
            selectedUser = userService.getById(userId).orElse(null);
        }
        if (selectedUser == null && !users.isEmpty()) {
            // 默认不选中,避免显示别人的隐私数据;admin 主动点才看
        }
        model.addAttribute("selectedUser", selectedUser);

        if (selectedUser != null && selectedUser.getMemberId() != null) {
            viewLoader.loadMemberDetail(selectedUser.getMemberId(), tab, model);
        } else {
            viewLoader.loadMemberDetail(null, tab, model);
        }
        return "admin/home";
    }

    @GetMapping("/users/new")
    public String newUserForm(Model model) {
        return "admin/user-form";
    }

    @PostMapping("/users")
    public String createUser(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String displayName,
                             @RequestParam(defaultValue = "USER") String role,
                             @RequestParam(required = false) String gender,
                             @RequestParam(required = false) String relationship) {
        try {
            AppUser u = userService.createUser(username, password, role, displayName, gender, relationship);
            return "redirect:/admin/home?userId=" + u.getId();
        } catch (IllegalArgumentException e) {
            return "redirect:/admin/users/new?error=" + e.getMessage();
        }
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/home";
    }
}
