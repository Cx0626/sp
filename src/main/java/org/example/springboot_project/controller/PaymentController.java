package org.example.springboot_project.controller;

import org.example.springboot_project.entity.Payment;
import org.example.springboot_project.service.PaymentService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.math.BigDecimal;

@RestController  // 返回json格式
@CrossOrigin("*") // 支持跨域请求
@RequestMapping("/payment") // 父路径配置
public class PaymentController {

    @Autowired
    private PaymentService paymentservice;

    // 新增
    @RequestMapping("/save")
    public PaymentResult<Boolean> save(@RequestBody Payment entity) {
        try {
            boolean success = paymentservice.save(entity);
            return PaymentResult.success("新增成功", success);
        } catch (Exception e) {
            return PaymentResult.error("新增异常：" + e.getMessage());
        }
    }

    // 修改
    @RequestMapping("/update")
    public PaymentResult<Boolean> update(@RequestBody Payment entity) {
        try {
            boolean success = paymentservice.updateById(entity);
            return PaymentResult.success("修改成功", success);
        } catch (Exception e) {
            return PaymentResult.error("修改异常：" + e.getMessage());
        }
    }

    // 删除
    @RequestMapping("/delete/{id}")
    public PaymentResult<Boolean> delete(@PathVariable Integer id) {
        try {
            boolean success = paymentservice.removeById(id);
            return PaymentResult.success("删除成功", success);
        } catch (Exception e) {
            return PaymentResult.error("删除异常：" + e.getMessage());
        }
    }

    // 查单个
    @RequestMapping("/get/{id}")
    public PaymentResult<Payment> getById(@PathVariable Integer id) {
        try {
            Payment data = paymentservice.getById(id);
            return data != null ? PaymentResult.success("查询成功", data) : PaymentResult.error("数据不存在");
        } catch (Exception e) {
            return PaymentResult.error("查询异常：" + e.getMessage());
        }
    }

    // 查全部
    @RequestMapping("/list")
    public PaymentResult<List<Payment>> getAll() {
        try {
            List<Payment> list = paymentservice.list();
            return PaymentResult.success("查询成功", list);
        } catch (Exception e) {
            return PaymentResult.error("查询异常：" + e.getMessage());
        }
    }

    // 分页查询（新增：缴费状态筛选 + 缴费类型筛选 + 用户编号搜索）
    @RequestMapping("/page")
    public PaymentResult<IPage<Payment>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,  // 用户编号搜索关键词
            @RequestParam(required = false) String type,     // 缴费类型筛选参数
            @RequestParam(required = false) String status    // 新增：缴费状态筛选参数（未缴费/已缴费）
    ) {
        try {
            Page<Payment> page = new Page<>(pageNum, pageSize);
            QueryWrapper<Payment> queryWrapper = new QueryWrapper<>();

            // 1. 用户编号模糊搜索（原有逻辑保留）
            String keywordField = "user_id";
            if (StringUtils.hasText(keyword)) {
                queryWrapper.like(keywordField, keyword);
            }

            // 2. 缴费类型精确筛选（原有逻辑保留）
            if (StringUtils.hasText(type)) {
                queryWrapper.eq("type", type);
            }

            // 3. 新增：缴费状态精确筛选（核心修改）
            if (StringUtils.hasText(status)) {
                queryWrapper.eq("status", status);
            }

            IPage<Payment> resultPage = paymentservice.page(page, queryWrapper);
            return PaymentResult.success("分页查询成功", resultPage);
        } catch (Exception e) {
            e.printStackTrace(); // 打印异常栈，便于调试
            return PaymentResult.error("分页查询异常：" + e.getMessage());
        }
    }

    // 仪表盘数据统计
    @RequestMapping("/dashboard")
    public PaymentResult<Map<String, Object>> getDashboardData() {
        try {
            Map<String, Object> dashboardData = new HashMap<>();

            // 1. 总缴费记录数
            long totalCount = paymentservice.count();
            dashboardData.put("totalCount", totalCount);

            // 2. 总缴费金额
            QueryWrapper<Payment> amountWrapper = new QueryWrapper<>();
            amountWrapper.select("IFNULL(SUM(amount),0) as totalAmount");
            Map<String, Object> amountMap = paymentservice.getMap(amountWrapper);
            BigDecimal totalAmount = (BigDecimal) amountMap.get("totalAmount");
            dashboardData.put("totalAmount", totalAmount.setScale(2, BigDecimal.ROUND_HALF_UP));

            // 3. 缴费状态统计（已缴费/未缴费）
            QueryWrapper<Payment> statusWrapper = new QueryWrapper<>();
            statusWrapper.select("status, COUNT(*) as count").groupBy("status");
            List<Map<String, Object>> statusList = paymentservice.listMaps(statusWrapper);
            dashboardData.put("statusData", statusList);

            // 4. 缴费类型统计
            QueryWrapper<Payment> typeWrapper = new QueryWrapper<>();
            typeWrapper.select("type, COUNT(*) as count").groupBy("type");
            List<Map<String, Object>> typeList = paymentservice.listMaps(typeWrapper);
            dashboardData.put("typeData", typeList);

            // 5. 近7天缴费金额趋势（按天统计）
            QueryWrapper<Payment> trendWrapper = new QueryWrapper<>();
            trendWrapper.select("DATE(pay_time) as payDate, IFNULL(SUM(amount),0) as dayAmount")
                    .groupBy("DATE(pay_time)")
                    .orderByAsc("DATE(pay_time)")
                    .last("LIMIT 7");
            List<Map<String, Object>> trendList = paymentservice.listMaps(trendWrapper);
            dashboardData.put("trendData", trendList);

            return PaymentResult.success("仪表盘数据查询成功", dashboardData);
        } catch (Exception e) {
            e.printStackTrace();
            return PaymentResult.error("仪表盘数据查询异常：" + e.getMessage());
        }
    }

    // ======================== 专属返回结果类（PaymentResult） ========================
    public static class PaymentResult<T> {
        private String msg;  // 消息提示
        private int code;    // 状态码：200成功，500失败
        private T data;      // 返回数据

        // 私有构造器（通过静态方法创建实例）
        private PaymentResult(String msg, int code, T data) {
            this.msg = msg;
            this.code = code;
            this.data = data;
        }

        // 成功：带消息和数据
        public static <T> PaymentResult<T> success(String msg, T data) {
            return new PaymentResult<>(msg, 200, data);
        }

        // 失败：带自定义消息
        public static <T> PaymentResult<T> error(String msg) {
            return new PaymentResult<>(msg, 500, null);
        }

        // Getter（JSON序列化必须，无Setter：结果不可修改）
        public String getMsg() { return msg; }
        public int getCode() { return code; }
        public T getData() { return data; }
    }
    // =========================================================================
}