package cn.iocoder.yudao.module.system.service.dict;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.DictExportRowVO;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.DictExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictDataDO;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictTypeDO;
import cn.iocoder.yudao.module.system.service.common.ExportSpec;
import cn.iocoder.yudao.module.system.service.common.ExportTaskService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 字典异步导出任务适配器：菜单语义交给公共 ExportTaskService（与岗位/用户/租户导出任务同构，DEC-DICT-006）。
 *
 * 导出内容：当前筛选的类型 + 各类型键值合并清单；任务归属走 ExportSpec.ownerKey（登录用户），
 * 下载/查询经 readableTask 归属校验（越权拒绝，开发设计 §7 越权用例）。
 */
@Service
public class DictExportTaskService {

    @Resource
    private DictTypeService dictTypeService;

    @Resource
    private DictDataService dictDataService;

    @Resource
    private ExportTaskService exportTaskService;

    public DictExportTaskVO submit(DictTypePageReqVO reqVO) {
        return BeanUtils.toBean(exportTaskService.submit(reqVO, buildSpec()), DictExportTaskVO.class);
    }

    public DictExportTaskVO get(String id) {
        return BeanUtils.toBean(exportTaskService.get(id, buildSpec()), DictExportTaskVO.class);
    }

    public byte[] download(String id) {
        return exportTaskService.download(id, buildSpec());
    }

    private ExportSpec<DictTypePageReqVO, DictExportRowVO> buildSpec() {
        return ExportSpec.<DictTypePageReqVO, DictExportRowVO>builder()
                .fileName("字典清单.xlsx")
                .sheetName("字典")
                .head(DictExportRowVO.class)
                .fetcher(this::buildRows)
                .downloadUrlPrefix("/system/dict/export-task")
                .ownerKey(String.valueOf(getLoginUserId()))
                .build();
    }

    /** 类型 + 键值合并清单：沿用左栏筛选条件（keyword/conditions），类型行下挂其键值行 */
    private List<DictExportRowVO> buildRows(DictTypePageReqVO reqVO) {
        DictTypePageReqVO exportReq = BeanUtils.toBean(reqVO, DictTypePageReqVO.class);
        exportReq.setPageNo(1);
        exportReq.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DictTypeDO> types = dictTypeService.getDictTypePage(exportReq).getList();
        List<DictExportRowVO> rows = new ArrayList<>();
        for (DictTypeDO type : types) {
            rows.add(typeRow(type));
            for (DictDataDO data : dictDataService.getDictDataListByDictType(type.getType())) {
                rows.add(dataRow(data));
            }
        }
        return rows;
    }

    private static DictExportRowVO typeRow(DictTypeDO type) {
        DictExportRowVO row = new DictExportRowVO();
        row.setId(String.valueOf(type.getId()));
        row.setName(type.getName());
        row.setType(type.getType());
        row.setStatus(statusText(type.getStatus()));
        row.setRemark(type.getRemark());
        return row;
    }

    private static DictExportRowVO dataRow(DictDataDO data) {
        DictExportRowVO row = new DictExportRowVO();
        row.setId(String.valueOf(data.getId()));
        row.setType(data.getDictType());
        row.setStatus(statusText(data.getStatus()));
        row.setRemark(data.getRemark());
        row.setLabel(data.getLabel());
        row.setValue(data.getValue());
        row.setSort(String.valueOf(data.getSort()));
        row.setColorType(data.getColorType());
        return row;
    }

    private static String statusText(Integer status) {
        return CommonStatusEnum.ENABLE.getStatus().equals(status) ? "启用" : "停用";
    }

}
