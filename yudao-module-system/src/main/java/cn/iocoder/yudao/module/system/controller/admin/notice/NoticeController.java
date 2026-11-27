package cn.iocoder.yudao.module.system.controller.admin.notice;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.controller.admin.notice.vo.NoticePageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.notice.vo.NoticeRespVO;
import cn.iocoder.yudao.module.system.controller.admin.notice.vo.NoticeSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.notice.NoticeDO;
import cn.iocoder.yudao.module.system.dal.dataobject.notify.NotifyTemplateDO;
import cn.iocoder.yudao.module.system.service.notice.NoticeService;
import cn.iocoder.yudao.module.system.service.notify.NotifyMessageService;
import cn.iocoder.yudao.module.system.service.notify.NotifySendService;
import cn.iocoder.yudao.module.system.service.notify.NotifyTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 通知公告")
@RestController
@RequestMapping("/system/notice")
@Validated
public class NoticeController {

    /**
     * 公告推送的站内信模板约定编码：存在且启用、且占位符全部落在 {title}/{content} 内时经 NotifySendService 发送；
     * 否则按内置「通知公告」语义直发内容（S4 定口径 DEC-005 站内信为主）。
     */
    private static final String NOTICE_PUSH_TEMPLATE_CODE = "notice";

    /**
     * 全仓 grep 核查结论（S5 改造前）：/system/notice/push 的后端实现与调用点仅本端点一处；
     * 前端唯一调用方为通知公告菜单（tms-frontend/src/api/system/notice/index.ts）。
     * 「notice-push」消息类型的消费者仅 infra 的 SSE/WebSocket 演示页（只监听事件，不调用本端点），不构成调用方依赖。
     * 故原地改造为站内信广播，无需保留原 WebSocket/SSE 推送路径。
     */
    @Resource
    private NoticeService noticeService;

    @Resource
    private AdminUserApi adminUserApi;

    @Resource
    private NotifySendService notifySendService;

    @Resource
    private NotifyMessageService notifyMessageService;

    @Resource
    private NotifyTemplateService notifyTemplateService;

    @PostMapping("/create")
    @Operation(summary = "创建通知公告")
    @PreAuthorize("@ss.hasPermission('system:notice:create')")
    public CommonResult<Long> createNotice(@Valid @RequestBody NoticeSaveReqVO createReqVO) {
        Long noticeId = noticeService.createNotice(createReqVO);
        return success(noticeId);
    }

    @PutMapping("/update")
    @Operation(summary = "修改通知公告")
    @PreAuthorize("@ss.hasPermission('system:notice:update')")
    public CommonResult<Boolean> updateNotice(@Valid @RequestBody NoticeSaveReqVO updateReqVO) {
        noticeService.updateNotice(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除通知公告")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:notice:delete')")
    public CommonResult<Boolean> deleteNotice(@RequestParam("id") Long id) {
        noticeService.deleteNotice(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除通知公告")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('system:notice:delete')")
    public CommonResult<Boolean> deleteNoticeList(@RequestParam("ids") List<Long> ids) {
        noticeService.deleteNoticeList(ids);
        return success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "获取通知公告列表")
    @PreAuthorize("@ss.hasPermission('system:notice:query')")
    public CommonResult<PageResult<NoticeRespVO>> getNoticePage(@Validated NoticePageReqVO pageReqVO) {
        PageResult<NoticeDO> pageResult = noticeService.getNoticePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, NoticeRespVO.class));
    }

    @GetMapping("/get")
    @Operation(summary = "获得通知公告")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:notice:query')")
    public CommonResult<NoticeRespVO> getNotice(@RequestParam("id") Long id) {
        NoticeDO notice = noticeService.getNotice(id);
        return success(BeanUtils.toBean(notice, NoticeRespVO.class));
    }

    @PostMapping("/push")
    @Operation(summary = "推送通知公告", description = "把公告标题/内容生成站内信，广播给全体启用状态的管理端用户（S5 口径：推送 = 发站内信，二次确认）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:notice:update')")
    public CommonResult<Boolean> push(@RequestParam("id") Long id) {
        NoticeDO notice = noticeService.getNotice(id);
        Assert.notNull(notice, "公告不能为空");
        // 广播对象：全体启用状态的管理端用户（DEC-MSG-006 全量广播口径）
        List<AdminUserRespDTO> users = adminUserApi.getUserListByStatus(CommonStatusEnum.ENABLE.getStatus());
        // 优先经 NotifySendService 走约定模板（编码 notice，占位符须全部落在 {title}/{content} 内）
        NotifyTemplateDO template = notifyTemplateService.getNotifyTemplateByCodeFromCache(NOTICE_PUSH_TEMPLATE_CODE);
        boolean useTemplate = template != null
                && CommonStatusEnum.ENABLE.getStatus().equals(template.getStatus())
                && (template.getParams() == null || template.getParams().stream()
                        .allMatch(param -> "title".equals(param) || "content".equals(param)));
        if (useTemplate) {
            Map<String, Object> templateParams = new HashMap<>();
            templateParams.put("title", notice.getTitle());
            templateParams.put("content", notice.getContent());
            for (AdminUserRespDTO user : users) {
                notifySendService.sendSingleNotifyToAdmin(user.getId(), template.getCode(), templateParams);
            }
            return success(true);
        }
        // 无合适模板：按内置「通知公告」语义直发内容——模板快照字段取公告值，templateId 置 0 表示无对应模板记录，参数为空
        NotifyTemplateDO builtin = NotifyTemplateDO.builder()
                .id(0L).code(NOTICE_PUSH_TEMPLATE_CODE).name(notice.getTitle()).nickname("通知公告")
                .type(notice.getType()).content(notice.getContent())
                .params(Collections.emptyList()).status(CommonStatusEnum.ENABLE.getStatus()).build();
        for (AdminUserRespDTO user : users) {
            notifyMessageService.createNotifyMessage(user.getId(), UserTypeEnum.ADMIN.getValue(),
                    builtin, notice.getContent(), Collections.emptyMap());
        }
        return success(true);
    }

}
