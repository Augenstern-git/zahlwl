package cn.kmbeast.pojo.api;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 通用响应
 *
 * @param <T> 泛型
 */
@Setter
@Getter
@ToString
public class ApiResult<T> extends Result<T> {

    /**
     * 响应数据
     */
    private T data;

    /**
     * 数据总页，分页使用
     */
    private Integer total;

    public ApiResult(Integer code) {
        super(code, "操作成功");
    }

    public ApiResult(Integer code, String msg) {
        super(code, msg);
    }

    public ApiResult(Integer code, String msg, T data) {
        super(code, msg);
        this.data = data;
    }

    public static <T> Result<T> success() {
        ApiResult<T> result = new ApiResult<>(ResultCode.REQUEST_SUCCESS.getCode());
        result.setData(null);
        result.setSuccess(true);
        return result;
    }

    public static <T> Result<T> success(T data) {
        ApiResult<T> result = new ApiResult<>(ResultCode.REQUEST_SUCCESS.getCode());
        result.setData(data);
        result.setSuccess(true);
        return result;
    }

    /**
     * 分页响应，返回数据列表，总记录数
     *
     * @param data  数据列表，泛型
     * @param total 总页
     * @param <T>   泛型
     */
    public static <T> Result<T> success(T data, Integer total) {
        ApiResult<T> result = new ApiResult<>(ResultCode.REQUEST_SUCCESS.getCode());
        result.setData(data);
        result.setTotal(total);
        result.setSuccess(true);
        return result;
    }

    public static <T> Result<T> success(String msg) {
        Result<T> result = new Result<>(ResultCode.REQUEST_SUCCESS.getCode(), msg);
        result.setSuccess(true);
        return result;
    }

    public static <T> Result<T> success(String msg, T data) {
        ApiResult<T> result = new ApiResult<T>(ResultCode.REQUEST_SUCCESS.getCode(), msg, data);
        result.setSuccess(true);
        return result;
    }

    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<T>(ResultCode.REQUEST_ERROR.getCode(), msg);
        result.setSuccess(false);
        return result;
    }


    public ApiResult(T data, Integer total) {
        this.data = data;
        this.total = total;
    }

    public ApiResult(Integer code, String msg, T data, Integer total) {
        super(code, msg);
        this.data = data;
        this.total = total;
    }
}
