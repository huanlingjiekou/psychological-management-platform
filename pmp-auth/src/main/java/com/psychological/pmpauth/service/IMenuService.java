package com.psychological.pmpauth.service;

import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpauth.domain.vo.MenuVO;

import java.util.List;

public interface IMenuService {

    List<MenuVO> getMenusByRole(RoleEnum role);
}
