package com.joeqiao.butterfly.user.controller;

import com.joeqiao.butterfly.family.service.MemberViewLoader;
import com.joeqiao.butterfly.user.entity.AppUser;
import com.joeqiao.butterfly.user.service.AppUserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/user")
public class UserController {

    private final AppUserService userService;
    private final MemberViewLoader viewLoader;

    public UserController(AppUserService userService, MemberViewLoader viewLoader) {
        this.userService = userService;
        this.viewLoader = viewLoader;
    }

    @GetMapping("/home")
    public String userHome(@AuthenticationPrincipal UserDetails principal,
                           @RequestParam(value = "tab", required = false) String tab,
                           Model model) {
        AppUser u = userService.getByUsername(principal.getUsername())
                .orElseThrow(() -> new IllegalStateException("登录用户不存在"));
        model.addAttribute("currentUser", u);
        if (u.getMemberId() != null) {
            viewLoader.loadMemberDetail(u.getMemberId(), tab, model);
        } else {
            viewLoader.loadMemberDetail(null, tab, model);
        }
        return "user/home";
    }
}
