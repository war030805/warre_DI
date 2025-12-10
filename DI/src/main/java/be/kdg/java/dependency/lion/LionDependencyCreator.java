package be.kdg.java.dependency.lion;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.DependencyCreator;
import be.kdg.java.dependency.DependencyStorage;
import be.kdg.java.dependency.exceptions.UnambiguousInjectionException;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.storage.ComponentStorage;
import be.kdg.java.util.map.SetConcurrentHashMap;
import io.github.classgraph.ScanResult;

import java.security.InvalidParameterException;
import java.util.HashSet;

public class LionDependencyCreator {

    private record LionDependencyInfo(AutoWarredClassInfo classInfo, AutoWarredMethodInfo methodInfo) { }

    private final SetConcurrentHashMap<String, LionDependencyInfo> lionDependencyInfoMap = new SetConcurrentHashMap<>();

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
        var info= getOne(className);
        return makeLionDependency(info);
    }

    public void makeAllLionComponents() {
        for (var c : configurations.getAllValues()) {
            c.methodInfos().stream()
                    .filter(f -> f.hasAnnotation(Lion.class))
                    .forEach(m -> {
                        lionDependencyInfoMap.putOne(m.returnTypeStr(), new LionDependencyInfo(c, m));
                    });
        }

        var lions = lionDependencyInfoMap.getAllValues();

        for (var li : lions) {
            var method = li.methodInfo;

            var className = method.returnTypeStr();

            if (dependencyRelations.containsKey(className)) continue;

            makeLionDependency(li);
        }
    }

    private ComponentMaker makeLionDependency(LionDependencyInfo li) {
        var method = li.methodInfo;

        var className = method.returnTypeStr();

        var dependencies = method.parameterInfos().stream()
                .map(p -> dependencyCreator.makeOrGetComponentFromParameter(p.returnType(), new HashSet<>(), p))
                .toList();

        var configuration = dependencyCreator.makeOrGetComponent(li.classInfo.name(), new HashSet<>());

        var classInfo = AutoWarredClassInfo.create(results.getClassInfo(className));
        var lionComponentDependencyRelations = new LionDependencyRelations(method, dependencies, configuration, classInfo);

        dependencyRelations.put(className, lionComponentDependencyRelations);

        return lionComponentDependencyRelations;
    }

    private LionDependencyInfo getOne(String className) {
        try {
            return lionDependencyInfoMap.getOne(className);
        } catch (InvalidParameterException e) {
            throw new UnambiguousInjectionException(e.getMessage());
        }
    }

    public void checkDoubleDependency(String className) {
        getOne(className);
    }
}
