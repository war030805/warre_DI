package be.kdg.java.dependency.list;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredParameterInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.DependencyCreator;
import be.kdg.java.dependency.DependencyStorage;
import be.kdg.java.dependency.interfaces.InterfaceDependencyRelations;
import be.kdg.java.dependency.lion.Lion;
import be.kdg.java.dependency.lion.LionDependencyRelations;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ScanResult;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class DependencyListCreator {
    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(DependencyListCreator.class);
    private final ComponentStorage components;
    private final ComponentStorage configurations;
    private final DependencyStorage dependencyRelations;
    private final ScanResult results;

    private final DependencyCreator dependencyCreator;


    public DependencyListCreator(ComponentStorage components, ComponentStorage configurations, DependencyStorage dependencyRelations, ScanResult results, DependencyCreator dependencyCreator) {
        this.components = components;
        this.configurations = configurations;
        this.dependencyRelations = dependencyRelations;
        this.results = results;
        this.dependencyCreator = dependencyCreator;
    }

    public ComponentMaker createAllComponents(HashSet<String> namesSeen, AutoWarredParameterInfo parameterInfo) {
        var list= new ArrayList<ComponentMaker>();
        list.addAll(makeLionComponents(namesSeen, parameterInfo));
        list.addAll(makeInterfaceComponents(namesSeen, parameterInfo));
        return new ListComponentDependencyRelations(list,parameterInfo.returnTypeClass());
    }


    public List<ComponentMaker> makeLionComponents(HashSet<String> namesSeen,
                                                   AutoWarredParameterInfo parameterInfo) {

        var list = new ArrayList<ComponentMaker>();

        if (dependencyRelations.containsKey(parameterInfo.genericType())) {
            list.addAll(dependencyRelations.get(parameterInfo.genericType()));
        }

        for (var c : configurations.getAllValues()) {

            var methods = c.methodInfos().stream()
                    .filter(f -> f.hasAnnotation(Lion.class))
                    .toList();

            for (var method : methods) {
                var mClassName = method.returnTypeStr();
                if (!mClassName.equals(parameterInfo.genericType())) {
                    continue;
                }


                if (dependencyRelations.containsByMethodAndConfiguration(method, c)) {
                    continue;
                }

                var dependencies = method.parameterInfos().stream()
                        .map(p -> dependencyCreator.makeOrGetComponentFromParameter(p.returnType(), new HashSet<>(namesSeen),p))
                        .toList();

                var configuration = dependencyCreator.makeOrGetComponent(c.name(), new HashSet<>(namesSeen));

                var classInfo = AutoWarredClassInfo.create(results.getClassInfo(parameterInfo.genericType()));
                var lionComponentDependencyRelations= new LionDependencyRelations(method, dependencies, configuration, classInfo);

                dependencyRelations.put(parameterInfo.genericType(), lionComponentDependencyRelations);
                list.add(lionComponentDependencyRelations);
            }
        }
        return list;
    }

    private List<InterfaceDependencyRelations> makeInterfaceComponents(HashSet<String> namesSeen,
                                                                       AutoWarredParameterInfo parameterInfo) {
        var interfaceClassInfo = AutoWarredClassInfo.create(results.getClassInfo(parameterInfo.genericType()));
        var classes=results.getClassesImplementing(interfaceClassInfo.name());

        return classes.stream()
                .map(c -> {
                    var component=dependencyCreator.makeOrGetComponent(c.getName(), new HashSet<>(namesSeen));
                    var interfaceComponentDependencyRelations= new InterfaceDependencyRelations(component, interfaceClassInfo);
                    dependencyRelations.put(interfaceClassInfo.name(), interfaceComponentDependencyRelations);
                    return interfaceComponentDependencyRelations;
                })
                .toList();
    }
}
