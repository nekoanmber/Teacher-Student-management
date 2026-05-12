package com.itheima.service.impl;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.mapper.StudentMapper;
import com.itheima.pojo.Clazz;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.Student;
import com.itheima.pojo.StudentQueryParam;
import com.itheima.service.ClazzService;
import com.itheima.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {
    @Autowired
    private ClazzService clazzService;

    /**
     * 查询学生列表
     *
     * @param student
     * @return
     */
    @Override
    public PageResult<Student> getPageResult(StudentQueryParam student) {
        Page<Student> studentPage = new Page<>(student.getPage(), student.getPageSize());
        studentPage.addOrder(OrderItem.desc("update_time"));

        studentPage = lambdaQuery().like(student.getName()!=null && !student.getName().isEmpty(), Student::getName, student.getName())
                .eq(student.getDegree()!=null,Student::getDegree, student.getDegree())
                .eq(student.getClazzId()!=null,Student::getClazzId, student.getClazzId())
                .page(studentPage);

        List<Student> studentList = studentPage.getRecords();
        List<Integer> classIds = studentList.stream().map(Student::getClazzId).toList();

        if(!studentList.isEmpty()){
            List<Clazz> clazzList = clazzService.listByIds(classIds);
            studentList.forEach(Stu -> {
                clazzList.forEach(clazz -> {
                    if(Stu.getClazzId().equals(clazz.getId())){
                        Stu.setClazzName(clazz.getName());
                    }
                });
            });
        }

        return new PageResult<>(studentPage.getTotal(), studentList);
    }

    /**
     * 新增学生信息
     *
     * @param student
     */
    @Override
    public void saveStudent(Student student) {
        student.setCreateTime(LocalDateTime.now());
        student.setUpdateTime(LocalDateTime.now());
        save(student);
    }

    /**
     * 扣除学生分数
     *
     * @param id
     * @param score
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void violation(Integer id, Integer score) {
        Student stu = getById(id);
        stu.setViolationCount((short) (stu.getViolationCount()+1));
        stu.setViolationScore((short) (stu.getViolationScore()+score));
        updateById(stu);
    }
}
