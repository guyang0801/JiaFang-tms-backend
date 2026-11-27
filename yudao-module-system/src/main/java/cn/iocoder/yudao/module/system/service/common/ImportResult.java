package cn.iocoder.yudao.module.system.service.common;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.sheet.FesodSheet;

import java.io.IOException;
import java.util.List;

/**
 * 导入结果（后端公共能力）
 *
 * 失败行必须生成明细文件；禁止只返回 Map 让前端猜格式。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportResult<T> {

    private List<T> successRows;
    private List<FailureRow> failureRows;

    public static <T> void downloadFailureExcel(HttpServletResponse response,
                                                List<FailureRow> failureRows) throws IOException {
        // 响应头必须在写流之前设置，否则已提交的响应再设头不生效
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=import-failure.xlsx");
        var out = response.getOutputStream();
        FesodSheet.write(out, FailureRow.class)
                .sheet("失败明细")
                .doWrite(failureRows);
        out.flush();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FailureRow {
        private Integer rowNo;
        private String reason;
    }

}
