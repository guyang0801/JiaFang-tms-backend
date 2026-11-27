package cn.iocoder.yudao.module.system.service.dict;

import java.util.Set;

/**
 * 字典模块项目侧常量（DEC-DICT-004/007 预置分级口径）。
 *
 * 预置字典收敛在此，禁止裸字符串散落在 Service/Controller；
 * 分级口径：
 * - {@link #COMMON_STATUS}：禁改 type/value、禁停用（全系统状态选项依赖源）、禁删、禁新增键值；
 * - {@link #TMS_ORDER_STATUS}：禁改 type/value、禁新增键值（V8.0 十二态一个不多一个不少）、禁删；停用放开（二次确认 + 影响面提示由前端承载）。
 */
public final class DictConstants {

    /** 统一状态字典 V8.0：运单十二态（《佳禾TMS统一状态字典》定稿，禁增删改键值） */
    public static final String TMS_ORDER_STATUS = "tms_order_status";

    /** 通用启停（CommonStatusEnum 底座，全系统状态选项依赖源） */
    public static final String COMMON_STATUS = "common_status";

    /** 系统预置字典类型白名单 */
    public static final Set<String> PRESET_DICT_TYPES = Set.of(TMS_ORDER_STATUS, COMMON_STATUS);

    private DictConstants() {
    }

    /** 是否系统预置字典类型 */
    public static boolean isPresetType(String type) {
        return type != null && PRESET_DICT_TYPES.contains(type);
    }

}
