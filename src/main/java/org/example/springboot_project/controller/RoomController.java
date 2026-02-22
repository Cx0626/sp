package org.example.springboot_project.controller;

import org.example.springboot_project.entity.Room;
import org.example.springboot_project.service.RoomService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;

import org.springframework.beans.factory.annotation.Autowired;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController  // 返回json格式
@CrossOrigin("*") // 支持跨域请求
@RequestMapping("/room") // 父路径配置
public class RoomController {

    @Autowired
    private RoomService roomService;

    // ======================== 基础CRUD接口 ========================
    // 新增房间
    @PostMapping("/save") // 规范使用Post请求
    public RoomResult<Boolean> save(@RequestBody Room entity) {
        try {
            boolean success = roomService.save(entity);
            return RoomResult.success("新增成功", success);
        } catch (Exception e) {
            return RoomResult.error("新增异常：" + e.getMessage());
        }
    }

    // 修改房间
    @PostMapping("/update") // 规范使用Post请求
    public RoomResult<Boolean> update(@RequestBody Room entity) {
        try {
            boolean success = roomService.updateById(entity);
            return RoomResult.success("修改成功", success);
        } catch (Exception e) {
            return RoomResult.error("修改异常：" + e.getMessage());
        }
    }

    // 删除房间
    @GetMapping("/delete/{id}")
    public RoomResult<Boolean> delete(@PathVariable Integer id) {
        try {
            boolean success = roomService.removeById(id);
            return RoomResult.success("删除成功", success);
        } catch (Exception e) {
            return RoomResult.error("删除异常：" + e.getMessage());
        }
    }

    // 查单个房间
    @GetMapping("/get/{id}")
    public RoomResult<Room> getById(@PathVariable Integer id) {
        try {
            Room data = roomService.getById(id);
            return data != null ? RoomResult.success("查询成功", data) : RoomResult.error("数据不存在");
        } catch (Exception e) {
            return RoomResult.error("查询异常：" + e.getMessage());
        }
    }

    // 查全部房间
    @GetMapping("/list")
    public RoomResult<List<Room>> getAll() {
        try {
            List<Room> list = roomService.list();
            return RoomResult.success("查询成功", list);
        } catch (Exception e) {
            return RoomResult.error("查询异常：" + e.getMessage());
        }
    }

    // 分页查询房间（支持关键词搜索）
    @GetMapping("/page")
    public RoomResult<IPage<Room>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            // 搜索参数：keyword（非必传，搜索房间号）
            @RequestParam(required = false) String keyword
    ) {
        try {
            Page<Room> page = new Page<>(pageNum, pageSize);
            QueryWrapper<Room> queryWrapper = new QueryWrapper<>();

            // 搜索字段：room_num（房间号）
            String keywordField = "room_num";
            if (org.springframework.util.StringUtils.hasText(keyword)) {
                queryWrapper.like(keywordField, keyword);
            }

            IPage<Room> resultPage = roomService.page(page, queryWrapper);
            return RoomResult.success("分页查询成功", resultPage);
        } catch (Exception e) {
            return RoomResult.error("分页查询异常：" + e.getMessage());
        }
    }

    // ======================== 仪表盘统计接口 ========================
    // 统计总房间数
    @GetMapping("/count")
    public RoomResult<Long> getRoomCount() {
        try {
            Long count = roomService.count();
            return RoomResult.success("统计成功", count);
        } catch (Exception e) {
            return RoomResult.error("统计异常：" + e.getMessage());
        }
    }

    // 按楼栋分组统计房间数
    @GetMapping("/countByBuilding")
    public RoomResult<List<Map<String, Object>>> countByBuilding() {
        try {
            QueryWrapper<Room> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("building_id", "COUNT(*) as room_count");
            queryWrapper.groupBy("building_id");
            List<Map<String, Object>> countList = roomService.listMaps(queryWrapper);
            return RoomResult.success("楼栋统计成功", countList);
        } catch (Exception e) {
            return RoomResult.error("楼栋统计异常：" + e.getMessage());
        }
    }

    // 房间面积区间统计（0-50/50-100/100+）
    @GetMapping("/countByAreaRange")
    public RoomResult<Map<String, Long>> countByAreaRange() {
        try {
            Map<String, Long> result = new HashMap<>();
            QueryWrapper<Room> q1 = new QueryWrapper<>();
            q1.between("area", BigDecimal.ZERO, new BigDecimal("50"));
            result.put("0-50", roomService.count(q1));

            QueryWrapper<Room> q2 = new QueryWrapper<>();
            q2.between("area", new BigDecimal("50"), new BigDecimal("100"));
            result.put("50-100", roomService.count(q2));

            QueryWrapper<Room> q3 = new QueryWrapper<>();
            q3.gt("area", new BigDecimal("100"));
            result.put("100+", roomService.count(q3));

            return RoomResult.success("面积区间统计成功", result);
        } catch (Exception e) {
            return RoomResult.error("面积区间统计异常：" + e.getMessage());
        }
    }

    // 统计平均房间面积
    @GetMapping("/avgArea")
    public RoomResult<BigDecimal> getAvgArea() {
        try {
            QueryWrapper<Room> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("AVG(area) as avg_area");
            Map<String, Object> resultMap = roomService.getMap(queryWrapper);
            BigDecimal avgArea = resultMap.get("avg_area") == null ? BigDecimal.ZERO : new BigDecimal(resultMap.get("avg_area").toString());
            return RoomResult.success("平均面积统计成功", avgArea);
        } catch (Exception e) {
            return RoomResult.error("平均面积统计异常：" + e.getMessage());
        }
    }

    // 统计楼栋总数（去重）
    @GetMapping("/buildingTotal")
    public RoomResult<Long> getBuildingTotal() {
        try {
            QueryWrapper<Room> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("DISTINCT building_id");
            Long count = roomService.count(queryWrapper);
            return RoomResult.success("楼栋数统计成功", count);
        } catch (Exception e) {
            return RoomResult.error("楼栋数统计异常：" + e.getMessage());
        }
    }

    // ======================== 专属返回结果类 ========================
    public static class RoomResult<T> {
        private String msg;  // 消息提示
        private int code;    // 状态码：200成功，500失败
        private T data;      // 返回数据

        // 私有构造器（通过静态方法创建实例）
        private RoomResult(String msg, int code, T data) {
            this.msg = msg;
            this.code = code;
            this.data = data;
        }

        // 成功：带消息和数据
        public static <T> RoomResult<T> success(String msg, T data) {
            return new RoomResult<>(msg, 200, data);
        }

        // 失败：带自定义消息
        public static <T> RoomResult<T> error(String msg) {
            return new RoomResult<>(msg, 500, null);
        }

        // Getter（JSON序列化必须，无Setter：结果不可修改）
        public String getMsg() { return msg; }
        public int getCode() { return code; }
        public T getData() { return data; }
    }
}