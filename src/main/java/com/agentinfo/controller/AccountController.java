package com.agentinfo.controller;

import com.agentinfo.dto.AccountDTO;
import com.agentinfo.dto.UpdateAccountRequest;
import com.agentinfo.service.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 账号管理控制器
 */
@RestController
@RequestMapping("/api/accounts")
@PreAuthorize("hasRole('ADMIN')") // 仅管理员可访问
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * 获取账号列表（分页）
     * GET /api/accounts
     *
     * 请求参数:
     * - page: 页码（从0开始）
     * - size: 每页大小
     * - username: 用户名（可选，模糊搜索）
     * - role: 角色（可选）
     *
     * 响应:
     * - content: 账号列表
     * - totalElements: 总数量
     */
    @GetMapping
    public ResponseEntity<Page<AccountDTO>> getAccounts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AccountDTO> accounts = accountService.getAccounts(username, role, pageable);
        return ResponseEntity.ok(accounts);
    }

    /**
     * 更新账号信息
     * PUT /api/accounts/{id}
     *
     * 请求体:
     * - role: 新角色
     *
     * 响应:
     * - 更新后的账号信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<AccountDTO> updateAccount(
            @PathVariable Long id,
            @RequestBody @Valid UpdateAccountRequest request) {
        AccountDTO updatedAccount = accountService.updateAccount(id, request);
        return ResponseEntity.ok(updatedAccount);
    }

    /**
     * 删除账号
     * DELETE /api/accounts/{id}
     *
     * 响应:
     * - 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
}
