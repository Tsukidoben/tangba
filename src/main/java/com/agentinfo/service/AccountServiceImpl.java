package com.agentinfo.service;

import com.agentinfo.dto.AccountDTO;
import com.agentinfo.dto.UpdateAccountRequest;
import com.agentinfo.entity.User;
import com.agentinfo.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountServiceImpl implements AccountService {

    private final UserRepository userRepository;

    public AccountServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Page<AccountDTO> getAccounts(String username, String role, Pageable pageable) {
        Page<User> users;
        if (username != null && !username.isEmpty() && role != null && !role.isEmpty()) {
            users = userRepository.findAllByUsernameContainingAndRole(username, role, pageable);
        } else if (username != null && !username.isEmpty()) {
            users = userRepository.findAllByUsernameContaining(username, pageable);
        } else if (role != null && !role.isEmpty()) {
            users = userRepository.findAllByRole(role, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }

        return users.map(this::convertToDTO);
    }

    @Override
    @Transactional
    public AccountDTO updateAccount(Long id, UpdateAccountRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + id));

        // 确保不将管理员更改为其他角色或更改为管理员
        if ("ADMIN".equals(user.getRole())) {
            throw new SecurityException("Cannot modify admin account");
        }

        user.setRole(request.getRole());
        User updatedUser = userRepository.save(user);
        return convertToDTO(updatedUser);
    }

    @Override
    @Transactional
    public void deleteAccount(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + id));

        // 确保不能删除管理员账户
        if ("ADMIN".equals(user.getRole())) {
            throw new SecurityException("Cannot delete admin account");
        }

        userRepository.deleteById(id);
    }

    private AccountDTO convertToDTO(User user) {
        AccountDTO dto = new AccountDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setCreateTime(user.getCreateTime());
        dto.setLastLoginTime(user.getLastLoginTime());
        return dto;
    }
}
