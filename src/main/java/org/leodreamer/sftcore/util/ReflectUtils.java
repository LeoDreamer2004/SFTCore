package org.leodreamer.sftcore.util;

import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Type;

import java.lang.annotation.Annotation;
import java.util.*;

public class ReflectUtils {

    public static <T> @Nullable T getFieldValue(Object obj, String fieldName, Class<T> fieldType) {
        try {
            var field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return fieldType.cast(field.get(obj));
        } catch (Exception e) {
            throw new RuntimeException("Failed to get field value: " + fieldName, e);
        }
    }

    public static void setFieldValue(Object obj, String fieldName, @Nullable Object value) {
        try {
            var field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field value: " + fieldName, e);
        }
    }

    public static Class<?> getInnerClassByName(Class<?> outerClass, String innerClassName) {
        for (Class<?> innerClass : outerClass.getDeclaredClasses()) {
            if (innerClass.getSimpleName().equals(innerClassName)) {
                return innerClass;
            }
        }
        throw new RuntimeException("Inner class " + innerClassName + " not found in " + outerClass.getName());
    }

    public static List<Class<?>> getClassesWithAnnotation(Class<? extends Annotation> annotation) {
        var classes = new ArrayList<Class<?>>();
        var annoType = Type.getType(annotation);
        for (var data : ModList.get().getAllScanData()) {
            for (var annoData : data.getAnnotations()) {
                var a = annoData.annotationType();
                if (Objects.equals(a, annoType)) {
                    try {
                        classes.add(Class.forName(annoData.memberName()));
                    } catch (ClassNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
        return classes;
    }

    public static <A extends Annotation,
        F> List<Map.Entry<A, F>> getStaticFieldsWithAnnotation(
            Class<?> clazz, Class<A> annotationType, Class<F> fieldType
        ) {
        var result = new ArrayList<Map.Entry<A, F>>();
        for (var field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(annotationType)) {
                var anno = field.getAnnotation(annotationType);
                field.setAccessible(true);
                try {
                    F key = fieldType.cast(field.get(null));
                    if (key == null) {
                        throw new RuntimeException(
                            "Field " + field.getName() + " in class " + clazz.getName() +
                                " is null. Probably not initialized yet as it is not static."
                        );
                    }
                    result.add(Map.entry(anno, key));
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return result;
    }
}
