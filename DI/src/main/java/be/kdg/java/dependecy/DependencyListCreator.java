package be.kdg.java.dependecy;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredParameterInfo;
import be.kdg.java.dependecy.annotations.Autowired;
import be.kdg.java.dependecy.exceptions.NotExistsException;
import be.kdg.java.dependecy.exceptions.UnambiguousInjectionException;
import be.kdg.java.dependecy.inteface.InterfaceComponentDependencyRelations;
import be.kdg.java.dependecy.lion.Lion;
import be.kdg.java.dependecy.lion.LionComponentDependencyRelations;
import be.kdg.java.dependecy.list.ListComponentDependencyRelations;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ClassRefTypeSignature;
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

        for (var c : configurations.getAllValues()) {

            var methods = c.methodInfos().stream()
                    .filter(f -> f.hasAnnotation(Lion.class))
                    .toList();

            for (var method : methods) {
                var mClassName = method.returnTypeStr();
                if (!mClassName.equals(parameterInfo.genericType())) {
                    continue;
                }

                var dependencies = method.parameterInfos().stream()
                        .map(p -> dependencyCreator.makeOrGetComponentFromParameter(p.returnType(), new HashSet<>(namesSeen),p))
                        .toList();

                var configuration = dependencyCreator.makeOrGetComponent(c.name(), new HashSet<>(namesSeen));

                var classInfo = AutoWarredClassInfo.create(results.getClassInfo(parameterInfo.genericType()));
                var lionComponentDependencyRelations= new LionComponentDependencyRelations(method, dependencies, configuration, classInfo);

                dependencyRelations.put(parameterInfo.genericType(), lionComponentDependencyRelations);
                list.add(lionComponentDependencyRelations);
            }
        }
        return list;
    }

    private List<InterfaceComponentDependencyRelations> makeInterfaceComponents(HashSet<String> namesSeen,
                                                                                AutoWarredParameterInfo parameterInfo) {
        var interfaceClassInfo = AutoWarredClassInfo.create(results.getClassInfo(parameterInfo.genericType()));
        var classes=results.getClassesImplementing(interfaceClassInfo.name());

        if (classes.isEmpty()) {
            throw new NotExistsException("there is no class that implements with name " + interfaceClassInfo.name());
        }

        return classes.stream()
                .map(c -> {
                    var component=dependencyCreator.makeOrGetComponent(c.getName(), new HashSet<>(namesSeen));
                    var interfaceComponentDependencyRelations= new InterfaceComponentDependencyRelations(component, interfaceClassInfo);
                    dependencyRelations.put(interfaceClassInfo.name(), interfaceComponentDependencyRelations);
                    return interfaceComponentDependencyRelations;
                })
                .toList();
    }
}
