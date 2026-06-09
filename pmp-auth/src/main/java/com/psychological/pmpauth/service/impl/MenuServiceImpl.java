package com.psychological.pmpauth.service.impl;

import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpauth.config.MenuProperties;
import com.psychological.pmpauth.domain.vo.MenuVO;
import com.psychological.pmpauth.service.IMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements IMenuService {

    private final MenuProperties menuProperties;

    @Override
    public List<MenuVO> getMenusByRole(RoleEnum role) {
        if (role == null) {
            return new ArrayList<>();
        }

        return switch (role) {
            case SCHOOL_ADMIN -> menuProperties.getSchoolAdmin();
            case COUNSELOR -> menuProperties.getCounselor();
            case STUDENT -> menuProperties.getStudent();
        };
    }
}
