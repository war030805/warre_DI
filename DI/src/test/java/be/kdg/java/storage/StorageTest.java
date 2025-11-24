package be.kdg.java.storage;

import be.kdg.java.TestHelper;
import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependecy.DependencyStorage;
import be.kdg.java.dependecy.component.ComponentDependencyRelations;
import be.kdg.java.dependecy.inteface.InterfaceComponentDependencyRelations;
import be.kdg.java.dependecy.lion.LionComponentDependencyRelations;
import be.kdg.java.exceptions.CycleException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StorageTest {

    @Test
    public void shouldThrowCycleExceptionWhenCycle() {
        try (var scan= TestHelper.scanPackage("be.kdg.java.testClasses.testCycle");) {
            assertThrows(CycleException.class, () -> new Storage(scan));
        }
    }

    @Test
    public void shouldMakeDependenciesInterface() {
        // Arrange

        var pack="be.kdg.java.testClasses.interfaceDependencies";
        try(var scan= TestHelper.scanPackage("be.kdg.java.testClasses.interfaceDependencies")) {

            // Act
            var storage= new Storage(scan);

            // Assert
            var components= new ComponentStorage();


            var implementingDep1=scan.getClassInfo(pack+".ImplementingDep1");
            var testDep1=scan.getClassInfo(pack+".TestDep1");
            var interfaceDep1=scan.getClassInfo(pack+".InterfaceDep1");

            components.addAll(List.of(implementingDep1,testDep1));


            DependencyStorage dependencyStorage= new DependencyStorage();

            var depRelationsImplementingDep1=new ComponentDependencyRelations(List.of(),
                    AutoWarredClassInfo.create(implementingDep1));

            var depRelationsInterfaceDep1 = new InterfaceComponentDependencyRelations(depRelationsImplementingDep1,
                    AutoWarredClassInfo.create(interfaceDep1));

            var depRelationsTestDep1= new ComponentDependencyRelations(List.of(depRelationsInterfaceDep1),
                    AutoWarredClassInfo.create(testDep1));

            dependencyStorage.put(implementingDep1.getName(), depRelationsImplementingDep1);
            dependencyStorage.put(testDep1.getName(), depRelationsTestDep1);
            dependencyStorage.put(interfaceDep1.getName(), depRelationsInterfaceDep1);

            var testStorage= new Storage(components,new ComponentStorage(), new ComponentStorage(),dependencyStorage);

            assertThat(storage)
                    .usingRecursiveComparison()
                    .isEqualTo(testStorage);
        }
    }

    @Test
    public void shouldMakeDependenciesLion() {

        var pack="be.kdg.java.testClasses.lionDependecies";
        try(var scan= TestHelper.scanPackage("be.kdg.java.testClasses.lionDependecies")) {

            // Act
            var storage= new Storage(scan);


            // Assert
            var components= new ComponentStorage();

            var conf= scan.getClassInfo(pack+".Conf");
            var testDep1=scan.getClassInfo(pack+".TestDep1");
            var testDep2=scan.getClassInfo(pack+".TestDep2");

            components.addAll(List.of(conf,testDep1));

            ComponentStorage configurations= new ComponentStorage();

            configurations.addAll(List.of(conf));

            DependencyStorage dependencyStorage= new DependencyStorage();


            var depRelationsConf= new ComponentDependencyRelations(List.of(),AutoWarredClassInfo.create(conf));

            var confLionMethod= conf.getMethodInfo().getSingleMethod("testDep2");
            var depRelationsTestDep2= new LionComponentDependencyRelations(
                    AutoWarredMethodInfo.create(confLionMethod),
                    List.of(),
                    depRelationsConf
                    );

            var depRelationsTestDep1= new ComponentDependencyRelations(List.of(depRelationsTestDep2),
                    AutoWarredClassInfo.create(testDep1));

            dependencyStorage.put(conf.getName(), depRelationsConf);
            dependencyStorage.put(testDep1.getName(), depRelationsTestDep1);
            dependencyStorage.put(testDep2.getName(), depRelationsTestDep2);

            var testStorage= new Storage(components,configurations, new ComponentStorage(),dependencyStorage);

            assertThat(storage)
                    .usingRecursiveComparison()
                    .isEqualTo(testStorage);
        }
    }



}