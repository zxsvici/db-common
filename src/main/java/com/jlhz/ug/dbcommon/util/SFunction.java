package com.jlhz.ug.dbcommon.util;

import java.io.Serializable;
import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Method;
import java.util.function.Function;

/**
 * 支持序列化的函数式接口，用于获取字段名
 *
 * @param <T> 实体类型
 * @param <R> 返回类型
 */
@FunctionalInterface
public interface SFunction<T, R> extends Function<T, R>, Serializable {

    /**
     * 从 Lambda 表达式中提取字段名
     *
     * @param func Lambda 表达式
     * @return 字段名（驼峰式）
     */
    static <T, R> String getFieldName(SFunction<T, R> func) {
        try {
            Method writeReplace = func.getClass().getDeclaredMethod("writeReplace");
            writeReplace.setAccessible(true);
            SerializedLambda serializedLambda = (SerializedLambda) writeReplace.invoke(func);
            String getter = serializedLambda.getImplMethodName();
            return methodToField(getter);
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract field name from lambda", e);
        }
    }

    /**
     * 从方法名提取字段名
     * getName -> name
     * isActive -> active
     */
    private static String methodToField(String methodName) {
        if (methodName == null || methodName.isEmpty()) {
            return "";
        }

        String name;
        if (methodName.startsWith("get") && methodName.length() > 3) {
            name = methodName.substring(3);
        } else if (methodName.startsWith("is") && methodName.length() > 2) {
            name = methodName.substring(2);
        } else if (methodName.startsWith("set") && methodName.length() > 3) {
            name = methodName.substring(3);
        } else {
            name = methodName;
        }

        // 首字母小写
        if (name.length() > 0) {
            return Character.toLowerCase(name.charAt(0)) + name.substring(1);
        }
        return name;
    }
}
