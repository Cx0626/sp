package org.example.springboot_project.controller;

import org.example.springboot_project.dto.SecondHandDTO;
import org.example.springboot_project.entity.SecondHand;
import org.example.springboot_project.result.Result;
import org.example.springboot_project.service.SecondHandService;
import org.example.springboot_project.vo.SecondHandVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import org.springframework.beans.factory.annotation.Autowired;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 二手商品控制器
 * 功能：二手商品的新增、修改、删除、查询、分页筛选
 * 适配：DTO/VO分层 + 多图片URL数组 + 全局统一返回结果 + 权限校验
 */
@RestController
@CrossOrigin("*") // 生产环境建议替换为具体域名，如：@CrossOrigin("http://localhost:8080")
@RequestMapping("/secondHand")
public class SecondHandController {

    @Autowired
    private SecondHandService secondHandService;

    /**
     * 新增二手商品
     * @param dto 商品入参DTO（包含多图片URL数组）
     * @return 操作结果
     */
    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody SecondHandDTO dto) {
        try {
            // 1. 参数校验（语义化状态码：400参数错误）
            if (dto.getUser_id() == null || dto.getUser_id() <= 0) {
                return Result.badRequest("发布用户ID不能为空且必须为正整数");
            }
            if (!StringUtils.hasText(dto.getGoods_name())) {
                return Result.badRequest("商品名称不能为空");
            }
            if (dto.getPrice() == null) {
                return Result.badRequest("商品价格不能为空");
            }
            if (dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.badRequest("商品价格必须大于0");
            }
            if (!StringUtils.hasText(dto.getStatus())) {
                return Result.badRequest("交易状态不能为空（可选：待交易/已成交/已下架）");
            }
            if (!StringUtils.hasText(dto.getCategory())) {
                return Result.badRequest("商品分类不能为空（如：数码/家具/服饰）");
            }

            // 2. DTO转实体类
            SecondHand entity = new SecondHand();
            BeanUtils.copyProperties(dto, entity);

            // 3. 兼容图片数组空值：空值转为空数组，避免数据库存储NULL
            if (entity.getPic_url() == null) {
                entity.setPic_url(List.of());
            }

            // 4. 保存商品
            boolean success = secondHandService.save(entity);
            return success ? Result.success("商品发布成功", true) : Result.error("商品发布失败");
        } catch (Exception e) {
            e.printStackTrace(); // 生产环境建议替换为日志框架（如logback/log4j2）
            return Result.error("商品发布异常：" + e.getMessage());
        }
    }

    /**
     * 修改二手商品（仅能修改自己发布的商品）
     * @param dto 商品入参DTO（包含商品ID和修改信息）
     * @return 操作结果
     */
    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody SecondHandDTO dto) {
        try {
            // 1. 主键校验
            if (dto.getId() == null || dto.getId() <= 0) {
                return Result.badRequest("商品ID不能为空且必须为正整数");
            }
            if (dto.getUser_id() == null || dto.getUser_id() <= 0) {
                return Result.badRequest("操作用户ID不能为空且必须为正整数");
            }

            // 2. 校验商品是否存在（语义化状态码：404资源不存在）
            SecondHand existEntity = secondHandService.getById(dto.getId());
            if (existEntity == null) {
                return Result.notFound("商品不存在，无法修改");
            }

            // 3. 权限校验（语义化状态码：403禁止访问）
            if (!existEntity.getUser_id().equals(dto.getUser_id())) {
                return Result.forbidden("无权修改他人发布的商品");
            }

            // 4. 参数补充校验
            if (dto.getPrice() != null && dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.badRequest("商品价格必须大于0");
            }

            // 5. DTO转实体类
            SecondHand entity = new SecondHand();
            BeanUtils.copyProperties(dto, entity);

            // 6. 兼容图片数组空值
            if (entity.getPic_url() == null) {
                entity.setPic_url(List.of());
            }

            // 7. 更新商品
            boolean success = secondHandService.updateById(entity);
            return success ? Result.success("商品修改成功", true) : Result.error("商品修改失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("商品修改异常：" + e.getMessage());
        }
    }

    /**
     * 删除二手商品（仅能删除自己发布的商品）
     * @param id 商品ID
     * @param user_id 操作用户ID
     * @return 操作结果
     */
    @GetMapping("/delete/{id}")
    public Result<Boolean> delete(
            @PathVariable Integer id,
            @RequestParam Integer user_id
    ) {
        try {
            // 1. 参数校验
            if (id == null || id <= 0) {
                return Result.badRequest("商品ID不能为空且必须为正整数");
            }
            if (user_id == null || user_id <= 0) {
                return Result.badRequest("操作用户ID不能为空且必须为正整数");
            }

            // 2. 校验商品是否存在
            SecondHand existEntity = secondHandService.getById(id);
            if (existEntity == null) {
                return Result.notFound("商品不存在，无法删除");
            }

            // 3. 权限校验
            if (!existEntity.getUser_id().equals(user_id)) {
                return Result.forbidden("无权删除他人发布的商品");
            }

            // 4. 删除商品
            boolean success = secondHandService.removeById(id);
            return success ? Result.success("商品删除成功", true) : Result.error("商品删除失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("商品删除异常：" + e.getMessage());
        }
    }

    /**
     * 查询单个商品详情
     * @param id 商品ID
     * @return 商品VO（包含多图片URL数组）
     */
    @GetMapping("/get/{id}")
    public Result<SecondHandVO> getById(@PathVariable Integer id) {
        try {
            // 1. 参数校验
            if (id == null || id <= 0) {
                return Result.badRequest("商品ID不能为空且必须为正整数");
            }

            // 2. 查询商品
            SecondHand entity = secondHandService.getById(id);
            if (entity == null) {
                return Result.notFound("商品不存在");
            }

            // 3. 实体转VO（仅返回前端需要的字段）
            SecondHandVO vo = new SecondHandVO();
            BeanUtils.copyProperties(entity, vo);

            return Result.success("商品查询成功", vo);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("商品查询异常：" + e.getMessage());
        }
    }

    /**
     * 查询所有商品（返回VO列表）
     * @return 商品VO列表
     */
    @GetMapping("/list")
    public Result<List<SecondHandVO>> getAll() {
        try {
            // 1. 查询所有商品
            List<SecondHand> entityList = secondHandService.list();

            // 2. 实体列表转VO列表
            List<SecondHandVO> voList = entityList.stream()
                    .map(entity -> {
                        SecondHandVO vo = new SecondHandVO();
                        BeanUtils.copyProperties(entity, vo);
                        return vo;
                    })
                    .collect(Collectors.toList());

            return Result.success("商品列表查询成功", voList);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("商品列表查询异常：" + e.getMessage());
        }
    }

    /**
     * 分页查询商品（支持商品名称模糊搜索、用户ID精准筛选）
     * @param pageNum 页码（默认1）
     * @param pageSize 页大小（默认12，最大100）
     * @param goodsName 商品名称（模糊搜索）
     * @param user_id 用户ID（精准筛选“我的商品”）
     * @return 分页VO数据
     */
    @GetMapping("/page")
    public Result<IPage<SecondHandVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "12") Integer pageSize,
            @RequestParam(required = false) String goodsName,
            @RequestParam(required = false) Integer user_id
    ) {
        try {
            // 1. 分页参数校验
            if (pageNum < 1) {
                pageNum = 1;
            }
            if (pageSize < 1 || pageSize > 100) {
                pageSize = 12; // 限制最大页大小，避免性能问题
            }

            // 2. 构建分页对象和查询条件
            Page<SecondHand> page = new Page<>(pageNum, pageSize);
            QueryWrapper<SecondHand> queryWrapper = new QueryWrapper<>();

            // 2.1 商品名称模糊筛选
            if (StringUtils.hasText(goodsName)) {
                queryWrapper.like("goods_name", goodsName);
            }
            // 2.2 用户ID精准筛选（我的商品）
            if (user_id != null && user_id > 0) {
                queryWrapper.eq("user_id", user_id);
            }
            // 2.3 按商品ID倒序（最新发布的商品在前）
            queryWrapper.orderByDesc("id");

            // 3. 分页查询
            IPage<SecondHand> entityPage = secondHandService.page(page, queryWrapper);

            // 4. 分页实体转分页VO
            IPage<SecondHandVO> voPage = entityPage.convert(entity -> {
                SecondHandVO vo = new SecondHandVO();
                BeanUtils.copyProperties(entity, vo);
                return vo;
            });

            return Result.success("商品分页查询成功", voPage);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("商品分页查询异常：" + e.getMessage());
        }
    }
}