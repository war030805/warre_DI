package be.kdg.java.dependency.lion;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.DependencyCreator;
import be.kdg.java.dependency.exceptions.UnambiguousInjectionException;
import be.kdg.java.util.map.SetConcurrentHashMap;

import java.security.InvalidParameterException;
import java.util.HashSet;

public class LionDependencyCreator {

    private record LionDependencyInfo(AutoWarredClassInfo classInfo, AutoWarredMethodInfo methodInfo) { }

    private final SetConcurrentHashMap<String, LionDependencyInfo> lionDependencyInfoMap = new SetConcurrentHashMap<>();


    private final DependencyCreator dependencyCreator;

    public LionDependencyCreator(DependencyCreator dependencyCreator) {
        this.dependencyCreator = dependencyCreator;
    }

    public ComponentMaker makeLionComponent(String className, HashSet<String> namesSeen) {
        var info= getOne(className);
        if (info==null) {
            return null;
        }
        return makeLionDependency(info, namesSeen);
    }

    public void makeAllLionComponents() {
        for (var c : dependencyCreator.getConfigurations().getAllValues()) {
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

            if (dependencyCreator.getDependencyRelations().containsKey(className)) continue;

            makeLionDependency(li, new HashSet<>());
        }
    }

    private ComponentMaker makeLionDependency(LionDependencyInfo li, HashSet<String> namesSeen) {
        var method = li.methodInfo;

        var className = method.returnTypeStr();

        var dependencies = method.parameterInfos().stream()
                .map(p -> dependencyCreator.makeOrGetComponentFromParameter(p.returnType(), namesSeen, p))
                .toList();

        var configuration = dependencyCreator.makeOrGetComponent(li.classInfo.name(), namesSeen);

        var classInfo = AutoWarredClassInfo.create(dependencyCreator.getResults().getClassInfo(className));
        var lionComponentDependencyRelations = new LionDependencyRelations(method, dependencies, configuration, classInfo);

        dependencyCreator.getDependencyRelations().put(className, lionComponentDependencyRelations);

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
