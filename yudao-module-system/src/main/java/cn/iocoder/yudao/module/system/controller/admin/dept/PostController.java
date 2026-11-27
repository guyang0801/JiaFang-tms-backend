package cn.iocoder.yudao.module.system.controller.admin.dept;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.post.PostPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.post.PostExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.post.PostRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.post.PostSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.post.PostSimpleRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.PostDO;
import cn.iocoder.yudao.module.system.service.common.UserDisplayUtils;
import cn.iocoder.yudao.module.system.service.dept.PostExportTaskService;
import cn.iocoder.yudao.module.system.service.dept.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 岗位")
@RestController
@RequestMapping("/system/post")
@Validated
public class PostController {

    @Resource
    private PostService postService;

    @Resource
    private AdminUserApi adminUserApi;

    @Resource
    private PostExportTaskService postExportTaskService;

    @PostMapping("/create")
    @Operation(summary = "创建岗位")
    @PreAuthorize("@ss.hasPermission('system:post:create')")
    public CommonResult<Long> createPost(@Valid @RequestBody PostSaveReqVO createReqVO) {
        Long postId = postService.createPost(createReqVO);
        return success(postId);
    }

    @PutMapping("/update")
    @Operation(summary = "修改岗位")
    @PreAuthorize("@ss.hasPermission('system:post:update')")
    public CommonResult<Boolean> updatePost(@Valid @RequestBody PostSaveReqVO updateReqVO) {
        postService.updatePost(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除岗位")
    @PreAuthorize("@ss.hasPermission('system:post:delete')")
    public CommonResult<Boolean> deletePost(@RequestParam("id") Long id) {
        postService.deletePost(id);
        return success(true);
    }

    @DeleteMapping("delete-list")
    @Operation(summary = "批量删除岗位")
    @PreAuthorize("@ss.hasPermission('system:post:delete')")
    public CommonResult<Boolean> deletePostList(@RequestParam("ids") List<Long> ids) {
        postService.deletePostList(ids);
        return success(true);
    }

    @GetMapping(value = "/get")
    @Operation(summary = "获得岗位信息")
    @Parameter(name = "id", description = "岗位编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:post:query')")
    public CommonResult<PostRespVO> getPost(@RequestParam("id") Long id) {
        PostDO post = postService.getPost(id);
        PostRespVO respVO = BeanUtils.toBean(post, PostRespVO.class);
        // 操作人：creator 数字按用户 ID 取昵称，system/seed 归「系统」，其余原样（公共能力 UserDisplayUtils，不抽私有样板）
        Set<Long> userIds = new HashSet<>();
        Long userId = UserDisplayUtils.parseUserId(respVO.getCreator());
        if (userId != null) {
            userIds.add(userId);
        }
        UserDisplayUtils.fillCreatorNames(Collections.singletonList(respVO),
                PostRespVO::getCreator, PostRespVO::setCreatorName, adminUserApi.getUserMap(userIds));
        return success(respVO);
    }

    @GetMapping(value = {"/list-all-simple", "simple-list"})
    @Operation(summary = "获取岗位全列表", description = "只包含被开启的岗位，主要用于前端的下拉选项")
    public CommonResult<List<PostSimpleRespVO>> getSimplePostList() {
        // 获得岗位列表，只要开启状态的
        List<PostDO> list = postService.getPostList(null, Collections.singleton(CommonStatusEnum.ENABLE.getStatus()));
        // 排序后，返回给前端
        list.sort(Comparator.comparing(PostDO::getSort));
        return success(BeanUtils.toBean(list, PostSimpleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得岗位分页列表")
    @PreAuthorize("@ss.hasPermission('system:post:query')")
    public CommonResult<PageResult<PostRespVO>> getPostPage(@Validated PostPageReqVO pageReqVO) {
        PageResult<PostDO> pageResult = postService.getPostPage(pageReqVO);
        PageResult<PostRespVO> result = BeanUtils.toBean(pageResult, PostRespVO.class);
        // 操作人：creator 数字按用户 ID 取昵称，system/seed 归「系统」，其余原样（公共能力 UserDisplayUtils，不抽私有样板）
        Set<Long> userIds = new HashSet<>();
        for (PostRespVO vo : result.getList()) {
            Long userId = UserDisplayUtils.parseUserId(vo.getCreator());
            if (userId != null) {
                userIds.add(userId);
            }
        }
        UserDisplayUtils.fillCreatorNames(result.getList(),
                PostRespVO::getCreator, PostRespVO::setCreatorName, adminUserApi.getUserMap(userIds));
        return success(result);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "岗位管理")
    @PreAuthorize("@ss.hasPermission('system:post:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void export(HttpServletResponse response, @Validated PostPageReqVO reqVO) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<PostDO> list = postService.getPostPage(reqVO).getList();
        List<PostRespVO> respList = BeanUtils.toBean(list, PostRespVO.class);
        // 操作人：同步导出保留口径与任务导出一致（公共能力 UserDisplayUtils，不抽私有样板）
        Set<Long> userIds = new HashSet<>();
        for (PostRespVO vo : respList) {
            Long userId = UserDisplayUtils.parseUserId(vo.getCreator());
            if (userId != null) {
                userIds.add(userId);
            }
        }
        UserDisplayUtils.fillCreatorNames(respList,
                PostRespVO::getCreator, PostRespVO::setCreatorName, adminUserApi.getUserMap(userIds));
        // 输出
        ExcelUtils.write(response, "岗位数据.xls", "岗位列表", PostRespVO.class, respList);
    }

    @PostMapping("/export-task")
    @Operation(summary = "提交岗位异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:post:export')")
    public CommonResult<PostExportTaskVO> createExportTask(@Valid @RequestBody PostPageReqVO reqVO) {
        return success(postExportTaskService.submit(reqVO));
    }

    @GetMapping("/export-task/{id}")
    @Operation(summary = "查询岗位异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:post:export')")
    public CommonResult<PostExportTaskVO> getExportTask(@PathVariable("id") String id) {
        return success(postExportTaskService.get(id));
    }

    @GetMapping("/export-task/{id}/download")
    @Operation(summary = "下载岗位异步导出任务结果")
    @PreAuthorize("@ss.hasPermission('system:post:export')")
    public void downloadExportTask(@PathVariable("id") String id, HttpServletResponse response) throws IOException {
        byte[] bytes = postExportTaskService.download(id);
        if (bytes == null) {
            response.setStatus(404);
            return;
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=post-export.xlsx");
        response.getOutputStream().write(bytes);
    }

}
