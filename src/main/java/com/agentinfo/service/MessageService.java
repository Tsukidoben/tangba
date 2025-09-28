package com.agentinfo.service;

import com.agentinfo.entity.Message;
import com.agentinfo.repository.MessageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    /**
     * 获取消息列表
     * @param page 页码（从0开始）
     * @param size 每页大小
     * @param type 消息类型（system/notification/activity）
     * @return 分页消息列表
     */
    public Page<Message> getMessages(int page, int size, String type) {
        Pageable pageable = PageRequest.of(page, size);
        if (type == null || type.isEmpty()) {
            return messageRepository.findAll(pageable);
        } else {
            return messageRepository.findByType(type, pageable);
        }
    }
}
