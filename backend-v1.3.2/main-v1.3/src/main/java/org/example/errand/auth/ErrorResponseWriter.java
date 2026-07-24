package org.example.errand.auth;

import com.alibaba.fastjson2.JSON;
import org.example.errand.common.ApiResult;
import org.example.errand.common.RequestContext;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ErrorResponseWriter {

    private ErrorResponseWriter() {
    }

    public static void write(HttpServletResponse response, int code, String message) {
        response.setStatus(resolveHttpStatus(code));
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        ApiResult<Object> result = new ApiResult<>(code, message, null, RequestContext.getRequestId());
        try {
            response.getWriter().write(JSON.toJSONString(result));
        } catch (IOException ignored) {
        }
    }

    private static int resolveHttpStatus(int code) {
        if (code >= 40000 && code < 50000) {
            if (code == 40101) {
                return 401;
            }
            if (code == 40301) {
                return 403;
            }
            if (code == 40401) {
                return 404;
            }
            if (code >= 40910 && code <= 40999) {
                return 409;
            }
            if (code >= 42900 && code < 43000) {
                return 429;
            }
            return 400;
        }
        return 500;
    }
}
