package cn.iocoder.yudao.module.system.service.common;

import lombok.Builder;
import lombok.Data;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 异步导出任务规格（后端公共能力）
 *
 * 传 fileName/sheetName/head/fetcher/downloadUrlPrefix/accessGuard；
 * 禁止把具体菜单 VO、文件名、下载地址写死在公共服务里。
 */
@Data
@Builder
public class ExportSpec<TReq, TResp> {

    private String fileName;
    private String sheetName;
    private Class<TResp> head;
    private Function<TReq, java.util.List<TResp>> fetcher;
    private String downloadUrlPrefix;
    /** 提交人标识（登录用户）；提交时写入任务，查询/下载时做归属校验 */
    private String ownerKey;
    private Predicate<TReq> submitGuard;
    private Predicate<String> readGuard;

    // ======================= 审计声明（DEC-LOG-003 泛化，全可选，缺省 null 不影响存量调用方） =======================

    /** 来源模块标识（如 操作日志/登录日志/字典管理），提交时随任务快照落 store */
    private String sourceModule;
    /** 筛选条件快照（人话文案），提交时随任务快照落 store */
    private String filterCondition;
    /** 是否已脱敏，提交时随任务快照落 store */
    private Boolean masked;
    /** 导出人昵称快照，提交时落 store；缺省时公共服务按登录用户补取 */
    private String exporterName;

}
