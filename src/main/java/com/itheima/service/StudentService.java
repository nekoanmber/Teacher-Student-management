package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.Student;
import com.itheima.pojo.StudentQueryParam;

public interface StudentService extends IService<Student> {
    /**
     * 查询学生列表
     * @param student
     * @return
     */
    PageResult<Student> getPageResult(StudentQueryParam student);

    /**
     * 新增学生信息
     * @param student
     */
    void saveStudent(Student student);

    /**
     * 扣除学生分数
     * @param id
     * @param score
     */
    void violation(Integer id, Integer score);
}
