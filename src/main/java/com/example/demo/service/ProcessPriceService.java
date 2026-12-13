package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.ProcessPriceMapper;
import com.example.demo.pojo.ProcessPrice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProcessPriceService {

    @Autowired
    private ProcessPriceMapper processPriceMapper;

    /** 分页查询，可按工序编码、状态过滤 */
    public IPage<ProcessPrice> pageQuery(Integer pageNum, Integer pageSize, String processCode, String status) {
        Page<ProcessPrice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ProcessPrice> wrapper = new LambdaQueryWrapper<>();
        if (processCode != null && !processCode.isBlank()) {
            wrapper.eq(ProcessPrice::getProcessCode, processCode);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(ProcessPrice::getStatus, status);
        }
        wrapper.orderByAsc(ProcessPrice::getProcessCode);
        return processPriceMapper.selectPage(page, wrapper);
    }

    /** 查询全部生效单价，供下拉选择 */
    public List<ProcessPrice> listEffective() {
        return processPriceMapper.selectList(new LambdaQueryWrapper<ProcessPrice>()
                .eq(ProcessPrice::getStatus, "生效")
                .orderByAsc(ProcessPrice::getProcessCode));
    }

    /** 按工序编码查生效单价，报工/薪资核算时调用 */
    public ProcessPrice getByProcessCode(String processCode) {
        return processPriceMapper.selectOne(new LambdaQueryWrapper<ProcessPrice>()
                .eq(ProcessPrice::getProcessCode, processCode)
                .eq(ProcessPrice::getStatus, "生效"));
    }

    public ProcessPrice getById(Long id) {
        ProcessPrice price = processPriceMapper.selectById(id);
        if (price == null) {
            throw new BusinessException(404, "单价记录不存在，id = " + id);
        }
        return price;
    }

    /** 新增，校验工序编码唯一、计价类型合法 */
    public void create(ProcessPrice price) {
        validate(price);
        Long dup = processPriceMapper.selectCount(new LambdaQueryWrapper<ProcessPrice>()
                .eq(ProcessPrice::getProcessCode, price.getProcessCode()));
        if (dup != null && dup > 0) {
            throw new BusinessException(409, "工序编码已存在：" + price.getProcessCode());
        }
        if (price.getStatus() == null || price.getStatus().isBlank()) {
            price.setStatus("生效");
        }
        processPriceMapper.insert(price);
    }

    /** 修改 */
    public void update(Long id, ProcessPrice price) {
        getById(id);
        validate(price);
        price.setId(id);
        processPriceMapper.updateById(price);
    }

    /** 删除 */
    public void delete(Long id) {
        getById(id);
        processPriceMapper.deleteById(id);
    }

    /** 公共校验：计价类型与对应价格 */
    private void validate(ProcessPrice price) {
        if (price.getProcessCode() == null || price.getProcessCode().isBlank()) {
            throw new BusinessException(400, "工序编码不能为空");
        }
        if (price.getEffectiveDate() == null) {
            throw new BusinessException(400, "生效日期不能为空");
        }
        String type = price.getPriceType();
        if (!"PIECE".equals(type) && !"TIME".equals(type)) {
            throw new BusinessException(400, "计价类型只能是 PIECE（计件）或 TIME（计时）");
        }
        if ("PIECE".equals(type)
                && (price.getUnitPrice() == null || price.getUnitPrice().doubleValue() <= 0)) {
            throw new BusinessException(400, "计件类型必须填写大于 0 的计件单价");
        }
        if ("TIME".equals(type)
                && (price.getHourlyPrice() == null || price.getHourlyPrice().doubleValue() <= 0)) {
            throw new BusinessException(400, "计时类型必须填写大于 0 的计时时薪");
        }
    }
}
