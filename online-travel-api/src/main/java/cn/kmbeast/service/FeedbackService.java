package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.FeedbackQueryDto;
import cn.kmbeast.pojo.entity.Feedback;
import cn.kmbeast.pojo.vo.FeedbackVO;

import java.util.List;

/**
 * 意见反馈服务接口
 */
public interface FeedbackService {

    Result<Void> save(Feedback feedback);

    Result<Void> update(Feedback feedback);

    Result<String> delete(Integer id);

    Result<Void> batchDelete(List<Integer> ids);

    Result<Feedback> getDetail(Integer id);

    Result<List<FeedbackVO>> query(FeedbackQueryDto dto);
} 