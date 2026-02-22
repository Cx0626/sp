package org.example.springboot_project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 场地预约
 * </p>
 *
 * @author baomidou
 * @since 2026-01-24
 */
@Getter
@Setter
@TableName("venue_booking")
public class VenueBooking implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 预约编号
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户编号
     */
    @TableField("user_id")
    private Integer user_id;

    /**
     * 场地编号
     */
    @TableField("venue_no")
    private String venue_no;

    /**
     * 场地名称
     */
    @TableField("venue_name")
    private String venue_name;

    /**
     * 预约日期
     */
    @TableField("book_date")
    private LocalDate book_date;

    /**
     * 开始时间
     */
    @TableField("start_time")
    private LocalTime start_time;

    /**
     * 结束时间
     */
    @TableField("end_time")
    private LocalTime end_time;

    /**
     * 预约状态
     */
    @TableField("status")
    private String status;
}
