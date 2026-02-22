package org.example.springboot_project.controller;

import org.example.springboot_project.entity.AccessControl;
// 关键修正：导入common包下的Result类（而非不存在的result包）
import org.example.springboot_project.result.Result;
import org.example.springboot_project.service.AccessControlService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 门禁控制控制器
 * 提供门禁记录的CRUD、分页查询、仪表盘统计等功能
 */
@RestController
@RequestMapping("/accessControl")
@CrossOrigin("*") // 生产环境建议指定具体域名
public class AccessControlController {

    @Autowired
    private AccessControlService accessControlService; // 修正驼峰命名

    // 新增接口
    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody AccessControl entity) {
        try {
            // 参数校验
            if (entity == null) {
                return Result.error("新增数据不能为空");
            }
            if (!StringUtils.hasText(entity.getDoor_no())) {
                return Result.badRequest("门禁编号不能为空"); // 使用新增的快捷方法
            }
            if (entity.getUser_id() == null || entity.getUser_id() <= 0) {
                return Result.badRequest("用户ID不能为空且必须为正整数");
            }
            if (entity.getAccess_time() == null) {
                return Result.badRequest("通行时间不能为空");
            }

            boolean save = accessControlService.save(entity);
            return save ? Result.success("新增成功", save) : Result.error("新增失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("新增异常：" + e.getMessage());
        }
    }

    // 修改接口
    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody AccessControl entity) {
        try {
            // 参数校验
            if (entity == null) {
                return Result.error("修改数据不能为空");
            }
            if (entity.getId() == null || entity.getId() <= 0) {
                return Result.badRequest("门禁记录ID不能为空且必须为正整数");
            }
            // 校验记录是否存在
            AccessControl existEntity = accessControlService.getById(entity.getId());
            if (existEntity == null) {
                return Result.notFound("门禁记录不存在，无法修改"); // 使用新增的快捷方法
            }

            boolean success = accessControlService.updateById(entity);
            return success ? Result.success("修改成功", success) : Result.error("修改失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("修改异常：" + e.getMessage());
        }
    }

    // 删除接口
    @GetMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Integer id) {
        try {
            // 参数校验
            if (id == null || id <= 0) {
                return Result.badRequest("门禁记录ID不能为空且必须为正整数");
            }
            // 校验记录是否存在
            AccessControl existEntity = accessControlService.getById(id);
            if (existEntity == null) {
                return Result.notFound("门禁记录不存在，无法删除"); // 使用新增的快捷方法
            }

            boolean remove = accessControlService.removeById(id);
            return remove ? Result.success("删除成功", remove) : Result.error("删除失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除异常：" + e.getMessage());
        }
    }

    // 单查接口
    @GetMapping("/get/{id}")
    public Result<AccessControl> getById(@PathVariable Integer id) {
        try {
            // 参数校验
            if (id == null || id <= 0) {
                return Result.badRequest("门禁记录ID不能为空且必须为正整数");
            }

            AccessControl accessControl = accessControlService.getById(id);
            return accessControl != null ? Result.success("查询成功", accessControl) : Result.notFound("门禁记录不存在");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询异常：" + e.getMessage());
        }
    }

    // 全查接口
    @GetMapping("/list")
    public Result<List<AccessControl>> list() {
        try {
            List<AccessControl> list = accessControlService.list();
            return Result.success("查询成功", list);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询异常：" + e.getMessage());
        }
    }

    // 分页查询接口
    @GetMapping("/page")
    public Result<Page<AccessControl>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword
    ) {
        try {
            // 分页参数校验
            if (pageNum < 1) pageNum = 1;
            if (pageSize < 1 || pageSize > 100) pageSize = 10;

            Page<AccessControl> page = new Page<>(pageNum, pageSize);
            QueryWrapper<AccessControl> queryWrapper = new QueryWrapper<>();

            if (StringUtils.hasText(keyword)) {
                queryWrapper.like("user_id", keyword);
            }
            queryWrapper.orderByDesc("access_time"); // 按通行时间倒序

            Page<AccessControl> result = accessControlService.page(page, queryWrapper);
            return Result.success("分页查询成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("分页查询异常：" + e.getMessage());
        }
    }

    // 仪表盘统计接口
    @GetMapping("/dashboard/stat")
    public Result<Map<String, Object>> getDashboardStat() {
        try {
            List<AccessControl> list = accessControlService.list();
            Map<String, Object> statMap = new HashMap<>();

            // 总记录数
            int totalCount = list.size();
            statMap.put("totalCount", totalCount);

            // 今日通行数（空值保护）
            LocalDate today = LocalDate.now();
            long todayCount = list.stream()
                    .filter(item -> item.getAccess_time() != null)
                    .filter(item -> item.getAccess_time().toLocalDate().equals(today))
                    .count();
            statMap.put("todayCount", todayCount);

            // 通行成功率（高精度）
            long successCount = list.stream()
                    .filter(item -> "成功".equals(item.getStatus()))
                    .count();
            double successRate = 0.0;
            if (totalCount > 0) {
                successRate = new BigDecimal((successCount * 100.0) / totalCount)
                        .setScale(1, RoundingMode.HALF_UP)
                        .doubleValue();
            }
            statMap.put("successRate", successRate);

            // 热门门禁
            Map<String, Long> doorCountMap = list.stream()
                    .filter(item -> StringUtils.hasText(item.getDoor_no()))
                    .collect(Collectors.groupingBy(AccessControl::getDoor_no, Collectors.counting()));

            String hotDoor = "";
            long maxCount = 0;
            for (Map.Entry<String, Long> entry : doorCountMap.entrySet()) {
                if (entry.getValue() > maxCount) {
                    maxCount = entry.getValue();
                    hotDoor = entry.getKey();
                }
            }
            statMap.put("hotDoorNo", hotDoor);

            // 各门禁统计
            List<Map<String, Object>> doorStatList = new ArrayList<>();
            for (Map.Entry<String, Long> entry : doorCountMap.entrySet()) {
                String doorNo = entry.getKey();
                long total = entry.getValue();

                long success = list.stream()
                        .filter(item -> doorNo.equals(item.getDoor_no()))
                        .filter(item -> "成功".equals(item.getStatus()))
                        .count();
                long fail = total - success;

                double rate = 0.0;
                if (total > 0) {
                    rate = new BigDecimal((success * 100.0) / total)
                            .setScale(1, RoundingMode.HALF_UP)
                            .doubleValue();
                }

                Map<String, Object> doorStat = new HashMap<>();
                doorStat.put("door_no", doorNo);
                doorStat.put("accessCount", total);
                doorStat.put("successCount", success);
                doorStat.put("failCount", fail);
                doorStat.put("rate", rate);
                doorStatList.add(doorStat);
            }
            statMap.put("doorStatList", doorStatList);

            return Result.success("统计成功", statMap);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("统计异常：" + e.getMessage());
        }
    }
}