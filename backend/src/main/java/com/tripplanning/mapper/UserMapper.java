package com.tripplanning.mapper;

import com.tripplanning.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import com.tripplanning.dto.AdminUserView;
import java.util.List;

@Mapper
public interface UserMapper {

    String COLUMNS = """
            user_id, username, password_hash, nickname, email, phone,
            status, system_role, created_at, updated_at
            """;

    @Select("SELECT " + COLUMNS + " FROM users WHERE user_id = #{userId}")
    User findById(@Param("userId") long userId);

    @Select("SELECT " + COLUMNS + " FROM users WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    @Select("SELECT " + COLUMNS + " FROM users WHERE user_id = #{userId} FOR UPDATE")
    User findByIdForUpdate(@Param("userId") long userId);

    @Insert("""
            INSERT INTO users (username, password_hash, email, status, system_role, created_at, updated_at)
            VALUES (#{username}, #{passwordHash}, #{email,jdbcType=VARCHAR}, 'ACTIVE', 'USER',
                    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """)
    void insert(@Param("username") String username, @Param("passwordHash") String passwordHash,
                @Param("email") String email);

    @Update("""
            UPDATE users
            SET nickname = #{nickname,jdbcType=VARCHAR},
                email = #{email,jdbcType=VARCHAR},
                phone = #{phone,jdbcType=VARCHAR},
                updated_at = CURRENT_TIMESTAMP
            WHERE user_id = #{userId}
            """)
    void updateProfile(@Param("userId") long userId, @Param("nickname") String nickname,
                       @Param("email") String email, @Param("phone") String phone);

    /**
     * 管理员分页查询用户。
     */
    @Select("""
            <script>
            SELECT
                user_id,
                username,
                nickname,
                email,
                phone,
                status,
                system_role,
                created_at,
                updated_at
            FROM users
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (
                        username LIKE CONCAT('%', #{keyword}, '%')
                        OR COALESCE(nickname, '') LIKE CONCAT('%', #{keyword}, '%')
                        OR COALESCE(email, '') LIKE CONCAT('%', #{keyword}, '%')
                        OR COALESCE(phone, '') LIKE CONCAT('%', #{keyword}, '%')
                        OR CAST(user_id AS CHAR) LIKE CONCAT('%', #{keyword}, '%')
                    )
                </if>
                <if test="status != null and status != ''">
                    AND status = #{status}
                </if>
            </where>
            ORDER BY created_at DESC, user_id DESC
            LIMIT #{limit} OFFSET #{offset}
            </script>
            """)
    List<AdminUserView> findAdminUsers(
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("limit") int limit,
            @Param("offset") long offset
    );

    /**
     * 管理员用户总数。
     */
    @Select("""
            <script>
            SELECT COUNT(*)
            FROM users
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (
                        username LIKE CONCAT('%', #{keyword}, '%')
                        OR COALESCE(nickname, '') LIKE CONCAT('%', #{keyword}, '%')
                        OR COALESCE(email, '') LIKE CONCAT('%', #{keyword}, '%')
                        OR COALESCE(phone, '') LIKE CONCAT('%', #{keyword}, '%')
                        OR CAST(user_id AS CHAR) LIKE CONCAT('%', #{keyword}, '%')
                    )
                </if>
                <if test="status != null and status != ''">
                    AND status = #{status}
                </if>
            </where>
            </script>
            """)
    long countAdminUsers(
            @Param("keyword") String keyword,
            @Param("status") String status
    );

    /**
     * 锁定管理员账号，防止并发操作导致最后一个管理员被禁用。
     */
    @Select("""
            SELECT user_id
            FROM users
            WHERE system_role = 'ADMIN'
            ORDER BY user_id
            FOR UPDATE
            """)
    List<Long> lockAdminIds();

    @Select("""
            SELECT COUNT(*)
            FROM users
            WHERE system_role = 'ADMIN'
              AND status = 'ACTIVE'
            """)
    long countActiveAdmins();

    /**
     * 修改用户状态。
     */
    @Update("""
            UPDATE users
            SET status = #{status},
                updated_at = CURRENT_TIMESTAMP
            WHERE user_id = #{userId}
            """)
    int updateStatus(
            @Param("userId") long userId,
            @Param("status") String status
    );

}
