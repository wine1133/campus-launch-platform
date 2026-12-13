package com.campus.launch.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface GenericAdminMapper {
    @Select("""
<script>SELECT * FROM ${table}
        <where>
            <if test='status != null and status != \"\"'>AND status=#{status}</if>
            <if test='keyword != null and keyword != \"\"'>
                AND (<foreach collection='keywordColumns' item='col' separator=' OR '>${col} LIKE CONCAT('%',#{keyword},'%')</foreach>)
            </if>
        </where>
        ORDER BY ${orderBy} DESC LIMIT #{offset},#{size}</script>""")
    List<Map<String,Object>> list(@Param("table") String table,@Param("status") String status,@Param("keyword") String keyword,
                                  @Param("keywordColumns") List<String> keywordColumns,@Param("orderBy") String orderBy,
                                  @Param("offset") int offset,@Param("size") int size);

    @Select("""
<script>SELECT COUNT(*) FROM ${table}
        <where>
            <if test='status != null and status != \"\"'>AND status=#{status}</if>
            <if test='keyword != null and keyword != \"\"'>
                AND (<foreach collection='keywordColumns' item='col' separator=' OR '>${col} LIKE CONCAT('%',#{keyword},'%')</foreach>)
            </if>
        </where></script>""")
    long count(@Param("table") String table,@Param("status") String status,@Param("keyword") String keyword,
               @Param("keywordColumns") List<String> keywordColumns);

    @Select("SELECT * FROM ${table} WHERE id=#{id}")
    Map<String,Object> find(@Param("table") String table,@Param("id") Long id);

    @Insert("""
<script>INSERT INTO ${table}
        (<foreach collection='columns' item='col' separator=','>${col}</foreach>)
        VALUES (<foreach collection='values' item='value' separator=','>#{value}</foreach>)</script>""")
    @Options(useGeneratedKeys=true,keyProperty="record.id")
    int insert(@Param("table") String table,@Param("columns") List<String> columns,@Param("values") List<Object> values,@Param("record") Map<String,Object> record);

    @Select("SELECT LAST_INSERT_ID()")
    Long lastId();

    @Update("UPDATE ${table} SET ${setClause} WHERE id=#{id}")
    int update(@Param("table") String table,@Param("setClause") String setClause,@Param("values") Map<String,Object> values,@Param("id") Long id);

    @Delete("DELETE FROM ${table} WHERE id=#{id}")
    int delete(@Param("table") String table,@Param("id") Long id);
}
