package com.agentinfo.service;

import com.agentinfo.dto.AccountDTO;
import com.agentinfo.dto.UpdateAccountRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AccountService {
    /**
     * 获取账号列表
     */
    Page<AccountDTO> getAccounts(String username, String role, Pageable pageable);

    /**
     * 更新账号信息
     */
    AccountDTO updateAccount(Long id, UpdateAccountRequest request);

    /**
     * 删除账号
     */
    void deleteAccount(Long id);
}
