package com.campus.lostfound.controller;

import com.campus.lostfound.common.R;
import com.campus.lostfound.entity.Message;
import com.campus.lostfound.security.LoginUser;
import com.campus.lostfound.security.UserContext;
import com.campus.lostfound.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/list")
    public R<List<Message>> list() {
        LoginUser current = UserContext.get();
        return R.ok(messageService.listByUser(current.getUserId()));
    }

    @PutMapping("/{id}/read")
    public R<Void> markRead(@PathVariable Long id) {
        LoginUser current = UserContext.get();
        messageService.markRead(id, current.getUserId());
        return R.ok("已标记为已读", null);
    }
}
