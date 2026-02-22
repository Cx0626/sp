package org.example.springboot_project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.springboot_project.entity.ParkingInfo;
import org.apache.ibatis.annotations.Mapper;
import java.util.Map;

@Mapper
public interface ParkingInfoMapper extends BaseMapper<ParkingInfo> {

    // ======================== 原有方法（保留，兼容旧逻辑） ========================
    // 原有分页查询（按车位编号搜索）- 仅返回车位基础数据
    @Select("SELECT " +
            "id, " +
            "parking_no AS parkingNo, " +  // 别名匹配实体属性
            "user_id AS userId, " +        // 别名匹配实体属性
            "status, area, type " +
            "FROM parking_info " +
            "WHERE #{keyword} IS NULL OR parking_no LIKE CONCAT('%', #{keyword}, '%')")
    IPage<ParkingInfo> selectParkingPage(
            Page<ParkingInfo> page,       // Page对象自动处理分页（核心）
            @Param("keyword") String keyword
    );

    // 原有：我的车位分页查询（按用户ID筛选）- 仅返回车位基础数据
    @Select("SELECT " +
            "id, " +
            "parking_no AS parkingNo, " +
            "user_id AS userId, " +
            "status, area, type " +
            "FROM parking_info " +
            "WHERE user_id = #{userId} " +
            "AND (#{keyword} IS NULL OR parking_no LIKE CONCAT('%', #{keyword}, '%'))")
    IPage<ParkingInfo> selectMyParkingPage(
            Page<ParkingInfo> page,
            @Param("userId") Integer userId,
            @Param("keyword") String keyword
    );

    // 总条数查询保持不变
    @Select("SELECT COUNT(*) FROM parking_info WHERE #{keyword} IS NULL OR parking_no LIKE CONCAT('%', #{keyword}, '%')")
    Long selectParkingTotal(@Param("keyword") String keyword);

    // ======================== 新增方法（联表查询用户姓名） ========================
    // 新增：分页查询车位+用户姓名（LEFT JOIN userinfo表）
    @Select("SELECT " +
            "p.id, " +
            "p.parking_no AS parkingNo, " +
            "p.user_id AS userId, " +
            "IFNULL(u.name, '无') AS userName, " +  // 无用户时显示"无"
            "p.status, " +
            "p.area, " +
            "p.type " +
            "FROM parking_info p " +
            "LEFT JOIN userinfo u ON p.user_id = u.id " +  // 联表查询用户姓名
            "WHERE #{keyword} IS NULL OR p.parking_no LIKE CONCAT('%', #{keyword}, '%')")
    IPage<Map<String, Object>> selectParkingPageWithUserName(
            Page<Map<String, Object>> page,
            @Param("keyword") String keyword
    );

    // 新增：我的车位分页查询+用户姓名（LEFT JOIN userinfo表）
    @Select("SELECT " +
            "p.id, " +
            "p.parking_no AS parkingNo, " +
            "p.user_id AS userId, " +
            "IFNULL(u.name, '未知用户') AS userName, " +  // 我的车位默认有用户，无则显示"未知用户"
            "p.status, " +
            "p.area, " +
            "p.type " +
            "FROM parking_info p " +
            "LEFT JOIN userinfo u ON p.user_id = u.id " +
            "WHERE p.user_id = #{userId} " +
            "AND (#{keyword} IS NULL OR p.parking_no LIKE CONCAT('%', #{keyword}, '%'))")
    IPage<Map<String, Object>> selectMyParkingPageWithUserName(
            Page<Map<String, Object>> page,
            @Param("userId") Integer userId,
            @Param("keyword") String keyword
    );
}