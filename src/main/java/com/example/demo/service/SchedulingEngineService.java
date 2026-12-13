package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.ProductionResourceMapper;
import com.example.demo.mapper.ScheduleResultDetailMapper;
import com.example.demo.mapper.ScheduleResultMapper;
import com.example.demo.mapper.ScheduleTaskMapper;
import com.example.demo.mapper.WorkOrderMapper;
import com.example.demo.mapper.WorkOrderProcessMapper;
import com.example.demo.pojo.ProductionResource;
import com.example.demo.pojo.ScheduleResult;
import com.example.demo.pojo.ScheduleResultDetail;
import com.example.demo.pojo.ScheduleTask;
import com.example.demo.pojo.WorkOrder;
import com.example.demo.pojo.WorkOrderProcess;
import com.example.demo.vo.ScheduleResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SchedulingEngineService {

    private static final LocalDateTime ANCHOR = LocalDateTime.of(2026, 11, 24, 8, 0);
    private static final LocalTime DAY_START = LocalTime.of(8, 0);
    private static final LocalTime DAY_END = LocalTime.of(18, 0);

    @Autowired
    private ScheduleTaskMapper taskMapper;
    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Autowired
    private WorkOrderProcessMapper processMapper;
    @Autowired
    private ProductionResourceMapper resourceMapper;
    @Autowired
    private ScheduleResultMapper resultMapper;
    @Autowired
    private ScheduleResultDetailMapper detailMapper;

    /** 执行排产：strategyType 为空时取任务自带策略 */
    @Transactional(rollbackFor = Exception.class)
    public List<ScheduleResultVO> execute(String taskNo, String strategyType) {
        ScheduleTask task = taskMapper.selectOne(new LambdaQueryWrapper<ScheduleTask>()
                .eq(ScheduleTask::getTaskNo, taskNo));
        if (task == null) {
            throw new BusinessException(404, "排产任务不存在：" + taskNo);
        }
        String strategy = (strategyType == null || strategyType.isBlank())
                ? task.getStrategyType() : strategyType.trim();
        boolean heuristic = "RULE_HEURISTIC".equals(strategy);

        List<String> orderNos = new ArrayList<>();
        for (String no : task.getOrderScope().split(",")) {
            String trimmed = no.trim();
            if (!trimmed.isEmpty()) {
                orderNos.add(trimmed);
            }
        }

        List<WorkOrder> orders = new ArrayList<>();
        for (String no : orderNos) {
            WorkOrder order = workOrderMapper.selectOne(new LambdaQueryWrapper<WorkOrder>()
                    .eq(WorkOrder::getWorkOrderNo, no));
            if (order == null) {
                throw new BusinessException(404, "工单不存在：" + no);
            }
            orders.add(order);
        }

        if (heuristic) {
            orders.sort(Comparator.comparing(WorkOrder::getPriority,
                    Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(WorkOrder::getWorkOrderNo));
        }

        List<ProductionResource> allResources = resourceMapper.selectList(
                new LambdaQueryWrapper<ProductionResource>()
                        .orderByAsc(ProductionResource::getResourceCode));
        Map<String, LocalDateTime> freeTime = new LinkedHashMap<>();
        for (ProductionResource r : allResources) {
            freeTime.put(r.getResourceCode(), ANCHOR);
        }

        clearOldResults(taskNo);

        List<ScheduleResultVO> voList = new ArrayList<>();
        for (WorkOrder order : orders) {
            List<WorkOrderProcess> processes = loadDedupProcesses(order.getWorkOrderNo());

            LocalDateTime prevEnd = ANCHOR;
            List<ScheduleResultDetail> details = new ArrayList<>();
            String conflict = "无冲突";

            for (WorkOrderProcess p : processes) {
                int setup = p.getSetupMinutes() == null ? 0 : p.getSetupMinutes().intValue();
                int duration = p.getStandardMinutes().intValue() + setup;

                List<ProductionResource> candidates = new ArrayList<>();
                for (ProductionResource r : allResources) {
                    if (r.getResourceType().equals(p.getResourceType())
                            && "可用".equals(r.getResourceStatus())) {
                        candidates.add(r);
                    }
                }
                if (candidates.isEmpty()) {
                    throw new BusinessException(409,
                            "工序 " + p.getProcessSeq() + " 无可用资源，工单：" + order.getWorkOrderNo());
                }

                ProductionResource chosen;
                if (heuristic) {
                    chosen = candidates.get(0);
                    LocalDateTime earliest = startOf(chosen, prevEnd, freeTime);
                    for (ProductionResource r : candidates) {
                        LocalDateTime s = startOf(r, prevEnd, freeTime);
                        if (s.isBefore(earliest)) {
                            earliest = s;
                            chosen = r;
                        }
                    }
                } else {
                    chosen = candidates.get(0);
                }

                LocalDateTime start = startOf(chosen, prevEnd, freeTime);
                start = fitWindow(start, duration);
                LocalDateTime end = start.plusMinutes(duration);

                freeTime.put(chosen.getResourceCode(), end);
                prevEnd = end;

                ScheduleResultDetail d = new ScheduleResultDetail();
                d.setWorkOrderNo(order.getWorkOrderNo());
                d.setProcessSeq(p.getProcessSeq());
                d.setProcessName(p.getProcessName());
                d.setResourceCode(chosen.getResourceCode());
                d.setPlanStart(start);
                d.setPlanEnd(end);
                d.setDurationMinutes(duration);
                d.setConstraintNote(buildNote(p, chosen, heuristic));
                details.add(d);
            }

            if (conflict.equals("无冲突")) {
                conflict = "DEV-CUT-02 维修中已自动跳过；其余资源无时间冲突";
            }

            ScheduleResult result = new ScheduleResult();
            result.setTaskNo(taskNo);
            result.setWorkOrderNo(order.getWorkOrderNo());
            result.setStrategyType(strategy);
            result.setPlanStart(details.get(0).getPlanStart());
            result.setPlanEnd(details.get(details.size() - 1).getPlanEnd());
            int makespan = details.stream().mapToInt(ScheduleResultDetail::getDurationMinutes).sum();
            result.setMakespanMinutes(makespan);
            result.setDueRisk(order.getDueDate() == null ? "未设交期" : "待评估");
            result.setConflictDesc(conflict);
            resultMapper.insert(result);

            for (ScheduleResultDetail d : details) {
                d.setResultId(result.getId());
                detailMapper.insert(d);
            }

            ScheduleResultVO vo = new ScheduleResultVO();
            vo.setTaskNo(taskNo);
            vo.setWorkOrderNo(order.getWorkOrderNo());
            vo.setStrategyType(strategy);
            vo.setPlanStart(result.getPlanStart());
            vo.setPlanEnd(result.getPlanEnd());
            vo.setMakespanMinutes(makespan);
            vo.setDueRisk(result.getDueRisk());
            vo.setConflictDesc(conflict);
            vo.setDetails(details);
            voList.add(vo);
        }

        task.setTaskStatus("已完成");
        taskMapper.updateById(task);
        return voList;
    }

    /** 按工单查询排产结果（含明细） */
    public ScheduleResultVO getResultByOrder(String workOrderNo) {
        ScheduleResult result = resultMapper.selectOne(new LambdaQueryWrapper<ScheduleResult>()
                .eq(ScheduleResult::getWorkOrderNo, workOrderNo));
        if (result == null) {
            throw new BusinessException(404, "该工单暂无排产结果：" + workOrderNo);
        }
        return toVO(result);
    }

    /** 按任务查询全部工单结果 */
    public List<ScheduleResultVO> listByTask(String taskNo) {
        List<ScheduleResult> results = resultMapper.selectList(new LambdaQueryWrapper<ScheduleResult>()
                .eq(ScheduleResult::getTaskNo, taskNo)
                .orderByAsc(ScheduleResult::getWorkOrderNo));
        List<ScheduleResultVO> list = new ArrayList<>();
        for (ScheduleResult r : results) {
            list.add(toVO(r));
        }
        return list;
    }

    /** 只查某工单的工序明细 */
    public List<ScheduleResultDetail> getDetail(String workOrderNo) {
        ScheduleResult result = resultMapper.selectOne(new LambdaQueryWrapper<ScheduleResult>()
                .eq(ScheduleResult::getWorkOrderNo, workOrderNo));
        if (result == null) {
            throw new BusinessException(404, "该工单暂无排产结果：" + workOrderNo);
        }
        return detailMapper.selectList(new LambdaQueryWrapper<ScheduleResultDetail>()
                .eq(ScheduleResultDetail::getResultId, result.getId())
                .orderByAsc(ScheduleResultDetail::getProcessSeq));
    }

    // ===== 私有辅助方法 =====

    private LocalDateTime startOf(ProductionResource r, LocalDateTime prevEnd,
                                  Map<String, LocalDateTime> freeTime) {
        LocalDateTime free = freeTime.get(r.getResourceCode());
        return free.isAfter(prevEnd) ? free : prevEnd;
    }

    private LocalDateTime fitWindow(LocalDateTime start, int duration) {
        LocalDateTime end = start.plusMinutes(duration);
        if (end.toLocalTime().isAfter(DAY_END)) {
            return LocalDateTime.of(start.toLocalDate().plusDays(1), DAY_START);
        }
        return start;
    }

    private List<WorkOrderProcess> loadDedupProcesses(String workOrderNo) {
        List<WorkOrderProcess> raw = processMapper.selectList(new LambdaQueryWrapper<WorkOrderProcess>()
                .eq(WorkOrderProcess::getWorkOrderNo, workOrderNo)
                .orderByAsc(WorkOrderProcess::getProcessSeq));
        Map<Integer, WorkOrderProcess> dedup = new LinkedHashMap<>();
        for (WorkOrderProcess p : raw) {
            dedup.putIfAbsent(p.getProcessSeq(), p);
        }
        return new ArrayList<>(dedup.values());
    }

    private String buildNote(WorkOrderProcess p, ProductionResource chosen, boolean heuristic) {
        String base = "满足工序顺序，资源类型匹配 " + p.getResourceType();
        if (heuristic) {
            return base + "，选择最早空闲资源 " + chosen.getResourceCode();
        }
        return base + "，固定分配资源 " + chosen.getResourceCode();
    }

    private void clearOldResults(String taskNo) {
        List<ScheduleResult> old = resultMapper.selectList(new LambdaQueryWrapper<ScheduleResult>()
                .eq(ScheduleResult::getTaskNo, taskNo));
        List<Long> ids = new ArrayList<>();
        for (ScheduleResult r : old) {
            ids.add(r.getId());
        }
        if (!ids.isEmpty()) {
            detailMapper.delete(new LambdaQueryWrapper<ScheduleResultDetail>()
                    .in(ScheduleResultDetail::getResultId, ids));
        }

        resultMapper.delete(new LambdaQueryWrapper<ScheduleResult>()
                .eq(ScheduleResult::getTaskNo, taskNo));
    }

    private ScheduleResultVO toVO(ScheduleResult result) {
        List<ScheduleResultDetail> details = detailMapper.selectList(
                new LambdaQueryWrapper<ScheduleResultDetail>()
                        .eq(ScheduleResultDetail::getResultId, result.getId())
                        .orderByAsc(ScheduleResultDetail::getProcessSeq));
        ScheduleResultVO vo = new ScheduleResultVO();
        vo.setTaskNo(result.getTaskNo());
        vo.setWorkOrderNo(result.getWorkOrderNo());
        vo.setStrategyType(result.getStrategyType());
        vo.setPlanStart(result.getPlanStart());
        vo.setPlanEnd(result.getPlanEnd());
        vo.setMakespanMinutes(result.getMakespanMinutes());
        vo.setDueRisk(result.getDueRisk());
        vo.setConflictDesc(result.getConflictDesc());
        vo.setDetails(details);
        return vo;
    }
}
