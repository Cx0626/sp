package org.example.springboot_project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 门禁控制
 * </p>
 *
 * @author baomidou
 * @since 2026-01-24
 */
@Getter
@Setter
@TableName("access_control")
public class AccessControl implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录编号
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户编号
     */
    @TableField("user_id")
    private Integer user_id;

    /**
     * 门禁编号
     */
    @TableField("door_no")
    private String door_no;

    /**
     * 通行时间
     */
    @TableField("access_time")
    private LocalDateTime access_time;

    /**
     * 通行方式
     */
    @TableField("access_type")
    private String access_type;

    /**
     * 通行状态
     */
    @TableField("status")
    private String status;
}
