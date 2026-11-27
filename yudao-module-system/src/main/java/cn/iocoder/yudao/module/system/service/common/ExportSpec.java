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

}
