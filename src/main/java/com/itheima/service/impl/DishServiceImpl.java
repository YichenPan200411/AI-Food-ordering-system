package com.itheima.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.dto.DishDto;
import com.itheima.entity.Dish;
import com.itheima.entity.DishFlavor;
import com.itheima.mapper.DishMapper;
import com.itheima.service.DishFlavorService;
import com.itheima.service.DishService;
import doc.DishDocument;
import doc.DishDocumentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    @Autowired
    private DishFlavorService dishFlavorService;

    @Autowired
    private DishDocumentRepository dishSearchRepository;
    @Autowired
    private DishDocumentRepository dishDocumentRepository;

    @Override
    public List<DishDto> searchByKeyword(String keyword) {
        List<DishDocument> docs = dishSearchRepository.findByNameContaining(keyword);

        return docs.stream().map(doc -> {
            DishDto dto = new DishDto();
            dto.setId(doc.getId());
            dto.setName(doc.getName());
            dto.setDescription(doc.getDescription());
            dto.setTags(doc.getTags());
            dto.setSpicyLevel(doc.getSpicyLevel());
            // Optional: Fetch other fields from DB if needed (e.g., price, category, etc.)
            Dish dish = this.getById(doc.getId());
            if (dish != null) {
                BeanUtils.copyProperties(dish, dto);
            }
            return dto;
        }).collect(Collectors.toList());
    }



    /*
     * 新增菜品，同时保存对应的口味数据
     * @param dishDto
     * */
    @Transactional
    public void saveWithFlavor(DishDto dishDto) {
        //保存菜品的基本信息到菜品表dish
        this.save(dishDto);
        Long dishId = dishDto.getId(); //菜品id
        List<DishFlavor> flavors = dishDto.getFlavors();
        flavors = flavors.stream().map((item) -> {
            item.setDishId(dishId);
            return item;
        }).collect(Collectors.toList());

        DishDocument doc = new DishDocument();
        BeanUtils.copyProperties(dishDto, doc);
        dishDocumentRepository.save(doc);

        //保存菜品口味数据到菜品口味表dish_flavor
        dishFlavorService.saveBatch(flavors);

    }

    /*
     * 根据id查询菜品信息和对应的口味信息
     * @param id
     * @return
     * */
    public DishDto getByIdWithFlavor(Long id) {
        //查询菜品基本信息，从dish表查询
        Dish dish = this.getById(id);

        DishDto dishDto = new DishDto();
        BeanUtils.copyProperties(dish, dishDto);

        //查询当前菜品对应的口味信息，从dish_flavor表查询
        LambdaQueryWrapper<DishFlavor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DishFlavor::getDishId, dish.getId());
        List<DishFlavor> flavors = dishFlavorService.list(queryWrapper);
        dishDto.setFlavors(flavors);
        return dishDto;
    }

    @Override
    public void updateWithFlavor(DishDto dishDto) {
        //更新dish表基本信息
        this.updateById(dishDto);

        //清理当前菜品对应口味数据 --- dish_flavor表的delete操作
        LambdaQueryWrapper<DishFlavor> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(DishFlavor::getDishId, dishDto.getId());

        dishFlavorService.remove(queryWrapper);

        //添加当前提交过来的口味数据 --- dish_flavor表的insert操作
        List<DishFlavor> flavors= dishDto.getFlavors();

        flavors = flavors.stream().map((item) -> {
            item.setDishId(dishDto.getId());
            return item;
        }).collect(Collectors.toList());

        dishFlavorService.saveBatch(flavors);
    }
}
