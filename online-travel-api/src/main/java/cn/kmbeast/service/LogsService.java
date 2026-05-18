package cn.kmbeast.service;

import cn.kmbeast.pojo.Logs;
import java.util.List;

/**
 * 日志服务接口
 */
public interface LogsService {
    
    /**
     * 保存日志
     * @param logs 日志对象
     * @return 是否成功
     */
    boolean save(Logs logs);
    
    /**
     * 根据ID删除日志
     * @param id 日志ID
     * @return 是否成功
     */
    boolean removeById(Integer id);
    
    /**
     * 根据ID获取日志
     * @param id 日志ID
     * @return 日志对象
     */
    Logs getById(Integer id);
    
    /**
     * 获取所有日志
     * @return 日志列表
     */
    List<Logs> list();
    
    /**
     * 分页查询日志
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param operation 操作名称
     * @param type 操作类型
     * @param user 操作人
     * @return 分页结果
     */
    Object page(int pageNum, int pageSize, String operation, String type, String user);
    
    /**
     * 批量删除日志
     * @param ids 日志ID列表
     * @return 是否成功
     */
    boolean removeBatchByIds(List<Integer> ids);
} 