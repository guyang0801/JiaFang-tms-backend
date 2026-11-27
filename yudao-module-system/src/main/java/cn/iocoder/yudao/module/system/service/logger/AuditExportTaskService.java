package cn.iocoder.yudao.module.system.service.logger;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask.ExportTaskCreateReqVO;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask.ExportTaskExportRowVO;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask.LoginLogExportRowVO;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask.OperateLogExportRowVO;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.loginlog.LoginLogPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.operatelog.OperateLogPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.logger.LoginLogDO;
import cn.iocoder.yudao.module.system.dal.dataobject.logger.OperateLogDO;
import cn.iocoder.yudao.module.system.enums.logger.LoginLogTypeEnum;
import cn.iocoder.yudao.module.system.enums.logger.LoginResultEnum;
import cn.iocoder.yudao.module.system.service.common.ExportSpec;
import cn.iocoder.yudao.module.system.service.common.ExportTaskVO;
import cn.iocoder.yudao.module.system.util.PhoneMaskUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 日志审计导出任务适配器（DEC-LOG-003）：菜单语义交给公共 ExportTaskService。
 *
 * 按来源模块分发到原生 OperateLogService / LoginLogService 分页拉全量，
 * 文本字段手机号脱敏走 {@link PhoneMaskUtils}（规则集中一处，REQ-083），
 * 操作人昵称批量映射（backend.user.lookup，禁逐行查用户）。
 */
@Service
@Validated
public class AuditExportTaskService {

    public static final String SOURCE_OPERATE_LOG = "operate-log";
    public static final String SOURCE_LOGIN_LOG = "login-log";
    public static final String SOURCE_EXPORT_LOG = "export-log";

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern(FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND);

    @Resource
    private OperateLogService operateLogService;
    @Resource
    private LoginLogService loginLogService;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private cn.iocoder.yudao.module.system.service.common.ExportTaskService exportTaskService;

    public ExportTaskVO submit(ExportTaskCreateReqVO reqVO) {
        String sourceModule = reqVO.getSourceModule();
        ExportSpec<ExportTaskCreateReqVO, ?> spec;
        if (SOURCE_OPERATE_LOG.equals(sourceModule)) {
            spec = buildSpec(reqVO, "操作日志", OperateLogExportRowVO.class, this::fetchOperateRows);
        } else if (SOURCE_LOGIN_LOG.equals(sourceModule)) {
            spec = buildSpec(reqVO, "登录日志", LoginLogExportRowVO.class, this::fetchLoginRows);
        } else if (SOURCE_EXPORT_LOG.equals(sourceModule)) {
            spec = buildSpec(reqVO, "导出审计", ExportTaskExportRowVO.class, this::fetchExportRows);
        } else {
            throw new IllegalArgumentException("不支持的导出来源模块：" + sourceModule);
        }
        return exportTaskService.submit(reqVO, spec);
    }

    private <TResp> ExportSpec<ExportTaskCreateReqVO, TResp> buildSpec(ExportTaskCreateReqVO reqVO, String moduleLabel,
                                                                       Class<TResp> head,
                                                                       Function<ExportTaskCreateReqVO, List<TResp>> fetcher) {
        return ExportSpec.<ExportTaskCreateReqVO, TResp>builder()
                .fileName(reqVO.getFileName())
                .sheetName(moduleLabel)
                .head(head)
                .fetcher(fetcher)
                .downloadUrlPrefix("/system/export-task")
                .ownerKey(String.valueOf(getLoginUserId()))
                .exporterName(exporterNickname())
                .sourceModule(moduleLabel)
                .filterCondition(reqVO.getFilterCondition())
                .masked(true)
                .build();
    }

    /** 导出人昵称快照（backend.creator.nickname：单次取提交人，非列表循环翻译） */
    private String exporterNickname() {
        Long userId = getLoginUserId();
        if (userId == null) {
            return null;
        }
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        return user == null ? null : user.getNickname();
    }

    // ======================= 行构建：分页拉全量 + 集中脱敏 =======================

    private List<OperateLogExportRowVO> fetchOperateRows(ExportTaskCreateReqVO reqVO) {
        OperateLogPageReqVO pageReqVO = buildOperatePageReqVO(reqVO.getParams());
        pageReqVO.setPageNo(1);
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<OperateLogDO> list = operateLogService.getOperateLogPage(pageReqVO).getList();
        Map<Long, String> nicknameMap = nicknameMapOf(list.stream()
                .map(OperateLogDO::getUserId).filter(Objects::nonNull).collect(Collectors.toSet()));
        return list.stream().map(log -> operateRow(log, nicknameMap)).collect(Collectors.toList());
    }

    private List<LoginLogExportRowVO> fetchLoginRows(ExportTaskCreateReqVO reqVO) {
        LoginLogPageReqVO pageReqVO = buildLoginPageReqVO(reqVO.getParams());
        pageReqVO.setPageNo(1);
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<LoginLogDO> list = loginLogService.getLoginLogPage(pageReqVO).getList();
        return list.stream().map(this::loginRow).collect(Collectors.toList());
    }

    private List<ExportTaskExportRowVO> fetchExportRows(ExportTaskCreateReqVO reqVO) {
        return exportTaskService.listCurrentTenantTasks().stream().map(task -> {
            ExportTaskExportRowVO row = new ExportTaskExportRowVO();
            row.setId(task.getId());
            row.setExporterName(task.getExporterName());
            row.setSourceModule(task.getSourceModule());
            row.setFilterCondition(task.getFilterCondition());
            row.setExportCount(task.getExportCount() == null ? "-" : String.valueOf(task.getExportCount()));
            row.setTaskStatus(task.getStatus());
            row.setMasked(Boolean.TRUE.equals(task.getMasked()) ? "已脱敏" : "未脱敏");
            row.setCreateTime(formatTime(task.getCreateTime()));
            return row;
        }).collect(Collectors.toList());
    }

    private OperateLogExportRowVO operateRow(OperateLogDO log, Map<Long, String> nicknameMap) {
        OperateLogExportRowVO row = new OperateLogExportRowVO();
        row.setId(String.valueOf(log.getId()));
        row.setUserName(nicknameMap.get(log.getUserId()));
        row.setType(log.getType());
        row.setSubType(log.getSubType());
        row.setAction(log.getAction());
        row.setBizId(log.getBizId() == null ? null : String.valueOf(log.getBizId()));
        row.setCreateTime(formatTime(log.getCreateTime()));
        row.setUserIp(log.getUserIp());
        // 手机号脱敏集中一处（REQ-083）：操作内容为自由文本，可能含手机号
        row.setAction(PhoneMaskUtils.maskPhone(row.getAction()));
        return row;
    }

    private LoginLogExportRowVO loginRow(LoginLogDO log) {
        LoginLogExportRowVO row = new LoginLogExportRowVO();
        row.setId(String.valueOf(log.getId()));
        row.setLogType(logTypeText(log.getLogType()));
        row.setUsername(log.getUsername());
        row.setResult(Integer.valueOf(0).equals(log.getResult()) ? "成功" : "失败");
        row.setUserIp(log.getUserIp());
        row.setCreateTime(formatTime(log.getCreateTime()));
        // 手机号脱敏集中一处（REQ-083）：账号可能为手机号
        row.setUsername(PhoneMaskUtils.maskPhone(row.getUsername()));
        return row;
    }

    // ======================= 参数快照 → 原生 PageReqVO（平铺字段） =======================

    private OperateLogPageReqVO buildOperatePageReqVO(Map<String, Object> params) {
        OperateLogPageReqVO reqVO = new OperateLogPageReqVO();
        if (params == null) {
            return reqVO;
        }
        reqVO.setKeyword(text(params.get("keyword")));
        reqVO.setUserId(Convert.toLong(params.get("userId"), null));
        reqVO.setBizId(Convert.toLong(params.get("bizId"), null));
        reqVO.setType(text(params.get("type")));
        reqVO.setSubType(text(params.get("subType")));
        reqVO.setAction(text(params.get("action")));
        reqVO.setCreateTime(timeRange(params.get("createTime")));
        return reqVO;
    }

    private LoginLogPageReqVO buildLoginPageReqVO(Map<String, Object> params) {
        LoginLogPageReqVO reqVO = new LoginLogPageReqVO();
        if (params == null) {
            return reqVO;
        }
        reqVO.setKeyword(text(params.get("keyword")));
        reqVO.setUsername(text(params.get("username")));
        reqVO.setUserIp(text(params.get("userIp")));
        reqVO.setStatus(Convert.toBool(params.get("status"), null));
        reqVO.setCreateTime(timeRange(params.get("createTime")));
        return reqVO;
    }

    // ======================= 私有工具 =======================

    private Map<Long, String> nicknameMapOf(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new HashMap<>();
        }
        return adminUserApi.getUserList(userIds).stream()
                .collect(Collectors.toMap(AdminUserRespDTO::getId, AdminUserRespDTO::getNickname, (a, b) -> a));
    }

    private static String text(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value);
        return StrUtil.isBlank(text) ? null : text;
    }

    @SuppressWarnings("unchecked")
    private static LocalDateTime[] timeRange(Object value) {
        if (!(value instanceof List<?> range) || range.isEmpty()) {
            return null;
        }
        List<LocalDateTime> times = new ArrayList<>();
        for (Object item : range) {
            LocalDateTime time = parseTime(item);
            if (time != null) {
                times.add(time);
            }
        }
        return times.isEmpty() ? null : times.toArray(new LocalDateTime[0]);
    }

    private static LocalDateTime parseTime(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value);
        try {
            return LocalDateTime.parse(text, TIME_FORMATTER);
        } catch (Exception ex) {
            try {
                return LocalDateTime.parse(text); // ISO 兜底
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    private static String formatTime(LocalDateTime time) {
        return time == null ? null : TIME_FORMATTER.format(time);
    }

    private static String logTypeText(Integer logType) {
        if (logType == null) {
            return "-";
        }
        if (LoginLogTypeEnum.LOGOUT_SELF.getType().equals(logType)) {
            return "自己登出";
        }
        if (LoginLogTypeEnum.LOGOUT_DELETE.getType().equals(logType)) {
            return "强制退出";
        }
        if (LoginLogTypeEnum.LOGIN_USERNAME.getType().equals(logType)) {
            return "账号登录";
        }
        if (LoginLogTypeEnum.LOGIN_SOCIAL.getType().equals(logType)) {
            return "社交登录";
        }
        if (LoginLogTypeEnum.LOGIN_MOBILE.getType().equals(logType)) {
            return "手机登录";
        }
        if (LoginLogTypeEnum.LOGIN_SMS.getType().equals(logType)) {
            return "短信登录";
        }
        if (LoginLogTypeEnum.LOGIN_QRCODE.getType().equals(logType)) {
            return "扫码登录";
        }
        return String.valueOf(logType);
    }

}
