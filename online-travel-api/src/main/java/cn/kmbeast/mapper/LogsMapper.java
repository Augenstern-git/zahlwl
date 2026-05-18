package cn.kmbeast.mapper;

import cn.kmbeast.pojo.Logs;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LogsMapper {
    
    @Insert("INSERT INTO logs(operation, type, ip, user, time) VALUES(#{operation}, #{type}, #{ip}, #{user}, #{time})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Logs logs);
    
    @Delete("DELETE FROM logs WHERE id = #{id}")
    int deleteById(Integer id);
    
    @Select("SELECT * FROM logs WHERE id = #{id}")
    Logs selectById(Integer id);
    
    @Select("<script>" +
            "SELECT * FROM logs" +
            "<where>" +
            "<if test='operation != null and operation != \"\"'>" +
            "   AND operation LIKE CONCAT('%', #{operation}, '%')" +
            "</if>" +
            "<if test='type != null and type != \"\"'>" +
            "   AND type = #{type}" +
            "</if>" +
            "<if test='user != null and user != \"\"'>" +
            "   AND user LIKE CONCAT('%', #{user}, '%')" +
            "</if>" +
            "</where>" +
            "ORDER BY id DESC" +
            "</script>")
    List<Logs> selectByCondition(@Param("operation") String operation, @Param("type") String type, @Param("user") String user);
    
    @Select("SELECT * FROM logs ORDER BY id DESC")
    List<Logs> selectAll();
    
    @Delete("<script>" +
            "DELETE FROM logs WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int deleteBatch(@Param("ids") List<Integer> ids);
} 