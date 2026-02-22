package org.example.springboot_project.controller;

import org.example.springboot_project.entity.ParkingInfo;
import org.example.springboot_project.entity.Userinfo; // 修正：实体类名是Userinfo（小写i）
import org.example.springboot_project.service.ParkingInfoService;
import org.example.springboot_project.service.UserinfoService; // 修正：服务类名是UserinfoService
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController  // 返回json格式
@CrossOrigin("*") // 支持跨域请求
@RequestMapping("/parkingInfo") // 父路径配置
public class ParkingInfoController {

    @Autowired
    private ParkingInfoService parkinginfoservice;

    // 核心修正：注入正确的UserinfoService（小写i）
    @Autowired
    private UserinfoService userinfoService;

    // ======================== 仪表盘数据接口（保留不变） ========================
    @RequestMapping("/dashboard")
    public ParkingInfoResult<Map<String, Object>> dashboard() {
        try {
            Long totalCount = parkinginfoservice.count();

            QueryWrapper<ParkingInfo> statusWrapper = new QueryWrapper<>();
            statusWrapper.select("status", "COUNT(id) AS count")
                    .groupBy("status");
            List<Map<String, Object>> statusCount = parkinginfoservice.listMaps(statusWrapper);

            QueryWrapper<ParkingInfo> areaWrapper = new QueryWrapper<>();
            areaWrapper.select("area", "COUNT(id) AS count")
                    .groupBy("area");
            List<Map<String, Object>> areaCount = parkinginfoservice.listMaps(areaWrapper);

            QueryWrapper<ParkingInfo> typeWrapper = new QueryWrapper<>();
            typeWrapper.select("type", "COUNT(id) AS count")
                    .groupBy("type");
            List<Map<String, Object>> typeCount = parkinginfoservice.listMaps(typeWrapper);

            Map<String, Object> data = new HashMap<>();
            data.put("totalCount", totalCount);
            data.put("statusCount", statusCount);
            data.put("areaCount", areaCount);
            data.put("typeCount", typeCount);

            System.out.println("===== 仪表盘数据 =====");
            System.out.println("总车位数: " + totalCount);
            System.out.println("状态分布: " + statusCount);
            System.out.println("区域分布: " + areaCount);
            System.out.println("类型分布: " + typeCount);

            return ParkingInfoResult.success("仪表盘数据查询成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            return ParkingInfoResult.error("仪表盘数据查询异常：" + e.getMessage());
        }
    }
    // =====================================================================

    // 新增 - 空闲车位自动清空用户编号（修正Userinfo相关调用）
    @RequestMapping("/save")
    public ParkingInfoResult<Boolean> save(@RequestBody ParkingInfo entity) {
        try {
            if ("空闲".equals(entity.getStatus())) {
                entity.setUserId(null);
                System.out.println("新增空闲车位，自动清空用户编号");
            }

            // 打印新增参数（修正：调用userinfoService查询Userinfo）
            System.out.println("===== 新增车位参数 =====");
            System.out.println("车位编号: " + entity.getParkingNo());
            System.out.println("用户编号: " + entity.getUserId());
            if (entity.getUserId() != null) {
                Userinfo user = userinfoService.getById(entity.getUserId()); // 修正：Userinfo（小写i）
                System.out.println("用户姓名: " + (user != null ? user.getName() : "未知用户"));
            } else {
                System.out.println("用户姓名: 无");
            }
            System.out.println("车位状态: " + entity.getStatus());

            boolean success = parkinginfoservice.save(entity);
            return ParkingInfoResult.success("新增成功", success);
        } catch (Exception e) {
            e.printStackTrace();
            return ParkingInfoResult.error("新增异常：" + e.getMessage());
        }
    }

    // 修改 - 空闲车位强制清空数据库userId（修正Userinfo相关调用）
    @RequestMapping("/update")
    public ParkingInfoResult<Boolean> update(@RequestBody ParkingInfo entity) {
        try {
            if ("空闲".equals(entity.getStatus())) {
                entity.setUserId(null);
                System.out.println("修改车位状态为空闲，自动清空用户编号");
            }

            // 打印更新参数（修正：调用userinfoService查询Userinfo）
            System.out.println("===== 修改车位参数 =====");
            System.out.println("车位ID: " + entity.getId());
            System.out.println("车位状态: " + entity.getStatus());
            System.out.println("更新后用户编号: " + entity.getUserId());
            if (entity.getUserId() != null) {
                Userinfo user = userinfoService.getById(entity.getUserId()); // 修正：Userinfo（小写i）
                System.out.println("更新后用户姓名: " + (user != null ? user.getName() : "未知用户"));
            } else {
                System.out.println("更新后用户姓名: 无");
            }

            boolean success = parkinginfoservice.updateById(entity);
            return ParkingInfoResult.success("修改成功", success);
        } catch (Exception e) {
            e.printStackTrace();
            return ParkingInfoResult.error("修改异常：" + e.getMessage());
        }
    }

    // 删除（保留不变）
    @RequestMapping("/delete/{id}")
    public ParkingInfoResult<Boolean> delete(@PathVariable Integer id) {
        try {
            boolean success = parkinginfoservice.removeById(id);
            return ParkingInfoResult.success("删除成功", success);
        } catch (Exception e) {
            e.printStackTrace();
            return ParkingInfoResult.error("删除异常：" + e.getMessage());
        }
    }

    // 查单个 - 核心适配：关联userinfo表查询姓名（修正Userinfo相关调用）
    @RequestMapping("/get/{id}")
    public ParkingInfoResult<Map<String, Object>> getById(@PathVariable Integer id) {
        try {
            ParkingInfo data = parkinginfoservice.getById(id);
            if (data == null) {
                return ParkingInfoResult.error("数据不存在");
            }

            // 构建返回结果（适配userinfo表）
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("id", data.getId());
            resultMap.put("parkingNo", data.getParkingNo());
            resultMap.put("userId", data.getUserId());
            // 核心：查询userinfo表获取姓名（修正调用）
            if (data.getUserId() != null) {
                Userinfo user = userinfoService.getById(data.getUserId()); // 修正：Userinfo（小写i）
                resultMap.put("userName", user != null ? user.getName() : "未知用户");
            } else {
                resultMap.put("userName", "无");
            }
            resultMap.put("status", data.getStatus());
            resultMap.put("type", data.getType());
            resultMap.put("area", data.getArea());

            // 打印查询结果
            System.out.println("===== 单个查询结果 =====");
            System.out.println("ID: " + data.getId());
            System.out.println("车位编号: " + data.getParkingNo());
            System.out.println("用户编号: " + data.getUserId());
            System.out.println("用户姓名: " + resultMap.get("userName"));
            System.out.println("状态: " + data.getStatus());

            return ParkingInfoResult.success("查询成功", resultMap);
        } catch (Exception e) {
            e.printStackTrace();
            return ParkingInfoResult.error("查询异常：" + e.getMessage());
        }
    }

    // 查全部 - 核心适配：关联userinfo表查询姓名（修正Userinfo相关调用）
    @RequestMapping("/list")
    public ParkingInfoResult<List<Map<String, Object>>> getAll() {
        try {
            List<ParkingInfo> list = parkinginfoservice.list();

            // 转换为包含用户姓名的Map列表（适配userinfo表）
            List<Map<String, Object>> resultList = list.stream().map(info -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", info.getId());
                map.put("parkingNo", info.getParkingNo());
                map.put("userId", info.getUserId());
                // 核心：查询userinfo表（修正调用）
                if (info.getUserId() != null) {
                    Userinfo user = userinfoService.getById(info.getUserId()); // 修正：Userinfo（小写i）
                    map.put("userName", user != null ? user.getName() : "未知用户");
                } else {
                    map.put("userName", "无");
                }
                map.put("status", info.getStatus());
                map.put("type", info.getType());
                map.put("area", info.getArea());
                return map;
            }).collect(Collectors.toList());

            // 打印结果
            System.out.println("===== 全部查询结果 =====");
            System.out.println("总条数: " + resultList.size());
            resultList.forEach(map -> {
                System.out.println("ID: " + map.get("id") +
                        ", 车位编号: " + map.get("parkingNo") +
                        ", 用户编号: " + map.get("userId") +
                        ", 用户姓名: " + map.get("userName") +
                        ", 状态: " + map.get("status"));
            });

            return ParkingInfoResult.success("查询成功", resultList);
        } catch (Exception e) {
            e.printStackTrace();
            return ParkingInfoResult.error("查询异常：" + e.getMessage());
        }
    }

    // 分页查询 - 核心适配：关联userinfo表查询姓名（修正Userinfo相关调用）
    @RequestMapping("/page")
    public ParkingInfoResult<IPage<Map<String, Object>>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword
    ) {
        try {
            System.out.println("\n===== 分页查询参数 =====");
            System.out.println("页码: " + pageNum + ", 每页条数: " + pageSize + ", 搜索关键词: " + keyword);

            // 1. 查询车位基础数据
            IPage<ParkingInfo> parkingPage = parkinginfoservice.customPage(pageNum, pageSize, keyword);
            List<ParkingInfo> parkingList = parkingPage.getRecords();

            // 2. 转换为包含用户姓名的Map列表（适配userinfo表）
            List<Map<String, Object>> resultList = parkingList.stream().map(info -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", info.getId());
                map.put("parkingNo", info.getParkingNo());
                map.put("userId", info.getUserId());
                // 核心：查询userinfo表（修正调用）
                if (info.getUserId() != null) {
                    Userinfo user = userinfoService.getById(info.getUserId()); // 修正：Userinfo（小写i）
                    map.put("userName", user != null ? user.getName() : "未知用户");
                } else {
                    map.put("userName", "无");
                }
                map.put("status", info.getStatus());
                map.put("type", info.getType());
                map.put("area", info.getArea());
                return map;
            }).collect(Collectors.toList());

            // 3. 封装分页结果
            IPage<Map<String, Object>> resultPage = new Page<>(pageNum, pageSize);
            resultPage.setRecords(resultList);
            resultPage.setTotal(parkingPage.getTotal());
            resultPage.setPages(parkingPage.getPages());

            // 打印结果
            System.out.println("===== 分页查询结果 =====");
            System.out.println("总记录数: " + resultPage.getTotal());
            System.out.println("总页数: " + resultPage.getPages());
            System.out.println("当前页数据条数: " + resultPage.getRecords().size());

            resultPage.getRecords().forEach(map -> {
                System.out.println("ID: " + map.get("id"));
                System.out.println("车位编号: " + map.get("parkingNo"));
                System.out.println("用户编号: " + map.get("userId"));
                System.out.println("用户姓名: " + map.get("userName"));
                System.out.println("状态: " + map.get("status"));
                System.out.println("区域: " + map.get("area"));
                System.out.println("类型: " + map.get("type"));
                System.out.println("------------------------");
            });

            return ParkingInfoResult.success("分页查询成功", resultPage);
        } catch (Exception e) {
            e.printStackTrace(); // 打印完整异常栈（关键）
            return ParkingInfoResult.error("分页查询异常：" + e.getMessage());
        }
    }

    // 我的车位分页接口 - 核心适配：关联userinfo表（修正Userinfo相关调用）
    @RequestMapping("/myParking")
    public ParkingInfoResult<IPage<Map<String, Object>>> myParking(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = true) Integer userId,
            @RequestParam(required = false) String keyword
    ) {
        try {
            System.out.println("\n===== 我的车位查询参数 =====");
            System.out.println("用户ID: " + userId + ", 页码: " + pageNum + ", 每页条数: " + pageSize + ", 关键词: " + keyword);

            // 查询当前用户姓名（适配userinfo表，修正调用）
            Userinfo currentUser = userinfoService.getById(userId); // 修正：Userinfo（小写i）
            String userName = currentUser != null ? currentUser.getName() : "未知用户";
            System.out.println("当前用户姓名: " + userName);

            // 1. 查询车位数据
            IPage<ParkingInfo> parkingPage = parkinginfoservice.myParkingPage(pageNum, pageSize, userId, keyword);
            List<ParkingInfo> parkingList = parkingPage.getRecords();

            // 2. 转换为包含用户姓名的Map列表
            List<Map<String, Object>> resultList = parkingList.stream().map(info -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", info.getId());
                map.put("parkingNo", info.getParkingNo());
                map.put("userId", info.getUserId());
                map.put("userName", userName); // 我的车位直接用当前用户姓名
                map.put("status", info.getStatus());
                map.put("type", info.getType());
                map.put("area", info.getArea());
                return map;
            }).collect(Collectors.toList());

            // 3. 封装分页结果
            IPage<Map<String, Object>> resultPage = new Page<>(pageNum, pageSize);
            resultPage.setRecords(resultList);
            resultPage.setTotal(parkingPage.getTotal());
            resultPage.setPages(parkingPage.getPages());

            System.out.println("===== 我的车位查询结果 =====");
            System.out.println("总记录数: " + resultPage.getTotal());
            System.out.println("当前页数据条数: " + resultPage.getRecords().size());

            return ParkingInfoResult.success("我的车位查询成功", resultPage);
        } catch (Exception e) {
            e.printStackTrace();
            return ParkingInfoResult.error("我的车位查询异常：" + e.getMessage());
        }
    }

    // ======================== 专属返回结果类（ParkingInfoResult） ========================
    public static class ParkingInfoResult<T> {
        private String msg;  // 消息提示
        private int code;    // 状态码：200成功，500失败
        private T data;      // 返回数据

        // 私有构造器（通过静态方法创建实例）
        private ParkingInfoResult(String msg, int code, T data) {
            this.msg = msg;
            this.code = code;
            this.data = data;
        }

        // 成功响应
        public static <T> ParkingInfoResult<T> success(String msg, T data) {
            return new ParkingInfoResult<>(msg, 200, data);
        }

        // 失败响应
        public static <T> ParkingInfoResult<T> error(String msg) {
            return new ParkingInfoResult<>(msg, 500, null);
        }

        // Getter（JSON序列化必须，无Setter：结果不可修改）
        public String getMsg() { return msg; }
        public int getCode() { return code; }
        public T getData() { return data; }
    }
    // =========================================================================
}