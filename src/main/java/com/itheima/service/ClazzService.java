package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.pojo.Clazz;
import com.itheima.pojo.PageResult;

import java.time.LocalDate;

public interface ClazzService extends IService<Clazz> {
    /**
     * 查询班级列表
     *
     * @param name       班级名称
     * @param begin      开始时间
     * @param end        结束时间
     * @param page       页码
     * @param pageSize   每页记录数
     * @return
     */
    PageResult<Clazz> getPageResult(String name, LocalDate begin, LocalDate end, int page, int pageSize);

    /**
     * 新增班级信息
     * @param clazz
     */
    void saveClass(Clazz clazz);

    /**
     * 修改班级信息
     * @param clazz
     */
    void updateClass(Clazz clazz);
}
