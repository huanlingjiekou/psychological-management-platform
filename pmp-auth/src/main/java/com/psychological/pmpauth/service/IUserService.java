package com.psychological.pmpauth.service;

import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.dto.UserRegisterDTO;
import com.psychological.common.api.dto.UserUpdateDTO;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpauth.domain.dto.UpdatePasswordRequest;
import com.psychological.pmpauth.domain.dto.UserDTO;
import com.psychological.pmpauth.domain.po.User;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IUserService extends IService<User> {

    void login(String account, String password);

    UserDTO getCurrentUserInfo();

    UserInfoDTO getCurrentUserInfoDTO();

    User getByAccount(String account);

    UserDTO convertToDTO(User user);

    UserInfoDTO convertToUserInfoDTO(User user);

    List<Long> registerUsers(List<UserRegisterDTO> dtoList, RoleEnum role);

    void updateUsers(List<UserUpdateDTO> dtoList, RoleEnum role);

    void updatePassword(UpdatePasswordRequest request);

    void deleteUsers(List<Long> ids, RoleEnum role);

    List<UserInfoDTO> getUserInfoDTOsByIds(List<Long> ids);

    UserInfoDTO getUserInfoDTOByAccount(String account);
}
