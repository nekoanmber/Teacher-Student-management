package com.itheima.service.impl;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.mapper.ClazzMapper;
import com.itheima.pojo.Clazz;
import com.itheima.pojo.Emp;
import com.itheima.pojo.PageResult;
import com.itheima.service.ClazzService;
import com.itheima.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClazzServiceImpl extends ServiceImpl<ClazzMapper, Clazz> implements ClazzService {
    @Autowired
    private EmpService empService;

    /**
     * 查询班级列表
     *
     * @param name     班级名称
     * @param begin    开始时间
     * @param end      结束时间
     * @param page     页码
     * @param pageSize 每页记录数
     * @return
     */
    @Override
    public PageResult<Clazz> getPageResult(String name, LocalDate begin, LocalDate end, int page, int pageSize) {
        Page<Clazz> clazzPage = new Page<>(page, pageSize);
        clazzPage.addOrder(OrderItem.desc("update_time"));

        clazzPage = lambdaQuery().like(name != null && name != "", Clazz::getName, name)
                .between(begin != null && end != null, Clazz::getBeginDate, begin, end)
                .page(clazzPage);

        List<Clazz> clazzs = clazzPage.getRecords();
        List<Integer> masterIds = clazzs.stream().map(Clazz::getMasterId).toList();

        if(!clazzs.isEmpty()){
            List<Emp> masterList = empService.listByIds(masterIds);

            clazzs.forEach(clazz -> {
                masterList.forEach(emp -> {
                    if(clazz.getMasterId() != null && clazz.getMasterId().equals(emp.getId())){
                        clazz.setMasterName(emp.getName());
                    }
                });

                //Status状态逻辑代码
                clazz.setStatus(clazz.getEndDate().isAfter(LocalDate.now()) ? "正常" : "已毕业");

            });

        }
        return new PageResult<>(clazzPage.getTotal(), clazzs);
    }

    /**
     * 新增班级信息
     *
     * @param clazz
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveClass(Clazz clazz) {
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setUpdateTime(LocalDateTime.now());
        save(clazz);
    }

    /**
     * 修改班级信息
     *
     * @param clazz
     */
    @Override
    public void updateClass(Clazz clazz) {
        clazz.setUpdateTime(LocalDateTime.now());
        updateById(clazz);
    }
}
