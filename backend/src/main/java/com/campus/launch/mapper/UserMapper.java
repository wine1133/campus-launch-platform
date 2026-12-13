package com.campus.launch.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {
    String SAFE = "id,username,real_name AS realName,role,avatar,phone,email,student_no AS studentNo,college,major,bio,status,created_at AS createdAt,updated_at AS updatedAt";

    @Select("SELECT " + SAFE + ",password FROM sys_user WHERE username = #{username} LIMIT 1")
    Map<String,Object> findByUsername(String username);

    @Select("SELECT " + SAFE + " FROM sys_user WHERE id = #{id}")
    Map<String,Object> findById(Long id);

    @Select("<script>SELECT " + SAFE + " FROM sys_user WHERE 1=1 " +
        "<if test='role != null and role != \"\"'>AND role = #{role} </if>" +
        "<if test='keyword != null and keyword != \"\"'>AND (username LIKE CONCAT('%',#{keyword},'%') OR real_name LIKE CONCAT('%',#{keyword},'%') OR college LIKE CONCAT('%',#{keyword},'%')) </if>" +
        "ORDER BY created_at DESC LIMIT #{offset},#{size}</script>")
    List<Map<String,Object>> list(@Param("role") String role, @Param("keyword") String keyword,
                                  @Param("offset") int offset, @Param("size") int size);

    @Select("<script>SELECT COUNT(*) FROM sys_user WHERE 1=1 " +
        "<if test='role != null and role != \"\"'>AND role = #{role} </if>" +
        "<if test='keyword != null and keyword != \"\"'>AND (username LIKE CONCAT('%',#{keyword},'%') OR real_name LIKE CONCAT('%',#{keyword},'%') OR college LIKE CONCAT('%',#{keyword},'%')) </if></script>")
    long count(@Param("role") String role, @Param("keyword") String keyword);

    @Insert("INSERT INTO sys_user(username,password,real_name,role,avatar,phone,email,student_no,college,major,bio,status) " +
        "VALUES(#{username},#{password},#{realName},#{role},#{avatar},#{phone},#{email},#{studentNo},#{college},#{major},#{bio},1)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Map<String,Object> user);

    @Update("UPDATE sys_user SET real_name=#{realName},avatar=#{avatar},phone=#{phone},email=#{email}," +
        "student_no=#{studentNo},college=#{college},major=#{major},bio=#{bio} WHERE id=#{id}")
    int updateProfile(Map<String,Object> user);

    @Update("UPDATE sys_user SET password=#{password} WHERE id=#{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Update("<script>UPDATE sys_user SET role=#{role},real_name=#{realName},phone=#{phone},email=#{email}," +
        "student_no=#{studentNo},college=#{college},major=#{major},status=#{status}" +
        "<if test='password != null and password != \"\"'>,password=#{password}</if> WHERE id=#{id}</script>")
    int adminUpdate(Map<String,Object> user);

    @Update("UPDATE sys_user SET status=#{status} WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("DELETE FROM sys_user WHERE id=#{id}")
    int delete(Long id);

    @Select("SELECT COUNT(*) FROM sys_user WHERE role=#{role} AND status=1")
    long countActiveRole(String role);
}
