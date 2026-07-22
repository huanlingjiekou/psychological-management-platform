package com.psychological.pmpinformationmanagement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.psychological.common.api.dto.AddKeyFocusDTO;
import com.psychological.common.api.dto.AdditionalInfoOfKeyFocusDTO;
import com.psychological.common.api.dto.UpdateKeyFocusInfoDTO;
import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.feign.KeyFocusRemoteService;
import com.psychological.common.api.feign.UserRemoteService;

import com.psychological.common.core.exception.UnauthorizedException;
import com.psychological.common.web.annotation.RequireRole;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpinformationmanagement.domain.dto.StudentDetailDTO;
import com.psychological.pmpinformationmanagement.domain.po.Class;
import com.psychological.pmpinformationmanagement.domain.po.Instructor;
import com.psychological.pmpinformationmanagement.domain.po.Semester;
import com.psychological.pmpinformationmanagement.domain.po.Student;
import com.psychological.pmpinformationmanagement.domain.req.StudentRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.req.StudentUpdateRequest;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.pmpinformationmanagement.domain.vo.StudentVO;
import com.psychological.pmpinformationmanagement.domain.vo.SemesterListVO;
import com.psychological.pmpinformationmanagement.domain.vo.SemesterVO;
import com.psychological.pmpinformationmanagement.domain.vo.SemesterWeekOptionVO;
import com.psychological.pmpinformationmanagement.mapper.ClassMapper;
import com.psychological.pmpinformationmanagement.mapper.InstructorMapper;
import com.psychological.pmpinformationmanagement.mapper.SemesterMapper;
import com.psychological.pmpinformationmanagement.mapper.StudentMapper;
import com.psychological.pmpinformationmanagement.service.IStudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * <p>
 * 学生表 服务实现类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements IStudentService {

    private final UserRemoteService userRemoteService;
    private final KeyFocusRemoteService keyFocusRemoteService;
    private final ClassMapper classMapper;
    private final InstructorMapper instructorMapper;
    private final SemesterMapper semesterMapper;

    @Override
    @Transactional
    @RequireRole({RoleEnum.COUNSELOR, RoleEnum.SCHOOL_ADMIN})
    public void registerStudents(List<StudentRegisterRequest> requestList, List<Long> userIds) {
        List<String> classNumbers = requestList.stream()
                .map(StudentRegisterRequest::getClassNumber)
                .filter(cn -> cn != null && !cn.isEmpty())
                .toList();

        Map<String, Long> classNumberToIdMap = new HashMap<>();
        if (!classNumbers.isEmpty()) {
            List<com.psychological.pmpinformationmanagement.domain.po.Class> classes = classMapper.selectList(
                    new LambdaQueryWrapper<com.psychological.pmpinformationmanagement.domain.po.Class>()
                            .in(com.psychological.pmpinformationmanagement.domain.po.Class::getClassNumber, classNumbers));
            for (com.psychological.pmpinformationmanagement.domain.po.Class clazz : classes) {
                classNumberToIdMap.put(clazz.getClassNumber(), clazz.getId());
            }
        }

        // 查询所有学期，用于匹配入学时间
        List<Semester> allSemesters = semesterMapper.selectList(null);

        List<Student> students = new ArrayList<>();
        for (int i = 0; i < requestList.size(); i++) {
            StudentRegisterRequest req = requestList.get(i);
            Long userId = userIds.get(i);
            
            Student student = new Student();
            student.setUserId(userId);
            student.setClassId(classNumberToIdMap.get(req.getClassNumber()));
            student.setIsKeyFocus(false);

            // 解析入学时间并匹配学期
            if (req.getEnrollmentTime() != null && !req.getEnrollmentTime().isEmpty()) {
                try {
                    LocalDate enrollmentDate = LocalDate.parse(req.getEnrollmentTime().trim());
                    // 查找入学日期所在学期（startTime <= enrollmentDate <= endTime）
                    Long matchedSemesterId = null;
                    for (Semester semester : allSemesters) {
                        if (semester.getStartTime() != null && semester.getEndTime() != null
                                && !enrollmentDate.isBefore(semester.getStartTime())
                                && !enrollmentDate.isAfter(semester.getEndTime())) {
                            matchedSemesterId = semester.getId();
                            break;
                        }
                    }
                    // 如果没找到包含该日期的学期，退而求其次找开始时间最接近的
                    if (matchedSemesterId == null) {
                        for (Semester semester : allSemesters) {
                            if (semester.getStartTime() != null
                                    && semester.getStartTime().getYear() == enrollmentDate.getYear()) {
                                matchedSemesterId = semester.getId();
                                break;
                            }
                        }
                    }
                    student.setSemesterId(matchedSemesterId);
                } catch (Exception e) {
                    // 日期解析失败，semesterId 留空
                }
            }
            
            students.add(student);
        }

        saveBatch(students);
    }

    @Override
    @RequireRole({RoleEnum.COUNSELOR, RoleEnum.SCHOOL_ADMIN})
    public IPage<StudentVO> pageStudents(Integer page, Integer size, String studentNo, String studentName, Long classId, Boolean isKeyFocus) {
        Page<Student> pageParam = new Page<>(page, size);
        RoleEnum role = RoleEnum.of(UserContext.getRoleId());
        if (RoleEnum.SCHOOL_ADMIN.equals(role)) {
            return pageStudentsForAdmin(pageParam, studentNo, studentName, classId, isKeyFocus);
        } else if (RoleEnum.COUNSELOR.equals(role)) {
            return pageStudentsForInstructor(pageParam, studentNo, studentName, classId, isKeyFocus);
        }
        return pageStudentsForInstructor(pageParam, studentNo, studentName, classId, isKeyFocus);
    }

    private IPage<StudentVO> pageStudentsForAdmin(Page<Student> pageParam, String studentNo, String studentName, Long classId, Boolean isKeyFocus) {
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();

        if (classId != null) {
            queryWrapper.eq(Student::getClassId, classId);
        }
        if (isKeyFocus != null) {
            queryWrapper.eq(Student::getIsKeyFocus, isKeyFocus);
        }

        IPage<Student> result = page(pageParam, queryWrapper);
        
        // 批量获取用户信息
        List<Long> userIds = result.getRecords().stream()
                .map(Student::getUserId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, UserInfoDTO> userInfoMap = batchGetUserInfo(userIds);

        // 过滤：如果有学号或姓名筛选，在内存中过滤
        IPage<StudentVO> voPage = result.convert(po -> convertToVO(po, userInfoMap));
        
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

    private IPage<StudentVO> pageStudentsForInstructor(Page<Student> pageParam, String studentNo, String studentName, Long classId, Boolean isKeyFocus) {
        UserInfoDTO currentUserInfo = userRemoteService.getCurrentUserInfo();
        if (currentUserInfo == null) {
            throw new UnauthorizedException("未授权");
        }

        Instructor instructor = instructorMapper.selectOne(
                new LambdaQueryWrapper<Instructor>()
                        .eq(Instructor::getUserId, currentUserInfo.getId()));
        if (instructor == null) {
            return new Page<>(pageParam.getCurrent(), pageParam.getSize());
        }

        List<Class> classes = classMapper.selectList(
                new LambdaQueryWrapper<Class>()
                        .eq(Class::getInstructorId, instructor.getId()));
        if (classes.isEmpty()) {
            return new Page<>(pageParam.getCurrent(), pageParam.getSize());
        }

        List<Long> classIds = classes.stream()
                .map(Class::getId)
                .toList();

        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Student::getClassId, classIds);

        if (classId != null) {
            queryWrapper.eq(Student::getClassId, classId);
        }
        if (isKeyFocus != null) {
            queryWrapper.eq(Student::getIsKeyFocus, isKeyFocus);
        }

        IPage<Student> result = page(pageParam, queryWrapper);
        
        // 批量获取用户信息
        List<Long> userIds = result.getRecords().stream()
                .map(Student::getUserId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, UserInfoDTO> userInfoMap = batchGetUserInfo(userIds);

        IPage<StudentVO> voPage = result.convert(po -> convertToVO(po, userInfoMap));
        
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

    private UserInfoDTO getUserInfo(Long userId) {
        if (userId == null) {
            return null;
        }
        List<UserInfoDTO> list = userRemoteService.getUsersByIds(List.of(userId));
        return list != null && !list.isEmpty() ? list.get(0) : null;
    }

    @Override
    public StudentInfoDTO getStudentInfoByUserId(Long userId) {
        Student student = lambdaQuery()
                .eq(Student::getUserId, userId)
                .one();
        
        if (student == null) {
            return null;
        }

        StudentInfoDTO dto = new StudentInfoDTO();
        dto.setId(student.getId());
        dto.setClassId(student.getClassId());
        dto.setIsKeyFocus(student.getIsKeyFocus());
        dto.setCreateTime(student.getCreateTime());

        // 从远程服务获取用户信息
        UserInfoDTO userInfo = getUserInfo(student.getUserId());
        if (userInfo != null) {
            dto.setStudentNo(userInfo.getAccount());
            dto.setStudentName(userInfo.getRealName());
            dto.setGender(userInfo.getGender() != null ? userInfo.getGender().getValue() : null);
            dto.setPhoneNumber(userInfo.getPhoneNumber());
        }

        if (student.getSemesterId() != null) {
            Semester semester = semesterMapper.selectById(student.getSemesterId());
            if (semester != null) {
                dto.setEnrollmentTime(semester.getStartTime());
            }
        }

        if (student.getClassId() != null) {
            com.psychological.pmpinformationmanagement.domain.po.Class clazz = classMapper.selectById(student.getClassId());
            if (clazz != null) {
                dto.setClassName(clazz.getClassName());
            }
        }

        return dto;
    }

    @Override
    public StudentVO getStudentInfo(Long userId) {
        Student student = lambdaQuery()
                .eq(Student::getUserId, userId)
                .one();
        
        if (student == null) {
            return null;
        }

        UserInfoDTO userInfo = getUserInfo(student.getUserId());
        StudentVO vo = convertToVO(student, userInfo != null ? Map.of(student.getUserId(), userInfo) : new HashMap<>());
        return vo;
    }

    @Override
    public StudentDetailDTO getCurrentStudentDetail(String studentNo) {
        if (studentNo == null || studentNo.trim().isEmpty()) {
            return null;
        }
        
        UserInfoDTO userInfo = null;
        try {
            userInfo = userRemoteService.getUserByAccount(studentNo);
        } catch (Exception e) {
            log.error("根据学号查询用户信息失败, studentNo={}", studentNo, e);
            
        }
        
        Student student = null;
        if (userInfo != null) {
            student = lambdaQuery().eq(Student::getUserId, userInfo.getId()).one();
        }
        
        if (student == null) {
            log.warn("未找到学生记录, studentNo={}, userInfo={}", studentNo, userInfo);
            return null;
        }

        StudentDetailDTO dto = new StudentDetailDTO();
        dto.setUserId(student.getUserId());
        dto.setIsKeyFocus(student.getIsKeyFocus());
        dto.setIsHistoryKeyFocus(student.getIsHistoryKeyFocus());
        dto.setCreateTime(student.getCreateTime());

        // 从远程服务获取用户信息填充
        UserInfoDTO finalUserInfo = userInfo;
        if (finalUserInfo == null) {
            finalUserInfo = getUserInfo(student.getUserId());
        }
        if (finalUserInfo != null) {
            dto.setStudentNo(finalUserInfo.getAccount());
            dto.setStudentName(finalUserInfo.getRealName());
            dto.setGender(finalUserInfo.getGender() != null ? finalUserInfo.getGender().getValue() : null);
            dto.setPhoneNumber(finalUserInfo.getPhoneNumber());
        }

        if (student.getSemesterId() != null) {
            Semester semester = semesterMapper.selectById(student.getSemesterId());
            if (semester != null) {
                dto.setEnrollmentTime(semester.getStartTime());
            }
        }

        if (student.getClassId() != null) {
            Class aClass = classMapper.selectById(student.getClassId());
            if (aClass != null) {
                dto.setClassName(aClass.getClassName());
            }
        }

        return dto;
    }

    @Override
    public SemesterWeekOptionVO getSemesterWeekOptions(String studentNo) {
        UserInfoDTO userInfo = null;
        try {
            userInfo = userRemoteService.getUserByAccount(studentNo);
        } catch (Exception e) {
            // 忽略
        }
        
        Student student = null;
        if (userInfo != null) {
            student = lambdaQuery()
                    .eq(Student::getUserId, userInfo.getId())
                    .select(Student::getSemesterId)
                    .one();
        }

        SemesterWeekOptionVO vo = new SemesterWeekOptionVO();
        List<String> semesters = new ArrayList<>();
        List<String> weeks = new ArrayList<>();
        List<LocalDate[]> semesterRanges = new ArrayList<>();

        LocalDate enrollmentDate = null;
        if (student != null && student.getSemesterId() != null) {
            Semester semester = semesterMapper.selectById(student.getSemesterId());
            if (semester != null) {
                enrollmentDate = semester.getStartTime();
            }
        }

        if (enrollmentDate != null) {
            int enrollYear = enrollmentDate.getYear();
            Month enrollMonth = enrollmentDate.getMonth();

            int startYear = enrollYear;
            if (enrollMonth.getValue() >= 9) {
                startYear = enrollYear;
            } else if (enrollMonth.getValue() >= 3) {
                startYear = enrollYear;
            }

            for (int year = 0; year < 4; year++) {
                int currentYear = startYear + year;
                // 秋季学期用9月标识，春季学期用3月标识
                String fallSemester = currentYear + "-9";
                String springSemester = currentYear + "-3";
                semesters.add(fallSemester);
                semesters.add(springSemester);

                LocalDate fallStart = LocalDate.of(currentYear, 9, 1);
                LocalDate fallEnd = LocalDate.of(currentYear + 1, 1, 15);
                semesterRanges.add(new LocalDate[]{fallStart, fallEnd});

                LocalDate springStart = LocalDate.of(currentYear, 3, 1);
                LocalDate springEnd = LocalDate.of(currentYear, 7, 15);
                semesterRanges.add(new LocalDate[]{springStart, springEnd});
            }

            for (int week = 1; week <= 20; week++) {
                weeks.add("第" + week + "周");
            }

            LocalDate today = LocalDate.now();
            String defaultSemester = semesters.get(semesters.size() - 1);
            String defaultWeek = weeks.get(0);

            for (int i = 0; i < semesterRanges.size(); i++) {
                LocalDate[] range = semesterRanges.get(i);
                if (!today.isBefore(range[0]) && !today.isAfter(range[1])) {
                    defaultSemester = semesters.get(i);
                    
                    // 找到学期开始日期所在周的周一
                    LocalDate startDate = range[0];
                    int dayOfWeekValue = startDate.getDayOfWeek().getValue();
                    LocalDate firstMonday = startDate.minusDays(dayOfWeekValue - 1);
                    
                    long daysBetween = ChronoUnit.DAYS.between(firstMonday, today);
                    int weekNumber = (int) (daysBetween / 7) + 1;
                    weekNumber = Math.min(Math.max(weekNumber, 1), 20);
                    defaultWeek = "第" + weekNumber + "周";
                    break;
                }
            }

            vo.setDefaultSemester(defaultSemester);
            vo.setDefaultWeek(defaultWeek);
        }

        vo.setSemesters(semesters);
        vo.setWeeks(weeks);
        return vo;
    }

    @Override
    public StudentInfoDTO getStudentInfoDTO(String studentNo) {
        UserInfoDTO userInfo = null;
        try {
            userInfo = userRemoteService.getUserByAccount(studentNo);
        } catch (Exception e) {
            log.error("根据学号查询用户信息失败, studentNo={}", studentNo, e);
        }
        
        if (userInfo == null) {
            log.warn("未找到用户信息, studentNo={}", studentNo);
            return null;
        }
        
        Student student = lambdaQuery().eq(Student::getUserId, userInfo.getId()).select(Student::getId).one();
        if (student == null) {
            return null;
        }
        
        StudentInfoDTO dto = new StudentInfoDTO();
        dto.setId(student.getId());
        dto.setStudentNo(userInfo.getAccount());
        dto.setStudentName(userInfo.getRealName());
        dto.setGender(userInfo.getGender() != null ? userInfo.getGender().getValue() : null);
        dto.setPhoneNumber(userInfo.getPhoneNumber());
        return dto;
    }

    @Override
    public void setKeyFocus(String studentNo, Boolean isKeyFocus) {
        UserInfoDTO userInfo = null;
        try {
            userInfo = userRemoteService.getUserByAccount(studentNo);
        } catch (Exception e) {
            // 忽略
        }
        
        if (userInfo == null) {
            return;
        }
        
        Student student = lambdaQuery().eq(Student::getUserId, userInfo.getId()).one();
        if (student != null) {
            student.setIsKeyFocus(isKeyFocus);
            updateById(student);
        }
    }

    @Override
    public void updateKeyFocusWithHistory(String studentNo, Boolean isKeyFocus) {
        UserInfoDTO userInfo = null;
        try {
            userInfo = userRemoteService.getUserByAccount(studentNo);
        } catch (Exception e) {
            // 忽略
        }
        
        if (userInfo == null) {
            return;
        }
        
        Student student = lambdaQuery().eq(Student::getUserId, userInfo.getId()).one();
        if (student == null) {
            return;
        }

        // 更新当前重点关注状态
        student.setIsKeyFocus(isKeyFocus);
        // 无条件设置历史重点关注记录为true
        student.setIsHistoryKeyFocus(1);
        updateById(student);

        // 设置为重点关注时，需要同步远程的 AdditionalInfoOfKeyFocus 记录
        if (Boolean.TRUE.equals(isKeyFocus)) {
            AdditionalInfoOfKeyFocusDTO existing = null;
            try {
                existing = keyFocusRemoteService.getByStudentId(student.getId());
            } catch (Exception e) {
                // 查询失败，忽略
            }

            if (existing == null) {
                // 没有记录，调用添加方法
                AddKeyFocusDTO addDTO = new AddKeyFocusDTO();
                addDTO.setStudentId(student.getId());
                addDTO.setDescription("");
                try {
                    keyFocusRemoteService.addKeyFocus(addDTO);
                } catch (Exception e) {
                    // 远程调用失败，忽略
                }
            } else {
                // 历史关注对象再次被关注，调用更新方法（保留原有数据）
                UpdateKeyFocusInfoDTO updateDTO = new UpdateKeyFocusInfoDTO();
                updateDTO.setStudentNo(studentNo);
                updateDTO.setDescription(existing.getDescription());
                updateDTO.setBasicInformation(existing.getBasicInformation());
                updateDTO.setConsultationIntention(existing.getConsultationIntention());
                try {
                    keyFocusRemoteService.updateKeyFocusInfo(updateDTO);
                } catch (Exception e) {
                    // 远程调用失败，忽略
                }
            }
        }
        // 取消重点关注时不删除远程数据，保留历史记录
    }

    @Override
    public StudentVO convertToVO(Student po) {
        return convertToVO(po, new HashMap<>());
    }

    private StudentVO convertToVO(Student po, Map<Long, UserInfoDTO> userInfoMap) {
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
            Class clazz = classMapper.selectById(po.getClassId());
            if (clazz != null) {
                vo.setClassName(clazz.getClassName());
            }
        }

        return vo;
    }

    @Override
    public SemesterListVO getFutureSemestersByStudentNo(String studentNo) {
        UserInfoDTO userInfo = null;
        try {
            userInfo = userRemoteService.getUserByAccount(studentNo);
        } catch (Exception e) {
            // 忽略
        }
        
        Student student = null;
        if (userInfo != null) {
            student = lambdaQuery()
                    .eq(Student::getUserId, userInfo.getId())
                    .select(Student::getSemesterId)
                    .one();
        }

        if (student == null || student.getSemesterId() == null) {
            return new com.psychological.pmpinformationmanagement.domain.vo.SemesterListVO(List.of(), null);
        }

        // 获取入学学期信息
        Semester enrollmentSemester = semesterMapper.selectById(student.getSemesterId());
        if (enrollmentSemester == null) {
            return new com.psychological.pmpinformationmanagement.domain.vo.SemesterListVO(List.of(), null);
        }

        // 获取入学学期的开始时间
        LocalDate enrollmentStartTime = enrollmentSemester.getStartTime();

        // 使用分页查询获取前8个学期（大学4年制 = 8个学期）
        Page<Semester> page = new Page<>(1, 8);
        IPage<Semester> semesterPage = semesterMapper.selectPage(page, new LambdaQueryWrapper<Semester>()
                .ge(Semester::getStartTime, enrollmentStartTime)
                .orderByAsc(Semester::getStartTime));

        List<Semester> semesterList = semesterPage.getRecords();
        if (semesterList.isEmpty()) {
            return new com.psychological.pmpinformationmanagement.domain.vo.SemesterListVO(List.of(), null);
        }

        // 计算默认学期ID：当前时间所在学期或最晚的学期
        LocalDate now = LocalDate.now();
        Long defaultSemesterId = semesterList.stream()
                .filter(s -> !now.isBefore(s.getStartTime()) && !now.isAfter(s.getEndTime()))
                .findFirst()
                .map(Semester::getId)
                .orElse(semesterList.get(semesterList.size() - 1).getId());

        // 转换为VO列表
        List<com.psychological.pmpinformationmanagement.domain.vo.SemesterVO> semesterVOList = semesterList.stream()
                .map(semester -> {
                    com.psychological.pmpinformationmanagement.domain.vo.SemesterVO vo = new com.psychological.pmpinformationmanagement.domain.vo.SemesterVO();
                    vo.setId(semester.getId());
                    vo.setSemesterName(semester.getSemesterName());
                    vo.setTotalWeeks(semester.getTotalWeeks());
                    return vo;
                })
                .toList();

        return new com.psychological.pmpinformationmanagement.domain.vo.SemesterListVO(semesterVOList, defaultSemesterId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudentVO updateStudent(String studentNo, StudentUpdateRequest request) {
        UserInfoDTO userInfo = userRemoteService.getUserByAccount(studentNo);
        if (userInfo == null) {
            throw new com.psychological.common.core.exception.BadRequestException("学生不存在，学号：" + studentNo);
        }

        Student student = lambdaQuery()
                .eq(Student::getUserId, userInfo.getId())
                .one();
        if (student == null) {
            throw new com.psychological.common.core.exception.BadRequestException("学生信息不存在，学号：" + studentNo);
        }

        // 更新本微服务字段
        if (request.getClassId() != null) {
            student.setClassId(request.getClassId());
        } else if (request.getClassNumber() != null && !request.getClassNumber().isEmpty()) {
            Class clazz = classMapper.selectOne(
                    new LambdaQueryWrapper<Class>()
                            .eq(Class::getClassNumber, request.getClassNumber())
            );
            if (clazz == null) {
                throw new com.psychological.common.core.exception.BadRequestException("班级不存在，编号：" + request.getClassNumber());
            }
            student.setClassId(clazz.getId());
        }

        if (request.getSemesterId() != null) {
            student.setSemesterId(request.getSemesterId());
        }

        updateById(student);

        // 更新user表字段（姓名、手机号、性别）
        boolean needUpdateUser = false;
        com.psychological.common.api.dto.UserUpdateDTO userUpdateDTO = new com.psychological.common.api.dto.UserUpdateDTO();
        userUpdateDTO.setId(userInfo.getId());
        userUpdateDTO.setAccount(studentNo);

        if (request.getStudentName() != null && !request.getStudentName().isEmpty()) {
            userUpdateDTO.setRealName(request.getStudentName());
            needUpdateUser = true;
        }
        if (request.getPhoneNumber() != null) {
            userUpdateDTO.setPhoneNumber(request.getPhoneNumber());
            needUpdateUser = true;
        }
        if (request.getGender() != null) {
            userUpdateDTO.setGender(request.getGender() == 1
                    ? com.psychological.common.web.enums.GenderEnum.MALE
                    : com.psychological.common.web.enums.GenderEnum.FEMALE);
            needUpdateUser = true;
        }

        if (needUpdateUser) {
            userRemoteService.updateUsers(List.of(userUpdateDTO), RoleEnum.STUDENT);
        }

        return convertToVO(student);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStudent(String studentNo) {
        UserInfoDTO userInfo = userRemoteService.getUserByAccount(studentNo);
        if (userInfo == null) {
            throw new com.psychological.common.core.exception.BadRequestException("学生不存在，学号：" + studentNo);
        }

        Student student = lambdaQuery()
                .eq(Student::getUserId, userInfo.getId())
                .one();
        if (student == null) {
            throw new com.psychological.common.core.exception.BadRequestException("学生信息不存在，学号：" + studentNo);
        }

        removeById(student.getId());
    }
}
