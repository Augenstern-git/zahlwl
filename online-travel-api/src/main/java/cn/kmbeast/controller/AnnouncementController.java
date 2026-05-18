package cn.kmbeast.controller;

import cn.kmbeast.aop.Pager;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.AnnouncementQueryDto;
import cn.kmbeast.pojo.entity.Announcement;
import cn.kmbeast.pojo.vo.AnnouncementVO;
import cn.kmbeast.service.AnnouncementService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 公告的控制器
 */
@RestController
@RequestMapping("/announcement")
public class AnnouncementController {

    @Resource
    private AnnouncementService announcementService;

    /**
     * 公告新增
     *
     * @param announcement 公告实体
     * @return Result<Void>
     */
    @PostMapping(value = "/save")
    @ResponseBody
    public Result<Void> save(@RequestBody Announcement announcement) {
        return announcementService.save(announcement);
    }

    /**
     * 公告修改
     *
     * @param announcement 公告实体
     * @return Result<Void>
     */
    @PutMapping(value = "/update")
    @ResponseBody
    public Result<Void> update(@RequestBody Announcement announcement) {
        return announcementService.update(announcement);
    }

    /**
     * 公告批量删除
     *
     * @param ids 公告Id列表
     * @return Result<Void>
     */
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<Void> batchDelete(@RequestBody List<Integer> ids) {
        return announcementService.batchDelete(ids);
    }

    /**
     * 查询公告
     *
     * @return Result<List<AnnouncementVO>>
     */
    @Pager
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<AnnouncementVO>> query(@RequestBody AnnouncementQueryDto dto) {
        return announcementService.query(dto);
    }

} 