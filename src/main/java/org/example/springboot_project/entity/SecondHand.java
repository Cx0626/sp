package org.example.springboot_project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.math.BigDecimal;
import java.util.List;

/**
 * 二手商品实体类（对应数据库second_hand表）
 * 适配JSON类型存储多图片URL数组
 */
@Data
@TableName(value = "second_hand", autoResultMap = true) // 关键：开启自动结果映射，适配类型处理器
public class SecondHand {
    /** 商品主键ID（自增） */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 发布用户ID */
    private Integer user_id;

    /** 商品名称 */
    private String goods_name;

    /** 商品价格（高精度，避免浮点误差） */
    private BigDecimal price;

    /** 交易状态：待交易/已成交/已下架 */
    private String status;

    /** 商品分类：数码/家具/服饰等 */
    private String category;

    /** 商品描述 */
    private String goods_desc;

    /**
     * 商品图片URL数组（适配数据库JSON字段）
     * 关键改动：从String改为List<String>，并配置JSON类型处理器
     */
    @TableField(
            value = "pic_url",
            jdbcType = JdbcType.VARCHAR,
            typeHandler = JacksonTypeHandler.class // 自动完成List<String> ↔ JSON字符串转换
    )
    private List<String> pic_url; // 替换原String类型
}