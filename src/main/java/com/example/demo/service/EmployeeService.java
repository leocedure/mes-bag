package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.EmployeeMapper;
import com.example.demo.pojo.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /** 分页查询，可按工号、部门、状态过滤 */
    public IPage<Employee> pageQuery(Integer pageNum, Integer pageSize, String employeeNo, String deptName, String status) {
        Page<Employee> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        if (employeeNo != null && !employeeNo.isBlank()) {
            wrapper.eq(Employee::getEmployeeNo, employeeNo);
        }
        if (deptName != null && !deptName.isBlank()) {
            wrapper.eq(Employee::getDeptName, deptName);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(Employee::getStatus, status);
        }
        wrapper.orderByAsc(Employee::getEmployeeNo);
        return employeeMapper.selectPage(page, wrapper);
    }

    /** 全部员工，供派工下拉选择 */
    public List<Employee> listAll() {
        return employeeMapper.selectList(new LambdaQueryWrapper<Employee>()
                .orderByAsc(Employee::getEmployeeNo));
    }

    public Employee getByEmployeeNo(String employeeNo) {
        Employee employee = employeeMapper.selectOne(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getEmployeeNo, employeeNo));
        if (employee == null) {
            throw new BusinessException(404, "员工不存在：" + employeeNo);
        }
        return employee;
    }

    /** 新增，校验工号唯一 */
    public void create(Employee employee) {
        if (employee.getEmployeeNo() == null || employee.getEmployeeNo().isBlank()) {
            throw new BusinessException(400, "员工工号不能为空");
        }
        if (employee.getEmployeeName() == null || employee.getEmployeeName().isBlank()) {
            throw new BusinessException(400, "员工姓名不能为空");
        }
        Long dup = employeeMapper.selectCount(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getEmployeeNo, employee.getEmployeeNo()));
        if (dup != null && dup > 0) {
            throw new BusinessException(409, "员工工号已存在：" + employee.getEmployeeNo());
        }
        if (employee.getStatus() == null || employee.getStatus().isBlank()) {
            employee.setStatus("在职");
        }
        employeeMapper.insert(employee);
    }

    /** 修改 */
    public void update(Long id, Employee employee) {
        Employee exist = employeeMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(404, "员工不存在，id = " + id);
        }
        employee.setId(id);
        employeeMapper.updateById(employee);
    }

    /** 删除 */
    public void delete(Long id) {
        Employee exist = employeeMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(404, "员工不存在，id = " + id);
        }
        employeeMapper.deleteById(id);
    }
}
