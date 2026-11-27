package cn.iocoder.yudao.module.system.controller.admin.notify;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessageExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessageMyPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessagePageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessageResendReqVO;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessageRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.notify.NotifyMessageDO;
import cn.iocoder.yudao.module.system.service.notify.NotifyMessageExportTaskService;
import cn.iocoder.yudao.module.system.service.notify.NotifyMessageService;
import cn.iocoder.yudao.module.system.service.notify.NotifySendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 我的站内信")
@RestController
@RequestMapping("/system/notify-message")
@Validated
public class NotifyMessageController {

    @Resource
    private NotifyMessageService notifyMessageService;

    @Resource
    private NotifySendService notifySendService;

    @Resource
    private NotifyMessageExportTaskService notifyMessageExportTaskService;

    // ========== 管理所有的站内信 ==========

    @GetMapping("/get")
    @Operation(summary = "获得站内信")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:notify-message:query')")
    public CommonResult<NotifyMessageRespVO> getNotifyMessage(@RequestParam("id") Long id) {
        NotifyMessageDO message = notifyMessageService.getNotifyMessage(id);
        return success(BeanUtils.toBean(message, NotifyMessageRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得站内信分页")
    @PreAuthorize("@ss.hasPermission('system:notify-message:query')")
    public CommonResult<PageResult<NotifyMessageRespVO>> getNotifyMessagePage(@Valid NotifyMessagePageReqVO pageVO) {
        PageResult<NotifyMessageDO> pageResult = notifyMessageService.getNotifyMessagePage(pageVO);
        return success(BeanUtils.toBean(pageResult, NotifyMessageRespVO.class));
    }

    @PostMapping("/resend")
    @Operation(summary = "重发站内信", description = "按原记录快照（模板编码+参数+原收件人）重新发送，生成新记录、原记录不动")
    @Parameter(name = "id", description = "原站内信编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:notify-message:query')")
    public CommonResult<Long> resendNotifyMessage(@Valid @RequestBody NotifyMessageResendReqVO reqVO) {
        return success(notifySendService.resendNotifyMessage(reqVO.getId()));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除站内信", description = "管理侧删除任意站内信记录（消息记录页使用），仅校验存在，不做归属/已读限制")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    // 权限沿用 resend 的务实口径：DB 侧未配置独立的 delete 权限字符，仅有 query 权限可用，故挂 query（后续若补建 delete 权限请同步替换）
    @PreAuthorize("@ss.hasPermission('system:notify-message:query')")
    public CommonResult<Boolean> deleteNotifyMessage(@RequestParam("id") Long id) {
        notifyMessageService.deleteNotifyMessage(id);
        return success(Boolean.TRUE);
    }

    // ========== 消息记录异步导出任务（走任务中心，禁同步导出，与岗位 /system/post/export-task 同构） ==========

    @PostMapping("/export-task")
    @Operation(summary = "提交站内信消息异步导出任务", description = "请求体为分页查询参数（keyword/conditions，不带 pageSize）")
    @PreAuthorize("@ss.hasPermission('system:notify-message:query')")
    public CommonResult<NotifyMessageExportTaskVO> createNotifyMessageExportTask(@Valid @RequestBody NotifyMessagePageReqVO reqVO) {
        return success(notifyMessageExportTaskService.submit(reqVO));
    }

    @GetMapping("/export-task/{id}")
    @Operation(summary = "查询站内信消息异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:notify-message:query')")
    public CommonResult<NotifyMessageExportTaskVO> getNotifyMessageExportTask(@PathVariable("id") String id) {
        return success(notifyMessageExportTaskService.get(id));
    }

    @GetMapping("/export-task/{id}/download")
    @Operation(summary = "下载站内信消息异步导出任务结果")
    @PreAuthorize("@ss.hasPermission('system:notify-message:query')")
    public void downloadNotifyMessageExportTask(@PathVariable("id") String id, HttpServletResponse response) throws IOException {
        byte[] bytes = notifyMessageExportTaskService.download(id);
        if (bytes == null) {
            response.setStatus(404);
            return;
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=notify-message-export.xlsx");
        response.getOutputStream().write(bytes);
    }

    // ========== 查看自己的站内信 ==========

    @GetMapping("/my-page")
    @Operation(summary = "获得我的站内信分页")
    public CommonResult<PageResult<NotifyMessageRespVO>> getMyMyNotifyMessagePage(@Valid NotifyMessageMyPageReqVO pageVO) {
        PageResult<NotifyMessageDO> pageResult = notifyMessageService.getMyMyNotifyMessagePage(pageVO,
                getLoginUserId(), UserTypeEnum.ADMIN.getValue());
        return success(BeanUtils.toBean(pageResult, NotifyMessageRespVO.class));
    }

    @PutMapping("/update-read")
    @Operation(summary = "标记站内信为已读")
    @Parameter(name = "ids", description = "编号列表", required = true, example = "1024,2048")
    public CommonResult<Boolean> updateNotifyMessageRead(@RequestParam("ids") List<Long> ids) {
        notifyMessageService.updateNotifyMessageRead(ids, getLoginUserId(), UserTypeEnum.ADMIN.getValue());
        return success(Boolean.TRUE);
    }

    @PutMapping("/update-all-read")
    @Operation(summary = "标记所有站内信为已读")
    public CommonResult<Boolean> updateAllNotifyMessageRead() {
        notifyMessageService.updateAllNotifyMessageRead(getLoginUserId(), UserTypeEnum.ADMIN.getValue());
        return success(Boolean.TRUE);
    }

    @DeleteMapping("/my-delete")
    @Operation(summary = "删除我的已读站内信", description = "服务端硬校验本人归属 + 已读状态（未读禁删）；仅挂登录权限，不加管理权限标识")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> deleteMyNotifyMessage(@RequestParam("id") Long id) {
        notifyMessageService.deleteMyNotifyMessage(id, getLoginUserId(), UserTypeEnum.ADMIN.getValue());
        return success(Boolean.TRUE);
    }

    @GetMapping("/get-unread-list")
    @Operation(summary = "获取当前用户的最新站内信列表，默认 10 条")
    @Parameter(name = "size", description = "10")
    public CommonResult<List<NotifyMessageRespVO>> getUnreadNotifyMessageList(
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        List<NotifyMessageDO> list = notifyMessageService.getUnreadNotifyMessageList(
                getLoginUserId(), UserTypeEnum.ADMIN.getValue(), size);
        return success(BeanUtils.toBean(list, NotifyMessageRespVO.class));
    }

    @GetMapping("/get-unread-count")
    @Operation(summary = "获得当前用户的未读站内信数量")
    @ApiAccessLog(enable = false) // 由于前端会不断轮询该接口，记录日志没有意义
    public CommonResult<Long> getUnreadNotifyMessageCount() {
        return success(notifyMessageService.getUnreadNotifyMessageCount(
                getLoginUserId(), UserTypeEnum.ADMIN.getValue()));
    }

}
