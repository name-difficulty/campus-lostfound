package com.campus.lostfound.service;

import com.campus.lostfound.entity.Message;
import java.util.List;

public interface MessageService {
    List<Message> listByUser(Long userId);
    void markRead(Long id, Long userId);
    void send(Long userId, String title, String content, Long relatedId);
}
