package com.psychological.pmpinformationmanagement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.common.api.feign.UserRemoteService;

import com.psychological.common.core.exception.UnauthorizedException;
import com.psychological.common.web.annotation.RequireRole;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpinformationmanagement.domain.dto.StudentDetailDTO;
import com.psychological.pmpinformationmanagement.domain.po.Class;
import com.psychological.pmpinformationmanagement.domain.po.Instructor;
import com.psychological.pmpinformationmanagement.domain.po.Student;
import com.psychological.pmpinformationmanagement.domain.req.StudentRegisterRequest;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.pmpinformationmanagement.domain.vo.StudentVO;
import com.psychological.pmpinformationmanagement.domain.vo.SemesterWeekOptionVO;
import com.psychological.pmpinformationmanagement.mapper.ClassMapper;
import com.psychological.pmpinformationmanagement.mapper.InstructorMapper;
import com.psychological.pmpinformationmanagement.mapper.StudentMapper;
import com.psychological.pmpinformationmanagement.service.IStudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements IStudentService {

    private final UserRemoteService userRemoteService;
    private final ClassMapper classMapper;
    private final InstructorMapper instructorMapper;

    @Override
    @Transactional
    @RequireRole({RoleEnum.COUNSELOR, RoleEnum.SCHOOL_ADMIN})
    public void registerStudents(List<StudentRegisterRequest> requestList) {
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

        List<Student> students = requestList.stream().map(req -> {
            Student student = new Student();
            student.setStudentNo(req.getStudentNo());
            student.setStudentName(req.getStudentName());
            student.setGender(req.getGender() == com.psychological.common.web.enums.GenderEnum.MALE ? 1 : 0);
            student.setPhoneNumber(req.getPhoneNumber());
            student.setClassId(classNumberToIdMap.get(req.getClassNumber()));
            student.setEnrollmentTime(req.getEnrollmentTime());
            student.setIsKeyFocus(false);
            return student;
        }).toList();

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

        if (studentNo != null && !studentNo.isEmpty()) {
            queryWrapper.like(Student::getStudentNo, studentNo);
        }
        if (studentName != null && !studentName.isEmpty()) {
            queryWrapper.like(Student::getStudentName, studentName);
        }
        if (classId != null) {
            queryWrapper.eq(Student::getClassId, classId);
        }
        if (isKeyFocus != null) {
            queryWrapper.eq(Student::getIsKeyFocus, isKeyFocus);
        }

        IPage<Student> result = page(pageParam, queryWrapper);
        return result.convert(this::convertToVO);
    }

    private IPage<StudentVO> pageStudentsForInstructor(Page<Student> pageParam, String studentNo, String studentName, Long classId, Boolean isKeyFocus) {
        UserInfoDTO currentUserInfo = userRemoteService.getCurrentUserInfo();
        if (currentUserInfo == null) {
            throw new UnauthorizedException("未授权");
        }

        Instructor instructor = instructorMapper.selectOne(
                new LambdaQueryWrapper<Instructor>()
                        .eq(Instructor::getInstructorNo, currentUserInfo.getAccount()));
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

        if (studentNo != null && !studentNo.isEmpty()) {
            queryWrapper.like(Student::getStudentNo, studentNo);
        }
        if (studentName != null && !studentName.isEmpty()) {
            queryWrapper.like(Student::getStudentName, studentName);
        }
        if (classId != null) {
            queryWrapper.eq(Student::getClassId, classId);
        }
        if (isKeyFocus != null) {
            queryWrapper.eq(Student::getIsKeyFocus, isKeyFocus);
        }

        IPage<Student> result = page(pageParam, queryWrapper);
        return result.convert(this::convertToVO);
    }

    @Override
    public StudentInfoDTO getStudentInfoByUserId(Long userId) {
        UserInfoDTO currentUserInfo = userRemoteService.getCurrentUserInfo();
        String account = currentUserInfo.getAccount();
        Student student = lambdaQuery()
                .eq(Student::getStudentNo, account)
                .one();
        
        if (student == null) {
            return null;
        }

        StudentInfoDTO dto = new StudentInfoDTO();
        dto.setId(student.getId());
        dto.setStudentNo(student.getStudentNo());
        dto.setStudentName(student.getStudentName());
        dto.setGender(student.getGender());
        dto.setPhoneNumber(student.getPhoneNumber());
        dto.setClassId(student.getClassId());
        dto.setEnrollmentTime(student.getEnrollmentTime());
        dto.setIsKeyFocus(student.getIsKeyFocus());
        dto.setCreateTime(student.getCreateTime());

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
                .eq(Student::getId, userId)
                .one();
        
        if (student == null) {
            return null;
        }

        StudentVO vo = new StudentVO();
        vo.setStudentNo(student.getStudentNo());
        vo.setStudentName(student.getStudentName());
        vo.setGender(student.getGender());
        vo.setPhoneNumber(student.getPhoneNumber());
        vo.setClassId(student.getClassId() != null ? String.valueOf(student.getClassId()) : null);
        vo.setEnrollmentTime(student.getEnrollmentTime());
        vo.setIsKeyFocus(student.getIsKeyFocus());
        vo.setCreateTime(student.getCreateTime());

        if (student.getClassId() != null) {
            com.psychological.pmpinformationmanagement.domain.po.Class clazz = classMapper.selectById(student.getClassId());
            if (clazz != null) {
                vo.setClassName(clazz.getClassName());
            }
        }

        return vo;
    }

    @Override
    public StudentDetailDTO getCurrentStudentDetail(String studentNo) {
        Student one = lambdaQuery().eq(Student::getStudentNo, studentNo).one();
        if (one == null) {
            return null;
        }

        StudentDetailDTO dto = new StudentDetailDTO();
        dto.setStudentNo(one.getStudentNo());
        dto.setStudentName(one.getStudentName());
        dto.setGender(one.getGender());
        dto.setPhoneNumber(one.getPhoneNumber());
        dto.setEnrollmentTime(one.getEnrollmentTime());
        dto.setIsKeyFocus(one.getIsKeyFocus());
        dto.setCreateTime(one.getCreateTime());

        if (one.getClassId() != null) {
            Class aClass = classMapper.selectById(one.getClassId());
            if (aClass != null) {
                dto.setClassName(aClass.getClassName());
            }
        }

        return dto;
    }

    @Override
    public SemesterWeekOptionVO getSemesterWeekOptions(String studentNo) {
        Student student = lambdaQuery()
                .eq(Student::getStudentNo, studentNo)
                .select(Student::getEnrollmentTime)
                .one();

        SemesterWeekOptionVO vo = new SemesterWeekOptionVO();
        List<String> semesters = new ArrayList<>();
        List<String> weeks = new ArrayList<>();
        List<LocalDate[]> semesterRanges = new ArrayList<>();

        if (student != null && student.getEnrollmentTime() != null) {
            LocalDate enrollmentDate = student.getEnrollmentTime();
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
        Student one = lambdaQuery().eq(Student::getStudentNo, studentNo).select(Student::getId).one();
        StudentInfoDTO dto = new StudentInfoDTO();
        dto.setId(one.getId());
        return dto;
    }

    @Override
    public void setKeyFocus(String studentNo, Boolean isKeyFocus) {
        Student student = lambdaQuery().eq(Student::getStudentNo, studentNo).one();
        if (student != null) {
            student.setIsKeyFocus(isKeyFocus);
            updateById(student);
        }
    }

    @Override
    public StudentVO convertToVO(Student po) {
        StudentVO vo = new StudentVO();
        vo.setStudentNo(po.getStudentNo());
        vo.setStudentName(po.getStudentName());
        vo.setGender(po.getGender());
        vo.setPhoneNumber(po.getPhoneNumber());
        vo.setClassId(po.getClassId() != null ? String.valueOf(po.getClassId()) : null);
        vo.setEnrollmentTime(po.getEnrollmentTime());
        vo.setIsKeyFocus(po.getIsKeyFocus());
        vo.setCreateTime(po.getCreateTime());

        // 填充班级名称
        if (po.getClassId() != null) {
            Class clazz = classMapper.selectById(po.getClassId());
            if (clazz != null) {
                vo.setClassName(clazz.getClassName());
            }
        }

        return vo;
    }
}
