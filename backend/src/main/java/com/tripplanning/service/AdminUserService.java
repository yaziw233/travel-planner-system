
package com.tripplanning.service;

import com.tripplanning.dto.AdminUserPage;
import com.tripplanning.dto.AdminUserView;
import com.tripplanning.entity.User;
import com.tripplanning.mapper.UserMapper;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminUserService {

    private static final Set<String> VALID_STATUSES =
            Set.of("ACTIVE", "DISABLED");

    private final UserMapper users;
    private final OperationLogService logs;

    public AdminUserService(
            UserMapper users,
            OperationLogService logs
    ) {
        this.users = users;
        this.logs = logs;
    }

    @Transactional(readOnly = true)
    public AdminUserPage search(
            int page,
            int pageSize,
            String keyword,
            String status
    ) {
        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "分页参数不合法"
            );
        }

        keyword = normalize(keyword);
        status = normalize(status);

        if (status != null && !VALID_STATUSES.contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "用户状态不合法"
            );
        }

        long total = users.countAdminUsers(keyword, status);
        long offset = (long) (page - 1) * pageSize;

        List<AdminUserView> records = users.findAdminUsers(
                keyword, status, pageSize, offset
        );

        return new AdminUserPage(records, total, page, pageSize);
    }

    @Transactional
    public AdminUserView updateStatus(
            long operatorId,
            long targetId,
            String requestedStatus
    ) {
        String status = normalize(requestedStatus);

        if (status == null || !VALID_STATUSES.contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "用户状态不合法"
            );
        }

        // 按固定顺序锁定管理员，避免并发禁用最后一个管理员
        users.lockAdminIds();

        User before = users.findByIdForUpdate(targetId);

        if (before == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "用户不存在"
            );
        }

        // 禁止管理员禁用自己的账号
        if (operatorId == targetId && "DISABLED".equals(status)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "不能禁用自己的管理员账号"
            );
        }

        // 保护最后一个有效管理员
        if ("DISABLED".equals(status)
                && "ADMIN".equals(before.systemRole())
                && before.isActive()
                && users.countActiveAdmins() <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "不能禁用最后一个有效管理员"
            );
        }

        if (status.equals(before.status())) {
            return AdminUserView.from(before);
        }

        users.updateStatus(targetId, status);

        User after = users.findById(targetId);

        AdminUserView beforeView = AdminUserView.from(before);
        AdminUserView afterView = AdminUserView.from(after);

        logs.record(
                operatorId,
                null,
                "DISABLED".equals(status) ? "DISABLE" : "ENABLE",
                "USER",
                targetId,
                beforeView,
                afterView
        );

        return afterView;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.strip().toUpperCase(Locale.ROOT)
                .equals("ACTIVE")
                ? "ACTIVE"
                : value.strip().toUpperCase(Locale.ROOT);
    }
}
