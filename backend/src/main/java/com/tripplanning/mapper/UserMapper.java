package com.tripplanning.mapper;

import com.tripplanning.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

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
}
