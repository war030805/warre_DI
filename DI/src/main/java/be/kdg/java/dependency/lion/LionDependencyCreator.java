package be.kdg.java.dependency.lion;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.DependencyCreator;
import be.kdg.java.dependency.DependencyStorage;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ScanResult;

import java.util.HashSet;

public class LionDependencyCreator {
    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(LionDependencyCreator.class);
    private final ComponentStorage components;
    private final ComponentStorage configurations;
    private final DependencyStorage dependencyRelations;
    private final ScanResult results;

    private final DependencyCreator dependencyCreator;

    public LionDependencyCreator(ComponentStorage components, ComponentStorage configurations, DependencyStorage dependencyRelations, ScanResult results, DependencyCreator dependencyCreator) {
        this.components = components;
        this.configurations = configurations;
        this.dependencyRelations = dependencyRelations;
        this.results = results;
        this.dependencyCreator = dependencyCreator;
    }

    public ComponentMaker makeLionComponent(String className, HashSet<String> namesSeen) {
        for (var c : configurations.getAllValues()) {

            var methods = c.methodInfos().stream()
                    .filter(f -> f.hasAnnotation(Lion.class))
                    .toList();

            for (var method : methods) {
                var mClassName = method.returnTypeStr();
                if (!mClassName.equals(className)) {
                    continue;
                }

                var dependencies = method.parameterInfos().stream()
                        .map(p -> dependencyCreator.makeOrGetComponentFromParameter(p.returnType(), new HashSet<>(namesSeen),p))
                        .toList();

                var configuration = dependencyCreator.makeOrGetComponent(c.name(), new HashSet<>(namesSeen));

                var classInfo = AutoWarredClassInfo.create(results.getClassInfo(className));
                var lionComponentDependencyRelations= new LionDependencyRelations(method, dependencies, configuration, classInfo);

                dependencyRelations.put(className, lionComponentDependencyRelations);
                return lionComponentDependencyRelations;
            }
        }
        return null;
    }

    public void makeAllLionComponents() {
        for (var c : configurations.getAllValues()) {
            var methods = c.methodInfos().stream()
                    .filter(f -> f.hasAnnotation(Lion.class))
                    .toList();

            for (var method : methods) {
                var className = method.returnTypeStr();

                if (dependencyRelations.containsByMethodAndConfiguration(method, c)) {
                    continue;
                }
                var dependencies = method.parameterInfos().stream()
                        .map(p -> dependencyCreator.makeOrGetComponentFromParameter(p.returnType(), new HashSet<>(),p))
                        .toList();

                var configuration = dependencyCreator.makeOrGetComponent(c.name(), new HashSet<>());
                var gitHubClassInfo= results.getClassInfo(className);

                AutoWarredClassInfo classInfo;
                if (gitHubClassInfo == null) {
                    classInfo= dependencyRelations.getOne(className).getClassInfo();
                } else {
                    classInfo = AutoWarredClassInfo.create(gitHubClassInfo);
                }

                var lionComponentDependencyRelations= new LionDependencyRelations(method, dependencies, configuration, classInfo);

                dependencyRelations.put(className, lionComponentDependencyRelations);
            }
        }
    }
}
