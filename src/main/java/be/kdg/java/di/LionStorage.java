package be.kdg.java.di;

import io.github.classgraph.ClassInfo;
import io.github.classgraph.MethodInfo;

public record LionStorage(MethodInfo methodInfo, ClassInfo classInfo) {
}
