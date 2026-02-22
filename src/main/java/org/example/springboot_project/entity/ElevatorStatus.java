package org.example.springboot_project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 电梯状态
 * </p>
 *
 * @author baomidou
 * @since 2026-01-24
 */
@Getter
@Setter
@TableName("elevator_status")
public class ElevatorStatus implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录编号
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 电梯编号
     */
    @TableField("elevator_no")
    private String elevator_no;

    /**
     * 运行状态
     */
    @TableField("status")
    private String status;

    /**
     * 当前楼层
     */
    @TableField("floor")
    private Integer floor;

    /**
     * 运行方向
     */
    @TableField("direction")
    private String direction;

    /**
     * 故障备注
     */
    @TableField("remark")
    private String remark;
}
