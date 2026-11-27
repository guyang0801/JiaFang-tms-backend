package cn.iocoder.yudao.module.system.controller.admin.companyinfo;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoCreateReqVO;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoRespVO;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoUpdateReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.companyinfo.CompanyInfoDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.service.companyinfo.CompanyInfoService;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

/**
 * 企业信息管理（甲方主体档案，MOD-009 菜单 09，FEAT-M-SYS-009）
 *
 * 全局单表不分租户（DEC-CI-002，yudao.tenant.ignore-tables 已登记 system_company_info）；
 * 企业编码建后不可改（DEC-CI-003，UpdateReqVO 无 code）；无导入导出/状态机（PRD §8）。
 */
@Tag(name = "管理后台 - 企业信息管理")
@RestController
@RequestMapping("/system/company-info")
@Validated
public class CompanyInfoController {

    @Resource
    private CompanyInfoService companyInfoService;

    @Resource
    private AdminUserService adminUserService;

    @PostMapping("/create")
    @Operation(summary = "创建企业档案")
    @PreAuthorize("@ss.hasPermission('system:company-info:create')")
    public CommonResult<Long> createCompanyInfo(@Valid @RequestBody CompanyInfoCreateReqVO createReqVO) {
        return success(companyInfoService.createCompanyInfo(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新企业档案（编码不可改）")
    @PreAuthorize("@ss.hasPermission('system:company-info:update')")
    public CommonResult<Boolean> updateCompanyInfo(@Valid @RequestBody CompanyInfoUpdateReqVO updateReqVO) {
        companyInfoService.updateCompanyInfo(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除企业档案")
    @Parameter(name = "id", description = "档案编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('system:company-info:delete')")
    public CommonResult<Boolean> deleteCompanyInfo(@RequestParam("id") Long id) {
        companyInfoService.deleteCompanyInfo(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除企业档案")
    @Parameter(name = "ids", description = "档案编号列表", required = true, example = "1,2,3")
    @PreAuthorize("@ss.hasPermission('system:company-info:delete')")
    public CommonResult<Boolean> deleteCompanyInfoList(@RequestParam("ids") List<Long> ids) {
        companyInfoService.deleteCompanyInfoList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "查询企业档案详情")
    @Parameter(name = "id", description = "档案编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('system:company-info:query')")
    public CommonResult<CompanyInfoRespVO> getCompanyInfo(@RequestParam("id") Long id) {
        CompanyInfoDO companyInfo = companyInfoService.getCompanyInfo(id);
        CompanyInfoRespVO respVO = BeanUtils.toBean(companyInfo, CompanyInfoRespVO.class);
        fillUpdaterName(respVO, companyInfo);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "查询企业档案分页")
    @PreAuthorize("@ss.hasPermission('system:company-info:query')")
    public CommonResult<PageResult<CompanyInfoRespVO>> getCompanyInfoPage(@Valid CompanyInfoPageReqVO pageReqVO) {
        PageResult<CompanyInfoDO> pageResult = companyInfoService.getCompanyInfoPage(pageReqVO);
        PageResult<CompanyInfoRespVO> respPage = BeanUtils.toBean(pageResult, CompanyInfoRespVO.class);
        List<CompanyInfoRespVO> voList = respPage.getList();
        if (voList != null && !voList.isEmpty()) {
            // 更新人昵称批量映射（backend.user.lookup 复用 AdminUserService.getUserMap）
            List<CompanyInfoDO> doList = pageResult.getList();
            Map<Long, AdminUserDO> userMap = adminUserService.getUserMap(
                    convertSet(doList, CompanyInfoController::updaterIdOf));
            for (int i = 0; i < voList.size(); i++) {
                fillUpdaterName(voList.get(i), doList.get(i), userMap);
            }
        }
        return success(respPage);
    }

    private void fillUpdaterName(CompanyInfoRespVO respVO, CompanyInfoDO companyInfo) {
        Long updaterId = updaterIdOf(companyInfo);
        if (updaterId == null) {
            return;
        }
        AdminUserDO user = adminUserService.getUserMap(java.util.Collections.singleton(updaterId)).get(updaterId);
        respVO.setUpdaterName(user != null ? user.getNickname() : null);
    }

    private void fillUpdaterName(CompanyInfoRespVO respVO, CompanyInfoDO companyInfo, Map<Long, AdminUserDO> userMap) {
        Long updaterId = updaterIdOf(companyInfo);
        if (updaterId == null) {
            return;
        }
        AdminUserDO user = userMap.get(updaterId);
        respVO.setUpdaterName(user != null ? user.getNickname() : null);
    }

    private static Long updaterIdOf(CompanyInfoDO companyInfo) {
        String updater = companyInfo == null ? null : companyInfo.getUpdater();
        if (updater == null || updater.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(updater);
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
