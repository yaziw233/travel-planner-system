
package com.tripplanning.dto;

import java.util.List;

public record AdminUserPage(
        List<AdminUserView> records,
        long total,
        int page,
        int pageSize
) {
}
