package com.psychological.common.web.aop;

import com.psychological.common.web.annotation.RequireRole;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.exception.PermissionDeniedException;
import com.psychological.common.web.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Aspect
@Component
public class RequireRoleAspect {

    @Before("@within(requireRole) || @annotation(requireRole)")
    public void checkRole(RequireRole requireRole) {
        if (requireRole == null) {
            return;
        }

        RoleEnum[] allowedRoles = requireRole.value();
        if (allowedRoles.length == 0) {
            return;
        }

        Long currentUserRoleId = UserContext.getRoleId();
        if (currentUserRoleId == null) {
            log.warn("用户未登录或角色信息缺失");
            throw new PermissionDeniedException("无权限访问");
        }

        Set<Long> allowedSet = new HashSet<>();
        for (RoleEnum roleEnum : allowedRoles) {
            allowedSet.add(roleEnum.getValue());
        }

        if (!allowedSet.contains(currentUserRoleId)) {
            log.warn("权限不足 -> 用户角色ID: {}, 需要的角色: {}", currentUserRoleId, Arrays.toString(allowedRoles));
            throw new PermissionDeniedException("无权限访问");
        }
    }
}
