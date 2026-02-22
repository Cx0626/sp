package org.example.springboot_project.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 二手商品出参VO
 */
@Data
public class SecondHandVO {
    private Integer id;             // 商品ID
    private Integer user_id;        // 发布用户ID
    private String goods_name;      // 商品名称
    private BigDecimal price;       // 商品价格
    private String status;          // 交易状态
    private String category;        // 商品分类
    private String goods_desc;      // 商品描述
    private List<String> pic_url;   // 商品图片URL数组
    private Date create_time;       // 创建时间（如果表中有该字段）
    private Date update_time;       // 更新时间（如果表中有该字段）
}