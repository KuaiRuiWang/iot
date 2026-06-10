package com.carry.springbootinit.common;

import org.springframework.beans.BeanUtils;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

public class BeanCopyUtils {

    public static void copyProperties(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        BeanUtils.copyProperties(source, target);
    }


    @SuppressWarnings("unchecked") // 安全：Array.newInstance 返回的是正确类型的数组，只是无法直接表达为 R[]
    public static <T, R> R[] copyArray(T[] sourceArray, Class<R> targetClass) {
        if (sourceArray == null) {
            return null;
        }
        // 创建目标类型数组（此处会有 "未检查的转换"，但实际类型是安全的）
        R[] targetArray = (R[]) Array.newInstance(targetClass, sourceArray.length);
        for (int i = 0; i < sourceArray.length; i++) {
            T source = sourceArray[i];
            try {
                R target = targetClass.getDeclaredConstructor().newInstance();
                copyProperties(source, target);
                targetArray[i] = target;
            } catch (Exception e) {
                throw new RuntimeException("Failed to copy array element. Source: " + source +
                        ", TargetClass: " + targetClass.getName(), e);
            }
        }
        return targetArray;
    }


    public static <T, R> List<R> copyList(List<T> sourceList, Class<R> targetClass) {
        if (sourceList == null) {
            return null;
        }
        List<R> targetList = new ArrayList<>();
        for (T source : sourceList) {
            try {
                R target = targetClass.getDeclaredConstructor().newInstance();
                copyProperties(source, target);
                targetList.add(target);
            } catch (Exception e) {
                throw new RuntimeException("Failed to copy list element. Source: " + source +
                        ", TargetClass: " + targetClass.getName(), e);
            }
        }
        return targetList;
    }
}
