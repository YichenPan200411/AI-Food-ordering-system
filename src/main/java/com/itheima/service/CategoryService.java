package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.entity.Category;
import com.itheima.entity.Employee;

public interface CategoryService extends IService<Category> {
    public void remove(Long ids);
}
