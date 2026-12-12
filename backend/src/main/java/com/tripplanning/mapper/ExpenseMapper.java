
package com.tripplanning.mapper;

import com.tripplanning.entity.Expense;
import com.tripplanning.entity.ExpenseShare;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ExpenseMapper {

    // 查询当前用户在项目中的有效角色
    @Select("""
        SELECT role
        FROM trip_members
        WHERE trip_id = #{tripId}
          AND user_id = #{userId}
          AND status = 'ACTIVE'
        """)
    String findMemberRole(
            @Param("tripId") Long tripId,
            @Param("userId") Long userId
    );

    // 判断用户是否为项目有效成员
    @Select("""
        SELECT COUNT(*)
        FROM trip_members
        WHERE trip_id = #{tripId}
          AND user_id = #{userId}
          AND status = 'ACTIVE'
        """)
    int countActiveMember(
            @Param("tripId") Long tripId,
            @Param("userId") Long userId
    );

    // 新增费用
    @Insert("""
        INSERT INTO expenses
        (trip_id, recorder_id, payer_id, amount,
         category, expense_date, notes)
        VALUES
        (#{tripId}, #{recorderId}, #{payerId}, #{amount},
         #{category}, #{expenseDate}, #{notes})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "expenseId")
    int insertExpense(Expense expense);

    // 查询项目费用列表
    @Select("""
        SELECT *
        FROM expenses
        WHERE trip_id = #{tripId}
          AND deleted_at IS NULL
        ORDER BY expense_date DESC, expense_id DESC
        """)
    @Results(id = "expenseMap", value = {
        @Result(property = "expenseId", column = "expense_id", id = true),
        @Result(property = "tripId", column = "trip_id"),
        @Result(property = "recorderId", column = "recorder_id"),
        @Result(property = "payerId", column = "payer_id"),
        @Result(property = "amount", column = "amount"),
        @Result(property = "category", column = "category"),
        @Result(property = "expenseDate", column = "expense_date"),
        @Result(property = "notes", column = "notes"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at"),
        @Result(property = "deletedAt", column = "deleted_at")
    })
    List<Expense> listExpenses(@Param("tripId") Long tripId);

    // 根据费用ID查询费用
    @Select("""
        SELECT *
        FROM expenses
        WHERE expense_id = #{expenseId}
          AND trip_id = #{tripId}
          AND deleted_at IS NULL
        """)
    @ResultMap("expenseMap")
    Expense findExpense(
            @Param("tripId") Long tripId,
            @Param("expenseId") Long expenseId
    );

    // 修改费用
    @Update("""
        UPDATE expenses
        SET payer_id = #{payerId},
            amount = #{amount},
            category = #{category},
            expense_date = #{expenseDate},
            notes = #{notes}
        WHERE expense_id = #{expenseId}
          AND trip_id = #{tripId}
          AND deleted_at IS NULL
        """)
    int updateExpense(Expense expense);

    // 软删除费用
    @Update("""
        UPDATE expenses
        SET deleted_at = CURRENT_TIMESTAMP
        WHERE expense_id = #{expenseId}
          AND trip_id = #{tripId}
          AND deleted_at IS NULL
        """)
    int deleteExpense(
            @Param("tripId") Long tripId,
            @Param("expenseId") Long expenseId
    );

    // 新增一条分摊记录
    @Insert("""
        INSERT INTO expense_shares
        (expense_id, participant_id, share_amount)
        VALUES
        (#{expenseId}, #{participantId}, #{shareAmount})
        """)
    int insertShare(ExpenseShare share);

    // 查询单笔费用的分摊
    @Select("""
        SELECT *
        FROM expense_shares
        WHERE expense_id = #{expenseId}
        ORDER BY participant_id ASC
        """)
    @Results(id = "shareMap", value = {
        @Result(property = "shareId", column = "share_id", id = true),
        @Result(property = "expenseId", column = "expense_id"),
        @Result(property = "participantId", column = "participant_id"),
        @Result(property = "shareAmount", column = "share_amount"),
        @Result(property = "createdAt", column = "created_at")
    })
    List<ExpenseShare> listShares(
            @Param("expenseId") Long expenseId
    );

    // 查询项目所有未删除费用对应的分摊
    @Select("""
        SELECT s.*
        FROM expense_shares s
        INNER JOIN expenses e
            ON s.expense_id = e.expense_id
        WHERE e.trip_id = #{tripId}
          AND e.deleted_at IS NULL
        ORDER BY s.participant_id ASC
        """)
    @ResultMap("shareMap")
    List<ExpenseShare> listSharesByTrip(
            @Param("tripId") Long tripId
    );

    // 删除旧的分摊记录，修改费用时重新计算
    @Delete("""
        DELETE FROM expense_shares
        WHERE expense_id = #{expenseId}
        """)
    int deleteShares(
            @Param("expenseId") Long expenseId
    );
}
