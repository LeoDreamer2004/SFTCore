package org.leodreamer.sftcore.util;

import net.neoforged.fml.ModList;
import org.objectweb.asm.Type;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;

public final class ReflectUtils {

    private ReflectUtils() {}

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

    public static <A extends Annotation> List<Map.Entry<A, Method>> getStaticMethodsWithAnnotation(
        Class<?> clazz, Class<A> annotationType
    ) {
        var result = new ArrayList<Map.Entry<A, Method>>();
        for (var method : clazz.getDeclaredMethods()) {
            var annotation = method.getAnnotation(annotationType);
            if (annotation == null) {
                continue;
            }
            if (!Modifier.isStatic(method.getModifiers())) {
                throw new IllegalStateException(
                    "@" + annotationType.getSimpleName() + " requires a static method: " + method
                );
            }
            result.add(Map.entry(annotation, method));
        }
        return result;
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
                    var key = fieldType.cast(field.get(null));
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
