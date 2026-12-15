package com.tripplanning.service;

import com.tripplanning.dto.*;
import com.tripplanning.entity.Expense;
import com.tripplanning.entity.ExpenseShare;
import com.tripplanning.mapper.ExpenseMapper;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class ExpenseService {

    private final ExpenseMapper mapper;

    private static final List<String> CATEGORIES =
            List.of("交通", "住宿", "餐饮", "门票", "其他");

    public ExpenseService(ExpenseMapper mapper) {
        this.mapper = mapper;
    }

    // 检查项目成员身份
    private String requireMember(Long tripId, Long userId) {
        String role = mapper.findMemberRole(tripId, userId);

        if (role == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "无权访问该项目"
            );
        }

        return role;
    }

    // 检查付款人和分摊人是否都是项目有效成员
    private List<Long> validateParticipants(
            Long tripId, ExpenseRequest request) {

        if (mapper.countActiveMember(tripId, request.payerId()) == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "付款人不是项目有效成员"
            );
        }

        List<Long> participants = request.participantIds()
                .stream()
                .distinct()
                .sorted()
                .toList();

        if (participants.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "至少选择一名分摊成员"
            );
        }

        for (Long id : participants) {
            if (mapper.countActiveMember(tripId, id) == 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "分摊成员 " + id + " 不是项目有效成员"
                );
            }
        }

        return participants;
    }

    // 将费用平均分摊，确保总金额完全一致
    private void createShares(
            Long expenseId,
            BigDecimal amount,
            List<Long> participants) {

        long totalCents = amount
                .movePointRight(2)
                .longValueExact();

        long baseCents = totalCents / participants.size();
        long remainder = totalCents % participants.size();

        for (int i = 0; i < participants.size(); i++) {

            long cents = baseCents;

            // 余下的分按用户ID升序，每人补1分
            if (i < remainder) {
                cents++;
            }

            ExpenseShare share = new ExpenseShare();

            share.setExpenseId(expenseId);
            share.setParticipantId(participants.get(i));
            share.setShareAmount(
                    BigDecimal.valueOf(cents, 2)
            );

            mapper.insertShare(share);
        }
    }

    // 转换为返回对象
    private ExpenseView toView(Expense expense) {

        List<ExpenseShareView> shares =
                mapper.listShares(expense.getExpenseId())
                .stream()
                .map(s -> new ExpenseShareView(
                        s.getParticipantId(),
                        s.getShareAmount()
                ))
                .toList();

        return new ExpenseView(
                expense.getExpenseId(),
                expense.getTripId(),
                expense.getRecorderId(),
                expense.getPayerId(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getExpenseDate(),
                expense.getNotes(),
                shares
        );
    }

    // 新增费用
    @Transactional
    public ExpenseView create(
            Long tripId, Long userId, ExpenseRequest request) {

        requireMember(tripId, userId);

        List<Long> participants =
                validateParticipants(tripId, request);

        Expense expense = new Expense();

        expense.setTripId(tripId);
        expense.setRecorderId(userId);
        expense.setPayerId(request.payerId());
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setExpenseDate(request.expenseDate());
        expense.setNotes(request.notes());

        mapper.insertExpense(expense);

        createShares(
                expense.getExpenseId(),
                expense.getAmount(),
                participants
        );

        return toView(expense);
    }

    // 查询项目全部费用
    public List<ExpenseView> list(
            Long tripId, Long userId) {

        requireMember(tripId, userId);

        return mapper.listExpenses(tripId)
                .stream()
                .map(this::toView)
                .toList();
    }

    // 修改费用
    @Transactional
    public ExpenseView update(
            Long tripId,
            Long expenseId,
            Long userId,
            ExpenseRequest request) {

        String role = requireMember(tripId, userId);

        Expense expense = mapper.findExpense(tripId, expenseId);

        if (expense == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "费用记录不存在"
            );
        }

        // 创建者可以修改全部费用，普通成员只能修改自己记录的费用
        if (!"OWNER".equals(role)
                && !Objects.equals(expense.getRecorderId(), userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "无权修改其他成员的费用"
            );
        }

        List<Long> participants =
                validateParticipants(tripId, request);

        expense.setPayerId(request.payerId());
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setExpenseDate(request.expenseDate());
        expense.setNotes(request.notes());

        mapper.updateExpense(expense);

        // 更新费用后重新计算分摊
        mapper.deleteShares(expenseId);

        createShares(
                expenseId,
                expense.getAmount(),
                participants
        );

        return toView(expense);
    }

    // 删除费用（软删除）
    @Transactional
    public void delete(
            Long tripId, Long expenseId, Long userId) {

        String role = requireMember(tripId, userId);

        Expense expense = mapper.findExpense(tripId, expenseId);

        if (expense == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "费用记录不存在"
            );
        }

        if (!"OWNER".equals(role)
                && !Objects.equals(expense.getRecorderId(), userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "无权删除其他成员的费用"
            );
        }

        mapper.deleteExpense(tripId, expenseId);
    }

    // 查询项目费用统计
    public ExpenseStatistics statistics(
            Long tripId, Long userId) {

        requireMember(tripId, userId);

        List<Expense> expenses = mapper.listExpenses(tripId);

        List<ExpenseShare> shares =
                mapper.listSharesByTrip(tripId);

        BigDecimal total = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        // 按类别统计
        Map<String, BigDecimal> categoryTotals =
                new LinkedHashMap<>();

        for (String category : CATEGORIES) {
            categoryTotals.put(category, BigDecimal.ZERO.setScale(2));
        }

        for (Expense expense : expenses) {
            categoryTotals.merge(
                    expense.getCategory(),
                    expense.getAmount(),
                    BigDecimal::add
            );
        }

        categoryTotals.replaceAll(
                (key, value) ->
                        value.setScale(2, RoundingMode.HALF_UP)
        );

        // 统计不重复的费用分摊参与人数
        long participantCount = shares.stream()
                .map(ExpenseShare::getParticipantId)
                .distinct()
                .count();

        // 没有分摊参与人时，人均费用返回null
        BigDecimal average = participantCount == 0
                ? null
                : total.divide(
                        BigDecimal.valueOf(participantCount),
                        2,
                        RoundingMode.HALF_UP
                );

        return new ExpenseStatistics(
                total,
                average,
                participantCount,
                categoryTotals
        );
    }
}
