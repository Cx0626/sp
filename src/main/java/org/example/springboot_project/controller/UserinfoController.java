package org.example.springboot_project.controller;

import org.example.springboot_project.entity.Userinfo;
import org.example.springboot_project.service.UserinfoService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;


@RestController  // 返回json格式
@CrossOrigin("*") // 支持跨域请求
@RequestMapping("/userinfo") // 父路径配置
public class UserinfoController {
    // 新增日志对象，用于验证参数接收
    private static final Logger log = LoggerFactory.getLogger(UserinfoController.class);

    // 优化：注入变量名改为小驼峰（符合Java规范）
    @Autowired
    private UserinfoService userinfoService;

    // 新增（核心：适配前端传递的buildingNo/roomNo字段名）
    @RequestMapping("/save")
    public UserinfoResult<Boolean> save(@RequestBody Userinfo entity) {
        try {
            // 关键修改1：日志打印字段名和前端保持一致（便于排查）
            log.info("接收注册参数：楼栋号={}, 房间号={}", entity.getBuildingId(), entity.getRoomNum());

            // 优化：空值防御（可选）
            if (entity.getBuildingId() == null) {
                log.warn("楼栋号未传递，默认设为0");
                entity.setBuildingId(0);
            }
            if (entity.getRoomNum() == null || entity.getRoomNum().isEmpty()) {
                log.warn("房间号未传递，默认设为空字符串");
                entity.setRoomNum("");
            }

            boolean success = userinfoService.save(entity);
            return UserinfoResult.success("新增成功", success);
        } catch (Exception e) {
            log.error("新增用户异常", e); // 打印异常堆栈，方便排查
            return UserinfoResult.error("新增异常：" + e.getMessage());
        }
    }

    // 修改（核心：确保前端传递的buildingNo/roomNo能正确映射到实体类的buildingId/roomNum）
    @RequestMapping("/update")
    public UserinfoResult<Boolean> update(@RequestBody Userinfo entity) {
        try {
            // 关键修改2：打印修改的楼栋号/房间号，验证参数接收
            log.info("修改用户ID={}的楼栋号={}, 房间号={}", entity.getId(), entity.getBuildingId(), entity.getRoomNum());

            boolean success = userinfoService.updateById(entity);
            return UserinfoResult.success("修改成功", success);
        } catch (Exception e) {
            log.error("修改用户异常", e);
            return UserinfoResult.error("修改异常：" + e.getMessage());
        }
    }

    // 删除（无需调整）
    @RequestMapping("/delete/{id}")
    public UserinfoResult<Boolean> delete(@PathVariable Integer id) {
        try {
            boolean success = userinfoService.removeById(id);
            return UserinfoResult.success("删除成功", success);
        } catch (Exception e) {
            log.error("删除用户异常", e);
            return UserinfoResult.error("删除异常：" + e.getMessage());
        }
    }

    // 查单个（核心：确保返回的JSON字段名和前端匹配）
    @RequestMapping("/get/{id}")
    public UserinfoResult<Userinfo> getById(@PathVariable Integer id) {
        try {
            Userinfo data = userinfoService.getById(id);

            // 关键修改3：日志打印查询结果，验证数据返回
            if (data != null) {
                log.info("查询用户ID={}：楼栋号={}, 房间号={}", id, data.getBuildingId(), data.getRoomNum());
            }

            return data != null ? UserinfoResult.success("查询成功", data) : UserinfoResult.error("数据不存在");
        } catch (Exception e) {
            log.error("查询单个用户异常", e);
            return UserinfoResult.error("查询异常：" + e.getMessage());
        }
    }

    // 查全部（无需调整）
    @RequestMapping("/list")
    public UserinfoResult<List<Userinfo>> getAll() {
        try {
            List<Userinfo> list = userinfoService.list();
            return UserinfoResult.success("查询成功", list);
        } catch (Exception e) {
            log.error("查询全部用户异常", e);
            return UserinfoResult.error("查询异常：" + e.getMessage());
        }
    }

    // 分页查询（优化：搜索字段注释更清晰）
    @RequestMapping("/page")
    public UserinfoResult<IPage<Userinfo>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            // 搜索参数：keyword（非必传）
            @RequestParam(required = false) String keyword
    ) {
        try {
            Page<Userinfo> page = new Page<>(pageNum, pageSize);
            QueryWrapper<Userinfo> queryWrapper = new QueryWrapper<>();

            // 优化：支持多字段搜索（姓名/手机号/楼栋号/房间号）
            if (StringUtils.hasText(keyword)) {
                queryWrapper.like("name", keyword)
                        .or().like("phone", keyword)
                        // 关键：数据库字段名是下划线格式（building_id/room_num），必须和数据库一致
                        .or().like("building_id", keyword)
                        .or().like("room_num", keyword);
            }

            IPage<Userinfo> resultPage = userinfoService.page(page, queryWrapper);
            return UserinfoResult.success("分页查询成功", resultPage);
        } catch (Exception e) {
            log.error("分页查询用户异常", e);
            return UserinfoResult.error("分页查询异常：" + e.getMessage());
        }
    }

    // ======================== 专属返回结果类（UserinfoResult） ========================
    public static class UserinfoResult<T> {
        private String msg;  // 消息提示
        private int code;    // 状态码：200成功，500失败
        private T data;      // 返回数据

        // 私有构造器（通过静态方法创建实例）
        private UserinfoResult(String msg, int code, T data) {
            this.msg = msg;
            this.code = code;
            this.data = data;
        }

        // 成功：带消息和数据
        public static <T> UserinfoResult<T> success(String msg, T data) {
            return new UserinfoResult<>(msg, 200, data);
        }

        // 失败：带自定义消息
        public static <T> UserinfoResult<T> error(String msg) {
            return new UserinfoResult<>(msg, 500, null);
        }

        // Getter（JSON序列化必须，无Setter：结果不可修改）
        public String getMsg() { return msg; }
        public int getCode() { return code; }
        public T getData() { return data; }
    }
    // =========================================================================
}