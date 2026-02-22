package org.example.springboot_project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Setter; // 新增：强制生成setter

@Data
@Setter // 双重保障：即使@Data失效，也会生成setter
@TableName("parking_info")
public class ParkingInfo {
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("parking_no")
    @JsonProperty("parkingNo")
    private String parkingNo;

    @TableField("user_id")
    @JsonProperty("userId")
    private Integer userId;

    private String status;
    private String area;
    private String type;

    @TableField(exist = false)
    private String remark;
}