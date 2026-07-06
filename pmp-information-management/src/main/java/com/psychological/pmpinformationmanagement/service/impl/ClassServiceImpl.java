package com.psychological.pmpinformationmanagement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.common.api.dto.InstructorInfoDTO;
import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.feign.UserRemoteService;

import com.psychological.common.core.exception.BadRequestException;
import com.psychological.common.persistence.UniqueNumberGenerator;
import com.psychological.common.web.annotation.RequireRole;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpinformationmanagement.domain.po.Class;
import com.psychological.pmpinformationmanagement.domain.po.Instructor;
import com.psychological.pmpinformationmanagement.domain.po.Semester;
import com.psychological.pmpinformationmanagement.domain.po.Student;
import com.psychological.pmpinformationmanagement.domain.req.ClassRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.vo.ClassVO;
import com.psychological.pmpinformationmanagement.domain.vo.StudentVO;
import com.psychological.pmpinformationmanagement.mapper.ClassMapper;
import com.psychological.pmpinformationmanagement.mapper.SemesterMapper;
import com.psychological.pmpinformationmanagement.mapper.StudentMapper;
import com.psychological.pmpinformationmanagement.service.IClassService;
import com.psychological.pmpinformationmanagement.service.IInstructorService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 班级表 服务实现类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClassServiceImpl extends ServiceImpl<ClassMapper, Class> implements IClassService {

    private final UniqueNumberGenerator uniqueNumberGenerator;
    private final IInstructorService instructorService;
    private final StudentMapper studentMapper;
    private final SemesterMapper semesterMapper;
    private final UserRemoteService userRemoteService;


    /**
     * 获取唯一班级编号
     * 格式：年份(4位) + 递增序号(4位) + 随机数(2位)
     * 示例：2026000101
     *
     * @return 唯一班级编号
     */
    @Override
    public String generateClassNumber() {
        String classNumber = uniqueNumberGenerator.generateClassNumber();
        log.info("生成班级编号: {}", classNumber);
        return classNumber;
    }

    @Override
    @RequireRole(RoleEnum.SCHOOL_ADMIN)
    public List<ClassVO> listForSelect() {
        return lambdaQuery()
                .select(Class::getClassName, Class::getClassNumber)
                .list()
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @RequireRole(RoleEnum.SCHOOL_ADMIN)
    public IPage<ClassVO> pageForAdmin(Page<Class> pageParam, String classNumber, String className) {
        LambdaQueryWrapper<Class> queryWrapper = new LambdaQueryWrapper<>();

        if (classNumber != null && !classNumber.isEmpty()) {
            queryWrapper.like(Class::getClassNumber, classNumber);
        }
        if (className != null && !className.isEmpty()) {
            queryWrapper.like(Class::getClassName, className);
        }

        IPage<Class> result = page(pageParam, queryWrapper);
        return result.convert(this::convertToVO);
    }

    @Override
    @RequireRole({RoleEnum.SCHOOL_ADMIN,RoleEnum.COUNSELOR})
    public IPage<ClassVO> page(Integer page, Integer size, String classNumber, String className) {
        Page<Class> pageParam = new Page<>(page, size);
        RoleEnum role = RoleEnum.of(UserContext.getRoleId());
        if (RoleEnum.SCHOOL_ADMIN.equals(role)) {
            return pageForAdmin(pageParam, classNumber, className);
        } else if (RoleEnum.COUNSELOR.equals(role)) {
            return pageForInstructor(pageParam, classNumber, className);
        }
        return pageForInstructor(pageParam, classNumber, className);
    }

    @Override
    @RequireRole(RoleEnum.COUNSELOR)
    public IPage<ClassVO> pageForInstructor(Page<Class> pageParam, String classNumber, String className) {
        LambdaQueryWrapper<Class> queryWrapper = new LambdaQueryWrapper<>();
        InstructorInfoDTO instructorInfoDTO = instructorService.getInstructorInfoDTO();
        if (instructorInfoDTO==null){
            throw new BadRequestException("未知辅导员");
        }
        queryWrapper.eq(Class::getInstructorId,instructorInfoDTO.getId());
        if (classNumber != null && !classNumber.isEmpty()) {
            queryWrapper.like(Class::getClassNumber, classNumber);
        }
        if (className != null && !className.isEmpty()) {
            queryWrapper.like(Class::getClassName, className);
        }

        IPage<Class> result = page(pageParam, queryWrapper);
        return result.convert(this::convertToVO);
    }

    @Override
    @RequireRole(RoleEnum.SCHOOL_ADMIN)
    public ClassVO createClass(ClassRegisterRequest request) {
        Class clazz = new Class();
        clazz.setClassName(request.getClassName());
        // 自动生成班级编号
        clazz.setClassNumber(generateClassNumber());

        if (request.getInstructorNo() != null && !request.getInstructorNo().isEmpty()) {
            // 通过辅导员编号（即user.account）获取用户信息
            UserInfoDTO userInfo = userRemoteService.getUserByAccount(request.getInstructorNo());
            if (userInfo != null) {
                // 通过userId查找辅导员
                Instructor instructor = instructorService.lambdaQuery()
                        .eq(Instructor::getUserId, userInfo.getId())
                        .one();
                if (instructor != null) {
                    clazz.setInstructorId(instructor.getId());
                }
            }
        }

        clazz.setClassStatus(0);
        save(clazz);

        log.info("创建班级成功: {}", clazz.getId());
        return convertToVO(clazz);
    }

    @Override
    @RequireRole(RoleEnum.SCHOOL_ADMIN)
    public ClassVO updateClass(Long id, ClassRegisterRequest request) {
        Class clazz = getById(id);
        if (clazz == null) {
            throw new RuntimeException("班级不存在");
        }

        // 更新班级名称
        clazz.setClassName(request.getClassName());

        // 更新班级状态
        if (request.getClassStatus() != null) {
            clazz.setClassStatus(request.getClassStatus());
        }

        // 更新辅导员
        if (request.getInstructorNo() != null && !request.getInstructorNo().isEmpty()) {
            // 通过辅导员编号获取用户信息
            UserInfoDTO userInfo = userRemoteService.getUserByAccount(request.getInstructorNo());
            if (userInfo != null) {
                Instructor instructor = instructorService.lambdaQuery()
                        .eq(Instructor::getUserId, userInfo.getId())
                        .one();
                if (instructor != null) {
                    clazz.setInstructorId(instructor.getId());
                }
            }
        }

        updateById(clazz);

        log.info("更新班级成功: {}", id);
        return convertToVO(clazz);
    }

    @Override
    public ClassVO convertToVO(Class po) {
        ClassVO vo = new ClassVO();
        vo.setId(String.valueOf(po.getId()));
        vo.setClassName(po.getClassName());
        vo.setClassNumber(po.getClassNumber());
        vo.setInstructorId(po.getInstructorId());
        vo.setClassStatus(po.getClassStatus());
        vo.setCreateTime(po.getCreateTime());

        // 填充辅导员姓名
        if (po.getInstructorId() != null) {
            Instructor instructor = instructorService.getById(po.getInstructorId());
            if (instructor != null) {
                // 通过userId获取用户信息
                UserInfoDTO userInfo = userRemoteService.getUsersByIds(List.of(instructor.getUserId()))
                        .stream().findFirst().orElse(null);
                if (userInfo != null) {
                    vo.setCounselorName(userInfo.getRealName());
                }
            }
        }

        return vo;
    }

    @Override
    public IPage<StudentVO> getClassStudents(Integer page, Integer size, Long classId, String studentNo, String studentName) {
        Page<Student> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(Student::getClassId, classId);

        IPage<Student> result = studentMapper.selectPage(pageParam, queryWrapper);
        
        // 批量获取用户信息
        List<Long> userIds = result.getRecords().stream()
                .map(Student::getUserId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, UserInfoDTO> userInfoMap = batchGetUserInfo(userIds);

        IPage<StudentVO> voPage = result.convert(po -> convertToStudentVO(po, userInfoMap));
        
        if (studentNo != null && !studentNo.isEmpty()) {
            voPage.setRecords(voPage.getRecords().stream()
                    .filter(vo -> vo.getStudentNo() != null && vo.getStudentNo().contains(studentNo))
                    .toList());
        }
        if (studentName != null && !studentName.isEmpty()) {
            voPage.setRecords(voPage.getRecords().stream()
                    .filter(vo -> vo.getStudentName() != null && vo.getStudentName().contains(studentName))
                    .toList());
        }
        
        return voPage;
    }

    private Map<Long, UserInfoDTO> batchGetUserInfo(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new HashMap<>();
        }
        List<UserInfoDTO> userInfoList = userRemoteService.getUsersByIds(userIds);
        Map<Long, UserInfoDTO> map = new HashMap<>();
        if (userInfoList != null) {
            for (UserInfoDTO dto : userInfoList) {
                if (dto != null && dto.getId() != null) {
                    map.put(dto.getId(), dto);
                }
            }
        }
        return map;
    }

    @Override
    public StudentVO convertToStudentVO(Student po) {
        return convertToStudentVO(po, new HashMap<>());
    }

    private StudentVO convertToStudentVO(Student po, Map<Long, UserInfoDTO> userInfoMap) {
        StudentVO vo = new StudentVO();
        vo.setUserId(po.getUserId());
        vo.setClassId(po.getClassId() != null ? String.valueOf(po.getClassId()) : null);
        vo.setIsKeyFocus(po.getIsKeyFocus());
        vo.setCreateTime(po.getCreateTime());

        // 从远程服务获取用户信息填充
        if (po.getUserId() != null && userInfoMap.containsKey(po.getUserId())) {
            UserInfoDTO userInfo = userInfoMap.get(po.getUserId());
            if (userInfo != null) {
                vo.setStudentNo(userInfo.getAccount());
                vo.setStudentName(userInfo.getRealName());
                vo.setGender(userInfo.getGender() != null ? userInfo.getGender().getValue() : null);
                vo.setPhoneNumber(userInfo.getPhoneNumber());
            }
        }

        // 通过 semesterId 查询学期信息获取入学时间
        if (po.getSemesterId() != null) {
            Semester semester = semesterMapper.selectById(po.getSemesterId());
            if (semester != null) {
                vo.setEnrollmentTime(semester.getStartTime());
            }
        }

        // 填充班级名称
        if (po.getClassId() != null) {
            Class clazz = getById(po.getClassId());
            if (clazz != null) {
                vo.setClassName(clazz.getClassName());
            }
        }

        return vo;
    }
}
