package org.example.springboot_project.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 二手商品入参DTO
 */
@Data
public class SecondHandDTO {
    private Integer id;             // 商品ID（修改时用）
    private Integer user_id;        // 发布用户ID
    private String goods_name;      // 商品名称
    private BigDecimal price;       // 商品价格
    private String status;          // 交易状态
    private String category;        // 商品分类
    private String goods_desc;      // 商品描述
    private List<String> pic_url;   // 商品图片URL数组（核心修改）
}