package com.psychological.pmpinformationmanagement.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpinformationmanagement.domain.po.Class;
import com.psychological.pmpinformationmanagement.domain.po.Student;
import com.baomidou.mybatisplus.extension.service.IService;
import com.psychological.pmpinformationmanagement.domain.req.ClassRegisterRequest;
import com.psychological.pmpinformationmanagement.domain.vo.ClassVO;
import com.psychological.pmpinformationmanagement.domain.vo.StudentVO;

/**
 * <p>
 * 班级表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-18
 */
public interface IClassService extends IService<Class> {

    /**
     * 获取唯一班级编号
     *
     * @return 唯一班级编号
     */
    String generateClassNumber();

    /**
     * 查询班级列表（供下拉框使用）
     *
     * @return 班级VO列表
     */
    java.util.List<ClassVO> listForSelect();

    /**
     * 管理员分页查询班级列表
     *
     * @param pageParam   分页参数
     * @param classNumber 班级编号（可选）
     * @param className   班级名称（可选）
     * @return 班级分页数据
     */
    IPage<ClassVO> pageForAdmin(Page<Class> pageParam, String classNumber, String className);

    /**
     * 辅导员分页查询所管理的班级列表
     *
     * @param pageParam     分页参数
     * @param classNumber   班级编号（可选）
     * @param className     班级名称（可选）
     * @return 班级分页数据
     */
    IPage<ClassVO> pageForInstructor(Page<Class> pageParam, String classNumber, String className);

    /**
     * 分页查询班级列表（根据当前用户角色自动选择查询方式）
     *
     * @param page         页码
     * @param size         每页大小
     * @param classNumber  班级编号（可选）
     * @param className    班级名称（可选）
     * @return 班级分页数据
     */
    IPage<ClassVO> page(Integer page, Integer size, String classNumber, String className);

    /**
     * 获取班级学生分页列表
     *
     * @param page         页码
     * @param size         每页大小
     * @param classId      班级ID
     * @param studentNo    学号（可选）
     * @param studentName  姓名（可选）
     * @return 学生分页数据
     */
    IPage<StudentVO> getClassStudents(Integer page, Integer size, Long classId, String studentNo, String studentName);

    /**
     * 创建班级
     *
     * @param request 创建请求
     * @return 创建后的班级VO
     */
    ClassVO createClass(ClassRegisterRequest request);

    /**
     * 更新班级
     *
     * @param id      班级ID
     * @param request 更新请求
     * @return 更新后的班级VO
     */
    ClassVO updateClass(Long id, ClassRegisterRequest request);

    /**
     * 转换为VO
     *
     * @param po 班级PO
     * @return 班级VO
     */
    ClassVO convertToVO(Class po);

    /**
     * 转换为学生VO
     *
     * @param po 学生PO
     * @return 学生VO
     */
    StudentVO convertToStudentVO(Student po);
}
