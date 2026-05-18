package cn.kmbeast.controller;

import cn.kmbeast.aop.Pager;
import cn.kmbeast.aop.Protector;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.FeedbackQueryDto;
import cn.kmbeast.pojo.entity.Feedback;
import cn.kmbeast.pojo.vo.FeedbackVO;
import cn.kmbeast.service.FeedbackService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 意见反馈的控制器
 */
@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Resource
    private FeedbackService feedbackService;

    /**
     * 意见反馈新增
     *
     * @param feedback 意见反馈实体
     * @return Result<Void>
     */
    @PostMapping(value = "/save")
    @ResponseBody
    public Result<Void> save(@RequestBody Feedback feedback) {
        return feedbackService.save(feedback);
    }

    /**
     * 意见反馈修改
     *
     * @param feedback 意见反馈实体
     * @return Result<Void>
     */
    @PutMapping(value = "/update")
    @ResponseBody
    public Result<Void> update(@RequestBody Feedback feedback) {
        return feedbackService.update(feedback);
    }

    /**
     * 意见反馈批量删除
     *
     * @param ids 意见反馈Id列表
     * @return Result<Void>
     */
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<Void> batchDelete(@RequestBody List<Integer> ids) {
        return feedbackService.batchDelete(ids);
    }

    /**
     * 查询意见反馈详情
     *
     * @param id 意见反馈ID
     * @return Result<Feedback>
     */
    @GetMapping(value = "/detail/{id}")
    @ResponseBody
    public Result<Feedback> getDetail(@PathVariable Integer id) {
        return feedbackService.getDetail(id);
    }

    /**
     * 查询意见反馈
     *
     * @return Result<List<FeedbackVO>>
     */
    @Pager
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<FeedbackVO>> query(@RequestBody FeedbackQueryDto dto) {
        return feedbackService.query(dto);
    }

    /**
     * 根据ID删除意见反馈
     *
     * @return Result<String>
     */
    @Protector
    @DeleteMapping(value = "/delete/{id}")
    @ResponseBody
    public Result<String> delete(@PathVariable Integer id) {
        return feedbackService.delete(id);
    }
} 