package be.kdg.java.storage;

import be.kdg.java.TestHelper;
import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependency.DependencyStorage;
import be.kdg.java.dependency.component.ComponentDependencyRelations;
import be.kdg.java.dependency.exceptions.CycleException;
import be.kdg.java.dependency.exceptions.UnambiguousInjectionException;
import be.kdg.java.dependency.interfaces.InterfaceDependencyRelations;
import be.kdg.java.dependency.lion.LionDependencyRelations;
import be.kdg.java.logger.LogConfigure;
import be.kdg.java.testClasses.autoWired.AutoWiredDep1;
import be.kdg.java.testClasses.autoWired.AutoWiredDep2;
import be.kdg.java.testClasses.cashInterception.TestCache1;
import be.kdg.java.testClasses.interfaceDependencies.ImplementingDep1;
import be.kdg.java.testClasses.interfaceDependencies.InterfaceTestDep1;
import be.kdg.java.testClasses.lionDependecies.LionTestDep1;
import be.kdg.java.testClasses.lionDependecies.LionTestDep2;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static be.kdg.java.TestHelper.addIntercept;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class StorageTest {

    @BeforeAll
    static void beforeAll() {
        LogConfigure.configure();
    }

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
            var testDep1=scan.getClassInfo(pack+".InterfaceTestDep1");
            var interfaceDep1=scan.getClassInfo(pack+".InterfaceDep1");

            components.addAll(List.of(implementingDep1,testDep1));


            DependencyStorage dependencyStorage= new DependencyStorage();

            var depRelationsImplementingDep1=new ComponentDependencyRelations(List.of(),
                    AutoWarredClassInfo.create(implementingDep1));

            var depRelationsInterfaceDep1 = new InterfaceDependencyRelations(depRelationsImplementingDep1,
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

            var conf= scan.getClassInfo(pack+".LionConf");
            var testDep1=scan.getClassInfo(pack+".LionTestDep1");
            var testDep2=scan.getClassInfo(pack+".LionTestDep2");

            components.addAll(List.of(conf,testDep1));

            ComponentStorage configurations= new ComponentStorage();

            configurations.addAll(List.of(conf));

            DependencyStorage dependencyStorage= new DependencyStorage();


            var depRelationsConf= new ComponentDependencyRelations(List.of(),AutoWarredClassInfo.create(conf));

            var confLionMethod= conf.getMethodInfo().getSingleMethod("testDep2");
            var depRelationsTestDep2= new LionDependencyRelations(
                    AutoWarredMethodInfo.create(confLionMethod),
                    List.of(),
                    depRelationsConf,
                    AutoWarredClassInfo.create(testDep2)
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

    @Test
    public void shouldCreateObjectWithDependenciesInterface() {
        // Arrange
        var pack="be.kdg.java.testClasses.interfaceDependencies";
        try (var scan= TestHelper.scanPackage(pack)) {
            var storage= new Storage(scan);

            // Act
            var object= storage.makeObject(pack+".InterfaceTestDep1");

            // Assert
            var implementingDep1=(ImplementingDep1) addIntercept(
                    new ImplementingDep1(),
                    new Class<?>[0],
                    new Object[0],
                    scan
            );


            var interfaceTestDep1= new InterfaceTestDep1(implementingDep1);


            assertThat(object)
                    .usingRecursiveComparison()
                    .isEqualTo(interfaceTestDep1);
        }
    }

    @Test
    public void shouldCreateObjectWithDependenciesLion() {
        // Arrange
        var pack="be.kdg.java.testClasses.lionDependecies";
        try (var scan= TestHelper.scanPackage(pack)) {
            var storage= new Storage(scan);

            // Act
            var object= storage.makeObject(pack+".LionTestDep1");

            // Assert

            var lionTestDep2=(LionTestDep2) addIntercept(
                    new LionTestDep2(),
                    new Class<?>[0],
                    new Object[0],
                    scan
                    );

            var lionTestDep1= addIntercept(
                    new LionTestDep1(lionTestDep2),
                    new Class<?>[]{LionTestDep2.class},
                    new Object[]{lionTestDep2},
                    scan
                    );


            assertThat(object)
                    .usingRecursiveComparison()
                    .isEqualTo(lionTestDep1);
        }
    }

    @Test
    public void shouldCreateOneObjectWithSingleton() {
        // Arrange
        var pack="be.kdg.java.testClasses.singleton";
        try (var scan= TestHelper.scanPackage(pack)) {
            var storage= new Storage(scan);

            // Act
            var object= storage.makeObject(pack+".SingletonTester");
            var object2= storage.makeObject(pack+".SingletonTester");

            // assert
            assertSame(object, object2);
        }
    }

    @Test
    public void shouldMakeDepAutoWired() {
        // arrange
        var pack="be.kdg.java.testClasses.autoWired";

        try (var scan= TestHelper.scanPackage(pack)) {

            // act
            var storage= new Storage(scan);


            // Assert
            var components= new ComponentStorage();

            var autoWiredDep1ClassInfo= scan.getClassInfo(pack+".AutoWiredDep1");
            var autoWiredDep2ClassInfo= scan.getClassInfo(pack+".AutoWiredDep2");

            components.addAll(List.of(autoWiredDep1ClassInfo,autoWiredDep2ClassInfo));

            ComponentStorage configurations= new ComponentStorage();

            DependencyStorage dependencyStorage= new DependencyStorage();


            var depRelationsAutoWiredDep2=
                    new ComponentDependencyRelations(List.of(),AutoWarredClassInfo.create(autoWiredDep2ClassInfo));

            var depRelationsAutoWiredDep1=
                    new ComponentDependencyRelations(List.of(depRelationsAutoWiredDep2),AutoWarredClassInfo.create(autoWiredDep1ClassInfo));


            dependencyStorage.put(autoWiredDep1ClassInfo.getName(), depRelationsAutoWiredDep1);
            dependencyStorage.put(autoWiredDep2ClassInfo.getName(), depRelationsAutoWiredDep2);

            var testStorage= new Storage(components,configurations, new ComponentStorage(),dependencyStorage);


            assertThat(storage)
                    .usingRecursiveComparison()
                    .isEqualTo(testStorage);

            var autoWiredDep2= (AutoWiredDep2) addIntercept(
                    new AutoWiredDep2(),
                    new Class<?>[0],
                    new Object[0],
                    scan
            );

            var autoWiredDep1= addIntercept(
                    new AutoWiredDep1(autoWiredDep2),
                    new Class<?>[]{AutoWiredDep2.class},
                    new Object[]{autoWiredDep2},
                    scan
            );

            var object= testStorage.makeObject(pack+".AutoWiredDep1");

            assertThat(object)
                    .usingRecursiveComparison()
                    .isEqualTo(autoWiredDep1);
        }
    }

    @Test
    public void shouldReturnSameObjectWithSameArgumentsWhenCashing() {
        var pack="be.kdg.java.testClasses.cashInterception";
        try (var scan= TestHelper.scanPackage(pack)) {
            var storage= new Storage(scan);

            var testCache1= (TestCache1) storage.makeObject(pack+".TestCache1");

            var money1= testCache1.calcMoney(10);
            var money2= testCache1.calcMoney(10);

            assertSame(money1, money2);
        }
    }

    @Test
    public void shouldReturnNotSameObjectWithNotSameArgumentsWhenCashing() {
        var pack="be.kdg.java.testClasses.cashInterception";
        try (var scan= TestHelper.scanPackage(pack)) {
            var storage= new Storage(scan);

            var testCache1= (TestCache1) storage.makeObject(pack+".TestCache1");

            var money1= testCache1.calcMoney(10);
            var money2= testCache1.calcMoney(20);

            assertNotSame(money1, money2);
        }
    }

    @Test
    public void shouldMakeTestWithListInterfaces() {
        var pack="be.kdg.java.testClasses.listInterfaces";
        try (var scan= TestHelper.scanPackage(pack)) {
            assertDoesNotThrow(() -> new Storage(scan));
        }
    }

    @Test
    public void shouldMakeTestWithListLions() {
        var pack="be.kdg.java.testClasses.listLions";
        try (var scan= TestHelper.scanPackage(pack)) {
            assertDoesNotThrow(() -> new Storage(scan));
        }
    }

    @Test
    public void shouldTrowMoreThenOne() {
        var pack="be.kdg.java.testClasses.moreThenOneLion";
        try (var scan= TestHelper.scanPackage(pack)) {
            assertThrows(UnambiguousInjectionException.class, () -> new Storage(scan));
        }

    }

}