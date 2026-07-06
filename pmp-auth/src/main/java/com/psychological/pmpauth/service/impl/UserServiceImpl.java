package com.psychological.pmpauth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.dto.UserRegisterDTO;
import com.psychological.common.api.dto.UserUpdateDTO;
import com.psychological.common.core.exception.BadRequestException;
import com.psychological.common.core.exception.ForbiddenException;
import com.psychological.common.core.exception.UnauthorizedException;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpauth.domain.dto.UpdatePasswordRequest;
import com.psychological.pmpauth.domain.dto.UserDTO;
import com.psychological.pmpauth.domain.po.User;
import com.psychological.pmpauth.mapper.UserMapper;
import com.psychological.pmpauth.service.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private final PasswordEncoder passwordEncoder;

    @Override
    public void login(String account, String password) {
        User user = getByAccount(account);
        if (user == null) {
            throw new BadRequestException("用户不存在");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadRequestException("密码错误");
        }

        StpUtil.login(user.getId());
        StpUtil.getSession().set("role", user.getRoleId());
    }

    @Override
    public UserDTO getCurrentUserInfo() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new UnauthorizedException("请先登录");
        }
        User user = getById(userId);
        return convertToDTO(user);
    }

    @Override
    public UserInfoDTO getCurrentUserInfoDTO() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new UnauthorizedException("请先登录");
        }
        User user = getById(userId);
        return convertToUserInfoDTO(user);
    }

    @Override
    public User getByAccount(String account) {
        return lambdaQuery().eq(User::getAccount, account).one();
    }

    @Override
    public UserDTO convertToDTO(User user) {
        if (user == null) {
            return null;
        }
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setAccount(user.getAccount());
        dto.setRealName(user.getRealName());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setGender(user.getGender());
        dto.setRoleId(user.getRoleId());
        return dto;
    }

    @Override
    public List<Long> registerUsers(List<UserRegisterDTO> dtoList, RoleEnum role) {
        Long currentRoleId = UserContext.getRoleId();
        if (currentRoleId == null) {
            throw new UnauthorizedException("请先登录");
        }

        if (RoleEnum.COUNSELOR.equals(role)) {
            if (!RoleEnum.SCHOOL_ADMIN.equalsValue(currentRoleId)) {
                throw new ForbiddenException("无权限注册辅导员");
            }
        } else if (RoleEnum.STUDENT.equals(role)) {
            if (!RoleEnum.COUNSELOR.equalsValue(currentRoleId) && !RoleEnum.SCHOOL_ADMIN.equalsValue(currentRoleId)) {
                throw new ForbiddenException("无权限注册学生用户");
            }
        } else {
            throw new BadRequestException("不支持的角色类型");
        }

        List<String> accounts = dtoList.stream().map(UserRegisterDTO::getAccount).toList();
        List<User> existUsers = lambdaQuery().in(User::getAccount, accounts).list();
        if (!existUsers.isEmpty()) {
            String existAccounts = existUsers.stream().map(User::getAccount).toList().toString();
            throw new BadRequestException("账号已存在: " + existAccounts);
        }

        List<User> users = new ArrayList<>();
        for (UserRegisterDTO dto : dtoList) {
            User user = new User();
            user.setAccount(dto.getAccount());
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
            user.setRealName(dto.getRealName());
            user.setGender(dto.getGender());
            user.setPhoneNumber(dto.getPhoneNumber());
            user.setRoleId(role.getValue());
            users.add(user);
        }
        saveBatch(users);
        return users.stream().map(User::getId).toList();
    }

    @Override
    public void updateUsers(List<UserUpdateDTO> dtoList, RoleEnum role) {
        Long currentRoleId = UserContext.getRoleId();
        Long currentUserId = UserContext.getUserId();
        if (currentRoleId == null || currentUserId == null) {
            throw new UnauthorizedException("请先登录");
        }

        if (RoleEnum.COUNSELOR.equals(role)) {
            if (!RoleEnum.SCHOOL_ADMIN.equalsValue(currentRoleId)) {
                throw new ForbiddenException("无权限修改辅导员信息");
            }
        } else if (RoleEnum.STUDENT.equals(role)) {
            if (!RoleEnum.COUNSELOR.equalsValue(currentRoleId) && !RoleEnum.SCHOOL_ADMIN.equalsValue(currentRoleId)) {
                throw new ForbiddenException("无权限修改学生信息");
            }
        } else {
            throw new BadRequestException("不支持的角色类型");
        }

        for (UserUpdateDTO dto : dtoList) {
            User user = getById(dto.getId());
            if (user == null) {
                throw new BadRequestException("用户不存在: " + dto.getId());
            }

            if (!user.getRoleId().equals(role.getValue())) {
                throw new BadRequestException("用户角色不匹配: " + dto.getId());
            }

            if (!dto.getAccount().equals(user.getAccount())) {
                User existUser = getByAccount(dto.getAccount());
                if (existUser != null && !existUser.getId().equals(dto.getId())) {
                    throw new BadRequestException("账号已被使用: " + dto.getAccount());
                }
            }

            user.setAccount(dto.getAccount());
            user.setRealName(dto.getRealName());
            user.setPhoneNumber(dto.getPhoneNumber());
            user.setGender(dto.getGender());
            updateById(user);
        }
    }

    @Override
    public void updatePassword(UpdatePasswordRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new UnauthorizedException("请先登录");
        }

        User user = getById(userId);
        if (user == null) {
            throw new BadRequestException("用户不存在");
        }

        // 直接用新密码加密覆盖旧密码
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        updateById(user);
    }

    @Override
    public void deleteUsers(List<Long> ids, RoleEnum role) {
        Long currentRoleId = UserContext.getRoleId();
        if (currentRoleId == null) {
            throw new UnauthorizedException("请先登录");
        }

        if (RoleEnum.COUNSELOR.equals(role)) {
            if (!RoleEnum.SCHOOL_ADMIN.equalsValue(currentRoleId)) {
                throw new ForbiddenException("无权限删除辅导员");
            }
        } else if (RoleEnum.STUDENT.equals(role)) {
            if (!RoleEnum.COUNSELOR.equalsValue(currentRoleId) && !RoleEnum.SCHOOL_ADMIN.equalsValue(currentRoleId)) {
                throw new ForbiddenException("无权限删除学生");
            }
        } else {
            throw new BadRequestException("不支持的角色类型");
        }

        List<User> users = lambdaQuery().in(User::getId, ids).list();
        if (users.size() != ids.size()) {
            throw new BadRequestException("部分用户不存在");
        }

        for (User user : users) {
            if (!user.getRoleId().equals(role.getValue())) {
                throw new BadRequestException("用户角色不匹配: " + user.getId());
            }
        }

        removeBatchByIds(ids);
    }

    @Override
    public List<UserInfoDTO> getUserInfoDTOsByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<User> users = lambdaQuery().in(User::getId, ids).list();
        return users.stream().map(this::convertToUserInfoDTO).toList();
    }

    @Override
    public UserInfoDTO convertToUserInfoDTO(User user) {
        if (user == null) {
            return null;
        }
        UserInfoDTO dto = new UserInfoDTO();
        dto.setId(user.getId());
        dto.setAccount(user.getAccount());
        dto.setRealName(user.getRealName());
        dto.setGender(user.getGender());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRoleId(user.getRoleId());
        dto.setCreateTime(user.getCreateTime());
        return dto;
    }

    @Override
    public UserInfoDTO getUserInfoDTOByAccount(String account) {
        User user = getByAccount(account);
        return convertToUserInfoDTO(user);
    }
}
