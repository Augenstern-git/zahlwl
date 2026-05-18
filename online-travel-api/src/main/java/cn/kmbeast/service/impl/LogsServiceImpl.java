package cn.kmbeast.service.impl;

import cn.kmbeast.mapper.LogsMapper;
import cn.kmbeast.pojo.Logs;
import cn.kmbeast.service.LogsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LogsServiceImpl implements LogsService {
    
    @Autowired
    private LogsMapper logsMapper;
    
    @Override
    public boolean save(Logs logs) {
        return logsMapper.insert(logs) > 0;
    }
    
    @Override
    public boolean removeById(Integer id) {
        return logsMapper.deleteById(id) > 0;
    }
    
    @Override
    public Logs getById(Integer id) {
        return logsMapper.selectById(id);
    }
    
    @Override
    public List<Logs> list() {
        return logsMapper.selectAll();
    }
    
    @Override
    public Object page(int pageNum, int pageSize, String operation, String type, String user) {
        // 手动分页
        int offset = (pageNum - 1) * pageSize;
        List<Logs> logs = logsMapper.selectByCondition(operation, type, user);
        
        // 获取总记录数
        int total = logs.size();
        
        // 手动截取当前页的数据
        int endIndex = Math.min(offset + pageSize, total);
        List<Logs> pageData = logs.subList(offset, endIndex);
        
        // 构造分页结果
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageData);
        result.put("total", total);
        result.put("size", pageSize);
        result.put("current", pageNum);
        result.put("pages", (total + pageSize - 1) / pageSize);
        
        return result;
    }
    
    @Override
    public boolean removeBatchByIds(List<Integer> ids) {
        return logsMapper.deleteBatch(ids) > 0;
    }
} 