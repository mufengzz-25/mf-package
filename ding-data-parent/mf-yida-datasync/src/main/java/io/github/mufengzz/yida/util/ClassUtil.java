package io.github.mufengzz.yida.util;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;

public class ClassUtil {

    /**
     * 检查类型是否自有一个属性
     * @param clazz 要获取字段的类
     * @return 类中所有字段的列表
     */
    public static boolean isSingleField(Class clazz){
        Field[] declaredFields = clazz.getDeclaredFields();
        return declaredFields.length==1;
    }

    /**
     * 检查字段是否是基础数据类型或者List且泛型为基础数据类型
     * @param field 要检查的字段
     * @return 如果字段有DingFieldName注解则返回true，否则返回false
     */
    public static boolean isBasicTypeOrList(Field field){
        Type fieldType = field.getGenericType();
        Class<?> fieldClass = field.getType();

        // 检查是否是基础数据类型
        if (isBasicType(fieldClass)) {
            return true;
        }
        // 检查是否是List类型
        else if (List.class.isAssignableFrom(fieldClass)) {
            // 获取泛型参数
            if (fieldType instanceof ParameterizedType) {
                ParameterizedType parameterizedType = (ParameterizedType) fieldType;
                Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
                if (actualTypeArguments.length > 0) {
                    Type actualType = actualTypeArguments[0];
                    if (actualType instanceof Class) {
                        Class<?> genericClass = (Class<?>) actualType;
                        // 检查泛型是否是基础类型
                        if (isBasicType(genericClass)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * 判断是否是Java基础数据类型
     *
     * @param clazz 类型
     * @return 是否是基础类型
     */
    private static boolean isBasicType(Class<?> clazz) {
        return clazz == String.class
                || clazz == Integer.class
                || clazz == int.class
                || clazz == Long.class
                || clazz == long.class
                || clazz == Double.class
                || clazz == double.class
                || clazz == Float.class
                || clazz == float.class
                || clazz == Boolean.class
                || clazz == boolean.class
                || clazz == Byte.class
                || clazz == byte.class
                || clazz == Short.class
                || clazz == short.class
                || clazz == Character.class
                || clazz == char.class
                || clazz == Date.class
                || clazz == java.sql.Date.class
                || clazz == java.sql.Timestamp.class;
    }
}
