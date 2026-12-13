package com.example.demo.quality;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.dto.QualityInspectionDTO;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.QualityInspectionMapper;
import com.example.demo.mapper.WorkReportMapper;
import com.example.demo.pojo.QualityInspection;
import com.example.demo.pojo.WorkReport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class QualityInspectionService {

    @Autowired
    private QualityInspectionMapper inspectionMapper;

    @Autowired
    private WorkReportMapper workReportMapper;

    /** 对一条报工记录做质检，数据来自报工 */
    @Transactional(rollbackFor = Exception.class)
    public QualityInspection createInspection(QualityInspectionDTO dto) {
        WorkReport report = workReportMapper.selectById(dto.getReportId());
        if (report == null) {
            throw new BusinessException(404, "报工记录不存在，id = " + dto.getReportId());
        }

        Long dup = inspectionMapper.selectCount(new LambdaQueryWrapper<QualityInspection>()
                .eq(QualityInspection::getReportId, report.getId()));
        if (dup != null && dup > 0) {
            throw new BusinessException(409, "该报工已质检，不能重复质检，reportId = " + report.getId());
        }

        int qualifiedQty = report.getQualifiedQty();
        int defectQty = report.getDefectQty() == null ? 0 : report.getDefectQty();
        int reworkQty = dto.getReworkQty() == null ? 0 : dto.getReworkQty();
        int inspectQty = qualifiedQty + defectQty;

        // 检验结论：有返工记返工，无缺陷记合格，否则不合格
        String result;
        if (reworkQty > 0) {
            result = "返工";
        } else if (defectQty == 0) {
            result = "合格";
        } else {
            result = "不合格";
        }

        QualityInspection inspection = new QualityInspection();
        inspection.setInspectionNo(generateInspectionNo(report.getId()));
        inspection.setReportId(report.getId());
        inspection.setWorkOrderNo(report.getWorkOrderNo());
        inspection.setProcessSeq(report.getProcessSeq());
        inspection.setInspectQty(inspectQty);
        inspection.setQualifiedQty(qualifiedQty);
        inspection.setDefectQty(defectQty);
        inspection.setReworkQty(reworkQty);
        inspection.setInspectResult(result);
        inspection.setInspector(dto.getInspector() == null || dto.getInspector().isBlank()
                ? "质检员" : dto.getInspector());
        inspection.setInspectTime(LocalDateTime.now());
        inspectionMapper.insert(inspection);
        return inspection;
    }

    /** 质检列表，可按工单、结论过滤 */
    public List<QualityInspection> list(String workOrderNo, String result) {
        LambdaQueryWrapper<QualityInspection> wrapper = new LambdaQueryWrapper<>();
        if (workOrderNo != null && !workOrderNo.isBlank()) {
            wrapper.eq(QualityInspection::getWorkOrderNo, workOrderNo);
        }
        if (result != null && !result.isBlank()) {
            wrapper.eq(QualityInspection::getInspectResult, result);
        }
        wrapper.orderByAsc(QualityInspection::getWorkOrderNo)
               .orderByAsc(QualityInspection::getProcessSeq);
        return inspectionMapper.selectList(wrapper);
    }

    public QualityInspection getById(Long id) {
        QualityInspection inspection = inspectionMapper.selectById(id);
        if (inspection == null) {
            throw new BusinessException(404, "质检记录不存在，id = " + id);
        }
        return inspection;
    }

    /** 质检单号：INS + 时间戳 + 报工ID，保证唯一 */
    private String generateInspectionNo(Long reportId) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "INS" + time + String.format("%03d", reportId % 1000);
    }
}
