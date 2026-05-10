package com.itheima.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.common.JwtUtils;
import com.itheima.common.R;
import com.itheima.entity.Employee;
import com.itheima.service.EmployeeService;
import com.itheima.service.impl.EmployeeServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
// MD5 hash
import org.springframework.util.DigestUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/employee")

public class EmployeeController {

    @Autowired

    private EmployeeServiceImpl employeeService;

    @PostMapping("/login")
    public R<Map<String, String>> login(HttpServletRequest request, @RequestBody Employee employee) {
        String rawPassword = employee.getPassword();

        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getUsername, employee.getUsername());
        Employee emp = employeeService.getOne(queryWrapper);

        if (emp == null) {
            return R.error("登录失败");
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        if (emp.getPassword().startsWith("$2a$")) {
            // ✅ Normal BCrypt login
            if (!encoder.matches(rawPassword, emp.getPassword())) {
                return R.error("Wrong password");
            }
        } else {
            // 🔁 MD5 fallback
            String md5 = DigestUtils.md5DigestAsHex(rawPassword.getBytes());
            if (!md5.equals(emp.getPassword())) {
                return R.error("Wrong password");
            }

            // ✅ Password matches MD5 — upgrade it
            emp.setPassword(encoder.encode(rawPassword));
            emp.setUpdateTime(LocalDateTime.now());
            //emp.setUpdateUser(1L); // Replace if needed
            employeeService.updateById(emp);
        }

        if (emp.getStatus() == 0) {
            return R.error("账号已禁用");
        }
        //Replaced to implement JWT
        //request.getSession().setAttribute("employee", emp.getId());
        //return R.success(emp);
        String token = JwtUtils.createToken(emp.getId());
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return R.success(data);
    }


    /*Staff logout
    * */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request){
        // Getting current employee ID from the session
        Object empId = request.getSession().getAttribute("employee");

        //Logging info
        if(empId != null){
            log.info("Logging out employee with ID: {}", empId);
        } else {
            log.warn("Logout attempted, but no employee was found in session");
        }

        //request.getSession().removeAttribute("employee");
        request.getSession().invalidate();
        return R.success("Successfully logged out");
    }


    @PostMapping
    public R<String> save(HttpServletRequest request, @RequestBody Employee employee){
        log.info("新增员工，员工信息: {}", employee.toString());

        //设置初始密码，进行md5加密
        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        employee.setPassword(bCryptPasswordEncoder.encode("123456"));

        //employee.setCreateTime(LocalDateTime.now());
        //employee.setUpdateTime(LocalDateTime.now());


        //获取当前登陆用户的id
        Long empId = (Long) request.getSession().getAttribute("employee");
        //employee.setCreateUser(empId);
        //employee.setUpdateUser(empId);

        employeeService.save(employee);

        return R.success("新增员工成功");
    }

    /*
    * 员工信息分页查询
    * */
    @GetMapping("/page")
    public R<Page<Employee>> page(@RequestParam int page,
                                  @RequestParam int pageSize,
                                  @RequestParam(required = false) String name,
                                  @RequestParam(required = false) String sortField,
                                  @RequestParam(required = false) String sortedOrder) {
        log.info("page = {}, pageSize = {}, name = {}, sortField = {}, sortedOrder = {}", page, pageSize, name, sortField, sortedOrder);

        Page<Employee> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();

        if (name != null && !name.isEmpty()) {
            queryWrapper.like(Employee::getName, name);
        }

        // Sorting logic
        if ("name".equals(sortField)) {
            if ("asc".equals(sortedOrder)) {
                queryWrapper.orderByAsc(Employee::getUsername);
            } else {
                queryWrapper.orderByDesc(Employee::getUsername);
            }
        } else if ("username".equals(sortField)) {
            if ("asc".equals(sortedOrder)) {
                queryWrapper.orderByAsc(Employee::getName);
            } else {
                queryWrapper.orderByDesc(Employee::getName);
            }
        } else if ("phone".equals(sortField)) {
            if ("asc".equals(sortedOrder)) {
                queryWrapper.orderByAsc(Employee::getPhone);
            } else {
                queryWrapper.orderByDesc(Employee::getPhone);
            }
        } else {
            // Default sorting
            queryWrapper.orderByDesc(Employee::getUpdateTime);
        }

        employeeService.page(pageInfo, queryWrapper);
        return R.success(pageInfo);
    }


    @PutMapping
    public R<String> update(HttpServletRequest request, @RequestBody Employee employee) {
        log.info(employee.toString());

        long id = Thread.currentThread().getId();
        log.info("线程id为：{}", id);
        //Long empId = (Long) request.getSession().getAttribute("employee");
        //employee.setUpdateTime(LocalDateTime.now());
        //employee.setUpdateUser(empId)

        employeeService.updateById(employee);
        return R.success("员工信息修改成功");
    }

    /*
    * 根据id查询员工信息
    * @param id
    * @return
    * */
    @GetMapping("/{id}")
    public R<Employee> getById(@PathVariable Long id){
        log.info("根据id查询员工信息...");
        Employee employee = employeeService.getById(id);
        if(employee != null){
            return R.success(employee);
        }
        return R.error("没有查询到对应员工信息");
    }



}
