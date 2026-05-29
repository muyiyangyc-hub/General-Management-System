package com.example.gym.common;

/**
 * 统一返回结果封装类
 * 格式: { "code": "200", "msg": "成功", "data": { ... } }
 * @param <T>
 */
public class Result<T> {
    private String code; // 状态码: "200"成功, "401"失败
    private String msg;  // 提示信息
    private T data;      // 返回的数据 (比如用户信息)

    // 空构造方法
    public Result() {}

    // 全参构造方法
    public Result(String code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // 成功时的静态方法
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode("200");
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    // 失败时的静态方法
    public static <T> Result<T> error(String code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    // --- 手动添加 Getter 和 Setter (替代 Lombok) ---

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}