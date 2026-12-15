package com.tripplanning.auth;

import com.tripplanning.entity.User;
import com.tripplanning.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AuthContext {

    private static final String SESSION_USER_ID = AuthContext.class.getName() + ".userId";

    private final HttpServletRequest request;
    private final UserMapper userMapper;

    public AuthContext(HttpServletRequest request, UserMapper userMapper) {
        this.request = request;
        this.userMapper = userMapper;
    }

    public long requireUserId() {
        return requireUser().userId();
    }
    /**
 * 要求当前登录用户具有系统管理员权限。
 */
public User requireAdmin() {
    User user = requireUser();

    if (!"ADMIN".equals(user.systemRole())) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "没有管理员操作权限"
        );
    }

    return user;
}
    public User requireUser() {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SESSION_USER_ID) instanceof Long userId) {
            User user = userMapper.findById(userId);
            if (user != null && user.isActive()) {
                return user;
            }
            session.invalidate();
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录");
    }

    public void startSession(long userId) {
        endSession();
        request.getSession(true).setAttribute(SESSION_USER_ID, userId);
    }

    public void endSession() {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
