package org.example.springboot_project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty; // 关键：新增JSON注解导入
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 用户信息
 * </p>
 *
 * @author baomidou
 * @since 2025-12-17
 */
@Getter
@Setter
@TableName("userinfo") // 精准匹配数据库表名：userinfo
public class Userinfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户编号（主键，与parking_info表的user_id关联）
     */
    @TableId(value = "id", type = IdType.AUTO) // 自增主键，匹配数据库id字段
    private Integer id;

    /**
     * 用户姓名（核心字段：车位控制器中需查询该字段展示）
     */
    @TableField("name") // 精准匹配数据库name字段
    private String name;

    /**
     * 联系电话
     */
    @TableField("phone")
    private String phone;

    /**
     * 头像链接
     */
    @TableField("picurl")
    private String picurl;

    /**
     * 电子邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 用户角色
     */
    @TableField("role")
    private String role;

    /**
     * 用户年龄
     */
    @TableField("age")
    private Integer age;

    /**
     * 用户性别
     */
    @TableField("sex")
    private String sex;

    /**
     * 登录密码
     */
    @TableField("password")
    private String password;

    /**
     * 个人简介
     */
    @TableField("intro")
    private String intro;

    /**
     * 所属楼栋号
     * 核心优化1：MyBatis-Plus映射数据库字段building_id
     * 核心优化2：JSON序列化时映射为前端的buildingNo
     */
    @JsonProperty("buildingNo") // 关键新增：前端接收的字段名
    @TableField(value = "building_id")
    private Integer buildingId; // 后端驼峰命名（符合Java规范）

    /**
     * 房间号
     * 核心优化1：MyBatis-Plus映射数据库字段room_num
     * 核心优化2：JSON序列化时映射为前端的roomNo
     */
    @JsonProperty("roomNo") // 关键新增：前端接收的字段名
    @TableField(value = "room_num")
    private String roomNum; // 后端驼峰命名（符合Java规范）

    // ========== 可选：添加toString方法，便于调试 ==========
    @Override
    public String toString() {
        return "Userinfo{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", buildingId=" + buildingId +
                ", roomNum='" + roomNum + '\'' +
                '}';
    }
}