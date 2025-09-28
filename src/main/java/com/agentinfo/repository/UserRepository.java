package com.agentinfo.repository;

import com.agentinfo.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    Optional<User> findByUsernameAndRole(String username, String role);
    Optional<User> findByMobile(String mobile);

    Page<User> findAllByUsernameContaining(String username, Pageable pageable);
    Page<User> findAllByRole(String role, Pageable pageable);
    Page<User> findAllByUsernameContainingAndRole(String username, String role, Pageable pageable);

    // 添加一个返回Optional的方法，以保持一致性
    default Optional<User> findByUsernameOpt(String username) {
        User user = findByUsername(username);
        return user != null ? Optional.of(user) : Optional.empty();
    }
}
